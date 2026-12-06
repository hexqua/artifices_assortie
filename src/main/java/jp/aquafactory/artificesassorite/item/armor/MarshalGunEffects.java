package jp.aquafactory.artificesassorite.item.armor;

import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.GunItem;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.registry.ItemRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import software.bernie.geckolib.animatable.GeoItem;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = ArtificesAssortie.MODID)
public final class MarshalGunEffects {
    public static final int DRAW_WINDOW_TICKS = 20;
    public static final double SNEAK_BLOWBACK_MULTIPLIER = 0.25;

    // 統合サーバーでも照準表示と射撃がそれぞれのスレッドで状態を更新できるようにする.
    private static final Map<Player, HeldGun> SERVER_GUNS = new WeakHashMap<>();
    private static final Map<Player, HeldGun> CLIENT_GUNS = new WeakHashMap<>();

    private MarshalGunEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        trackHeldGun(event.getEntity());
    }

    public static void trackHeldGun(Entity shooter) {
        if (!(shooter instanceof Player player)) {
            return;
        }
        var states = heldGuns(player);
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof GunItem)) {
            states.remove(player);
            return;
        }

        var previous = states.get(player);
        int slot = player.getInventory().selected;
        boolean client = player.level().isClientSide();
        long gunId = client ? GeoItem.getId(stack) : Long.MAX_VALUE;
        boolean changed = previous == null || previous.slot() != slot || previous.stack().getItem() != stack.getItem();
        if (!changed) {
            // 弾数の同期でもクライアントのスタック参照は変わるため、割り当て済みの ID を比較する.
            changed = client
                    ? previous.gunId() != Long.MAX_VALUE && gunId != Long.MAX_VALUE && previous.gunId() != gunId
                    : previous.stack() != stack;
        }
        if (changed) {
            states.put(player, new HeldGun(slot, stack, gunId, player.level().getGameTime()));
        } else if (client && previous.gunId() == Long.MAX_VALUE && gunId != Long.MAX_VALUE) {
            states.put(player, new HeldGun(slot, stack, gunId, previous.drawnAt()));
        }
    }

    public static boolean suppressDrawPenalties(Entity shooter, ShotProfile profile) {
        if (!(shooter instanceof Player player) || player.getMainHandItem() != profile.itemStack()
                || !player.getItemBySlot(EquipmentSlot.CHEST).is(ItemRegistry.MARSHAL_ARMOR_COAT)) {
            return false;
        }
        var held = heldGuns(player).get(player);
        return held != null && player.level().getGameTime() - held.drawnAt() < DRAW_WINDOW_TICKS;
    }

    public static boolean suppressMovementPenalty(Entity shooter) {
        return shooter instanceof LivingEntity living && living.onGround() && living.isShiftKeyDown()
                && living.getItemBySlot(EquipmentSlot.LEGS).is(ItemRegistry.MARSHAL_ARMOR_LEGGINGS);
    }

    public static boolean reduceBlowback(LivingEntity shooter) {
        return shooter.isShiftKeyDown() && shooter.getItemBySlot(EquipmentSlot.FEET).is(ItemRegistry.MARSHAL_ARMOR_BOOTS);
    }

    private static Map<Player, HeldGun> heldGuns(Player player) {
        return player.level().isClientSide() ? CLIENT_GUNS : SERVER_GUNS;
    }

    private record HeldGun(int slot, ItemStack stack, long gunId, long drawnAt) {}
}
