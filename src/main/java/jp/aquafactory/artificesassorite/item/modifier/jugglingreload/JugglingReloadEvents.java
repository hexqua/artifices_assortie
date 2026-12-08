package jp.aquafactory.artificesassorite.item.modifier.jugglingreload;

import io.redspace.irons_artifice.api.AmmoEvent;
import io.redspace.irons_artifice.api.BulletImpactEvent;
import io.redspace.irons_artifice.api.GunShootEvent;
import io.redspace.irons_artifice.data.ComponentType;
import io.redspace.irons_artifice.entity.Bullet;
import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.GunItem;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.compat.SpellbulletAmmo;
import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazine;
import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazineEvents;
import jp.aquafactory.artificesassorite.network.Networks;
import jp.aquafactory.artificesassorite.network.SyncReloadCoinShotPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import software.bernie.geckolib.animatable.GeoItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = ArtificesAssortie.MODID)
public final class JugglingReloadEvents {
    static final ComponentType<Integer> COIN_COUNT = new ComponentType<>(id("juggling_reload_coin_count"), () -> 0);
    private static final ComponentType<Boolean> EXTRA_SHOT = new ComponentType<>(id("juggling_reload_extra_shot"), () -> false);
    private static final ComponentType<SpellbulletShot> SPELLBULLET_SHOT = new ComponentType<>(
            id("juggling_reload_spellbullet_shot"), () -> SpellbulletShot.INELIGIBLE);
    private static final ComponentType<Shot> LAST_ROUND = new ComponentType<>(id("juggling_reload_last_round"), () -> null);
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();

    private JugglingReloadEvents() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void selectExtraShot(AmmoEvent.Amount event) {
        var profile = event.getShotProfile();
        if (event.getAmmoToConsume() == 1 && canUseExtraShot(event.getEntity(), profile)) {
            profile.components().set(EXTRA_SHOT, true);
            event.setAmmoToConsume(0);
        }
    }

    public static boolean canUseExtraShot(LivingEntity shooter, ShotProfile profile) {
        var gun = profile.itemStack();
        if (!(shooter instanceof Player player) || player.getMainHandItem() != gun || profile.peek(COIN_COUNT) == 0
                || !profile.magazineContents().isEmpty() || rounds(player, gun) != 0
                || !SpellbulletAmmo.isNormalSelected(player)) {
            return false;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            var session = SESSIONS.get(serverPlayer);
            return session != null && session.gun == gun && session.slot == player.getInventory().selected
                    && session.coins.stream().anyMatch(coin -> !coin.isRemoved() && coin.level() == player.level());
        }
        return ReloadCoinClientBridge.canFire.test(player, gun);
    }

    public static boolean usesExtraShot(ShotProfile profile) {
        return profile.peek(EXTRA_SHOT);
    }

    public static void recordSpellbulletShot(LivingEntity shooter, ShotProfile profile) {
        if (shooter instanceof Player player && SpellbulletAmmo.isNormalSelected(player)) {
            // Spellbullet が非対応の魔法を外しても、装填されていた弾種で判定できるようにする。
            var ammo = SpellbulletAmmo.hasSpellNext(profile.itemStack())
                    ? SpellbulletShot.SPECIAL_CHAMBER : SpellbulletShot.NORMAL;
            profile.components().set(SPELLBULLET_SHOT, ammo);
        }
    }

    private static boolean allowsCoinEffects(ShotProfile profile) {
        var shot = profile.peek(SPELLBULLET_SHOT);
        return shot == SpellbulletShot.NORMAL || (shot == SpellbulletShot.SPECIAL_CHAMBER
                && (EnchantedMagazineEvents.usesReserve(profile) || usesExtraShot(profile)));
    }

