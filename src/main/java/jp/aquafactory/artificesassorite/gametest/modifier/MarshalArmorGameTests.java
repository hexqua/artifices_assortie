package jp.aquafactory.artificesassorite.gametest.modifier;

import io.redspace.irons_artifice.data.ReloadResult;
import io.redspace.irons_artifice.entity.Bullet;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.item.MagazineContents;
import io.redspace.irons_artifice.registry.IronsArtificeItems;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.registry.ItemRegistry;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ArtificesAssortie.MODID)
@PrefixGameTestTemplate(false)
public final class MarshalArmorGameTests {
    private static final double EPSILON = 0.00001;

    private MarshalArmorGameTests() {}

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void coatDrawWindowExpiresDespiteFiringAndReloading(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var rifle = new ItemStack(IronsArtificeItems.CLOCKWORK_RIFLE.get());
        MagazineContents.set(rifle, new MagazineContents(5));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ItemRegistry.MARSHAL_ARMOR_COAT.get()));
        player.setItemSlot(EquipmentSlot.MAINHAND, rifle);

        float stationary = spread(player, true, 0);
        assertClose(helper, spread(player, false, 1), stationary, "Drawing must suppress airborne and movement penalties");
        fire(helper, player);
        helper.runAfterDelay(1, () -> fire(helper, player));
        helper.runAfterDelay(19, () -> {
            player.getInventory().setItem(8, new ItemStack(IronsArtificeItems.BULLET.get(), 64));
            helper.assertTrue(GunplayManager.attemptFinishReload(player, rifle, 0) == ReloadResult.FINISHED_RELOAD,
                    "The rifle must reload before the draw window expires");
            assertClose(helper, spread(player, false, 1), stationary, "The draw effect must still apply at tick 19");
        });
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(spread(player, false, 1) > stationary, "The draw effect must expire at tick 20");
            player.getInventory().setItem(1, rifle.copy());
            player.getInventory().selected = 1;
            assertClose(helper, spread(player, false, 1), stationary, "Switching to another rifle must renew the draw effect");
            player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            helper.assertTrue(spread(player, false, 1) > stationary, "Removing the coat must restore the penalties immediately");
            helper.succeed();
        });
    }

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void coatRecognizesRedrawAfterEmptyHand(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var rifle = new ItemStack(IronsArtificeItems.CLOCKWORK_RIFLE.get());
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ItemRegistry.MARSHAL_ARMOR_COAT.get()));
        player.setItemSlot(EquipmentSlot.MAINHAND, rifle);
        float stationary = spread(player, true, 0);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(spread(player, false, 1) > stationary, "The original draw window must have expired");
            player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            NeoForge.EVENT_BUS.post(new PlayerTickEvent.Pre(player));
            player.setItemSlot(EquipmentSlot.MAINHAND, rifle);
            assertClose(helper, spread(player, false, 1), stationary, "Redrawing the same rifle must start a new window");
            helper.succeed();
        });
    }

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void leggingsRemoveOnlyGroundedSneakingMovementPenalty(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(IronsArtificeItems.CLOCKWORK_RIFLE.get()));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(ItemRegistry.MARSHAL_ARMOR_LEGGINGS.get()));
        player.setShiftKeyDown(true);
        assertClose(helper, spread(player, true, 1), spread(player, true, 0),
                "Grounded sneaking must remove the movement penalty");
        helper.assertTrue(spread(player, false, 1) > spread(player, false, 0),
                "Airborne sneaking must retain the movement penalty");
        player.setShiftKeyDown(false);
        helper.assertTrue(spread(player, true, 1) > spread(player, true, 0),
                "Grounded walking must retain the movement penalty");
        helper.succeed();
    }

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void bootsScaleTheEntirePushOnlyWhenSneaking(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(45);
        var blunderbuss = new ItemStack(IronsArtificeItems.BLUNDERBUSS.get());
        MagazineContents.set(blunderbuss, new MagazineContents(3));
        player.setItemSlot(EquipmentSlot.MAINHAND, blunderbuss);
        player.setShiftKeyDown(true);
        Vec3 ordinary = fire(helper, player);
        helper.assertTrue(ordinary.x != 0 && ordinary.y != 0 && ordinary.z != 0,
                "The shot must produce push on all three axes");
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(ItemRegistry.MARSHAL_ARMOR_BOOTS.get()));
        assertClose(helper, fire(helper, player).distanceTo(ordinary.scale(0.25)), 0,
                "Sneaking with boots must scale the entire push including the upward component");
        player.setShiftKeyDown(false);
        assertClose(helper, fire(helper, player).distanceTo(ordinary), 0, "Walking with boots must leave the push unchanged");
        helper.succeed();
    }

    private static float spread(Player player, boolean grounded, double movement) {
        player.setOnGround(grounded);
        player.xOld = player.getX() - movement;
        player.yOld = player.getY();
        player.zOld = player.getZ();
        var stack = player.getMainHandItem();
        var gun = (GunItem) stack.getItem();
        return GunplayManager.getSpreadForEntity(GunplayManager.compose(player, gun.getGun(), stack), player);
    }

    private static Vec3 fire(GameTestHelper helper, Player player) {
        player.setPos(helper.absoluteVec(new Vec3(1, 2, 1)));
        player.setDeltaMovement(Vec3.ZERO);
        FireDelayState.clear(player);
        try {
            helper.assertTrue(GunplayManager.tryFire(player, player.getLookAngle()).fired(), "The test gun must fire");
            return player.getDeltaMovement();
        } finally {
            helper.getLevel().getEntitiesOfClass(Bullet.class, player.getBoundingBox().inflate(4),
                    bullet -> bullet.getOwner() == player).forEach(Bullet::discard);
        }
    }

    private static void assertClose(GameTestHelper helper, double actual, double expected, String message) {
        helper.assertTrue(Math.abs(actual - expected) < EPSILON, message + ": expected=" + expected + ", actual=" + actual);
    }
}