    @SubscribeEvent
    public static void prepareLastRound(GunShootEvent.Pre event) {
        var profile = event.getShotProfile();
        int coinCount = profile.peek(COIN_COUNT);
        if (!(event.getEntity() instanceof ServerPlayer player) || coinCount == 0
                || usesExtraShot(profile) || player.getMainHandItem() != profile.itemStack()
                || (SpellbulletAmmo.isLoaded() && !allowsCoinEffects(profile))) {
            return;
        }
        var gun = profile.itemStack();
        if (!GunItem.getMagazine(gun).isEmpty()
                || (profile.magazineContents().isEmpty() && EnchantedMagazine.reserveDisplay(player, gun).rounds() == 0)) {
            return;
        }
        var session = SESSIONS.computeIfAbsent(player, ignored -> new Session());
        session.refresh(player);
        // 散弾へは同じ値が浅くコピーされるため、確定と生成を射撃単位で一度だけ行える。
        profile.components().set(LAST_ROUND, new Shot(session, session.revision, coinCount));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void finishShot(GunShootEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var profile = event.getShotProfile();
        if (usesExtraShot(profile)) {
            var session = SESSIONS.get(player);
            if (session != null) {
                session.clearExtraShot(player);
            }
            return;
        }
        var shot = profile.peek(LAST_ROUND);
        if (shot != null) {
            // 魔法の弾倉の Post が予備弾を減らしてから、最後の一発だったかを判定する。
            shot.emptied = rounds(player, profile.itemStack()) == 0;
        }
    }

    static void onHit(ServerLevel level, Bullet bullet, HitResult result) {
        if (!(result instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity target)
                || !(bullet.getOwner() instanceof ServerPlayer player) || player.level() != level
                || !player.isAlive() || player.isRemoved() || player.isSpectator()) {
            return;
        }
        ShotProfile profile = bullet.getProfile();
        var shot = profile.peek(LAST_ROUND);
        if (shot == null || !shot.emptied || shot.claimed || SESSIONS.get(player) != shot.session) {
            return;
        }
        shot.claimed = true;
        var coins = new ArrayList<ReloadCoin>(shot.coinCount);
        for (int index = 0; index < shot.coinCount; index++) {
            var coin = ReloadCoin.launch(level, target, bullet.getDeltaMovement());
            if (coin != null) {
                coins.add(coin);
            }
        }
        if (coins.isEmpty()) {
            return;
        }

        var session = shot.session;
        session.refresh(player);
        var gun = profile.itemStack();
        if (session.revision == shot.revision && session.gun == gun && session.coins.isEmpty()
                && !session.grantedSinceReload.contains(gun) && !GunItem.isReloading(gun) && rounds(player, gun) == 0) {
            session.grantedSinceReload.add(gun);
            session.coins.addAll(coins);
            sync(player, new SyncReloadCoinShotPayload(session.slot, GeoItem.getOrAssignId(gun, level)));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void strikeCoin(BulletImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.getEntity() instanceof ReloadCoin coin)) {
            return;
        }
        var bullet = event.getBullet();
        var owner = bullet.getOwner();
        if (SpellbulletAmmo.isLoaded() && !(owner instanceof ServerPlayer player && canRecover(player, coin, bullet))) {
            // 発射時の弾種はサーバーが持つため、クライアントは除去の同期まで弾を通す。
            bullet.markPierced(coin);
            event.setCanceled(true);
            event.setHitState(Bullet.HitState.CONTINUE);
            return;
        }
        event.setCanceled(true);
        event.setHitState(coin.isInvulnerable() || coin.isRemoved() ? Bullet.HitState.CONTINUE : Bullet.HitState.DISCARD);
        if (event.getHitState() != Bullet.HitState.DISCARD || coin.level().isClientSide()) {
            return;
        }
        coin.strike();
        if (owner instanceof ServerPlayer player && player.isAlive()
                && !player.isSpectator() && player.level() == coin.level()) {
            JugglingReloadRecovery.reload(player);
        }
    }

    private static boolean canRecover(ServerPlayer player, ReloadCoin coin, Bullet bullet) {
        var gun = player.getMainHandItem();
        return player.isAlive() && !player.isSpectator() && player.level() == coin.level()
                && gun.getItem() instanceof GunItem && allowsCoinEffects(bullet.getProfile())
                && SpellbulletAmmo.isNormalSelected(player) && !SpellbulletAmmo.hasChamberedSpell(gun);
    }

    public static void heldItemChanged(ServerPlayer player) {
        var session = SESSIONS.get(player);
        if (session != null) {
            session.refresh(player);
        }
    }

    public static void reloadStarted(LivingEntity entity, ItemStack gun) {
        if (entity instanceof ServerPlayer player) {
            var session = SESSIONS.get(player);
            if (session != null) {
                session.invalidateGun(player, gun);
            }
        }
    }

    public static void reloaded(LivingEntity entity, ItemStack gun) {
        if (entity instanceof ServerPlayer player) {
            var session = SESSIONS.get(player);
            if (session != null) {
                session.grantedSinceReload.remove(gun);
                session.invalidateGun(player, gun);
            }
        }
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            heldItemChanged(player);
        }
    }

    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SESSIONS.remove(player);
        }
    }

    @SubscribeEvent
    public static void changeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            endSession(player);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            endSession(player);
        }
    }

    private static void endSession(ServerPlayer player) {
        var session = SESSIONS.remove(player);
        if (session != null) {
            session.clearExtraShot(player);
        }
    }

    private static long rounds(Player player, ItemStack gun) {
        return GunItem.getMagazine(gun).count() + EnchantedMagazine.reserveDisplay(player, gun).rounds();
    }

    private static void sync(ServerPlayer player, SyncReloadCoinShotPayload state) {
        if (!(player instanceof FakePlayer)) {
            Networks.sendToPlayer(player, state);
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ArtificesAssortie.MODID, path);
    }

    private enum SpellbulletShot {
        INELIGIBLE, SPECIAL_CHAMBER, NORMAL
    }

    private static final class Session {
        final Set<ItemStack> grantedSinceReload = Collections.newSetFromMap(new WeakHashMap<>());
        ItemStack gun = ItemStack.EMPTY;
        int slot = -1;
        long revision;
        final List<ReloadCoin> coins = new ArrayList<>();

        void refresh(ServerPlayer player) {
            var held = player.getMainHandItem();
            int selected = player.getInventory().selected;
            if (gun != held || slot != selected) {
                gun = held;
                slot = selected;
                revision++;
                clearExtraShot(player);
            }
            if (player.isSpectator()) {
                clearExtraShot(player);
            } else if (!coins.isEmpty()) {
                var level = player.serverLevel();
                coins.removeIf(coin -> coin.isRemoved() || coin.level() != level);
                if (coins.isEmpty()) {
                    sync(player, SyncReloadCoinShotPayload.CLEAR);
                }
            }
        }

        void invalidateGun(ServerPlayer player, ItemStack reloadedGun) {
            refresh(player);
            if (gun == reloadedGun) {
                revision++;
                clearExtraShot(player);
            }
        }

        void clearExtraShot(ServerPlayer player) {
            if (!coins.isEmpty()) {
                coins.clear();
                sync(player, SyncReloadCoinShotPayload.CLEAR);
            }
        }
    }

    private static final class Shot {
        final Session session;
        final long revision;
        final int coinCount;
        boolean emptied;
        boolean claimed;

        Shot(Session session, long revision, int coinCount) {
            this.session = session;
            this.revision = revision;
            this.coinCount = coinCount;
        }
    }
}
