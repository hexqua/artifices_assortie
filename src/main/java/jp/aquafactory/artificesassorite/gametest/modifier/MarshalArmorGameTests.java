package jp.aquafactory.artificesassorite.gametest.modifier;

import io.redspace.irons_artifice.data.ShotComponents;
import io.redspace.irons_artifice.entity.Bullet;
import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.FireDelayState;
import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.item.GunplayManager;
import io.redspace.irons_artifice.item.MagazineContents;
import io.redspace.irons_artifice.registry.IronsArtificeItems;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.registry.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(ArtificesAssortie.MODID)
@PrefixGameTestTemplate(false)
public final class MarshalArmorGameTests {
    private static final double EPSILON = 0.00001;

    private MarshalArmorGameTests() {}

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void coatUsesMountGroundState(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(IronsArtificeItems.CLOCKWORK_RIFLE.get()));
        var profile = heldGunProfile(player);
        player.setPose(Pose.CROUCHING);
        float crouchingSpread = spread(player, profile, true, 0);
        double airMultiplier = profile.value(ShotComponents.IN_AIR_PENALTY);
        helper.assertTrue(crouchingSpread > 0 && airMultiplier > 1,
                "The rifle must have nonzero crouching spread and an airborne penalty");
        player.setPose(Pose.STANDING);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ItemRegistry.MARSHAL_ARMOR_COAT.get()));

        for (var type : List.of(EntityType.HORSE, EntityType.DONKEY, EntityType.LLAMA)) {
            var mount = helper.spawn(type, new BlockPos(2, 2, 2));
            try {
                helper.assertTrue(player.startRiding(mount, true), "Expected to mount " + type);
                mount.setOnGround(true);
                assertClose(helper, spread(player, profile, false, 1), crouchingSpread,
                        "Grounded mount must give crouching spread despite rider movement and ground state: " + type);

                mount.setOnGround(false);
                assertClose(helper, spread(player, profile, true, 1), crouchingSpread * airMultiplier,
                        "Airborne mount must retain the airborne penalty despite the rider ground state: " + type);
            } finally {
                player.stopRiding();
                mount.discard();
            }
        }
        helper.succeed();
    }

    @GameTest(template = "gametest/basic_floor", batch = "artificesassortie.modifier")
    public static void coatRequiresEligibleMount(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var rifle = new ItemStack(IronsArtificeItems.CLOCKWORK_RIFLE.get());
        player.getInventory().setItem(0, rifle);
        player.getInventory().setItem(1, rifle.copy());
        var profile = heldGunProfile(player);
        float ordinarySpread = spread(player, profile, false, 1);

        var coat = new ItemStack(ItemRegistry.MARSHAL_ARMOR_COAT.get());
        var horse = helper.spawn(EntityType.HORSE, new BlockPos(2, 2, 2));
        var mule = helper.spawn(EntityType.MULE, new BlockPos(3, 2, 2));
        try {
            helper.assertTrue(player.startRiding(horse, true), "Expected to mount the horse");
            horse.setOnGround(true);
            assertClose(helper, spread(player, profile, false, 1), ordinarySpread, "An eligible mount requires the coat");

            player.setItemSlot(EquipmentSlot.CHEST, coat);
            helper.assertTrue(spread(player, profile, false, 1) < ordinarySpread,
                    "Equipping the coat on an eligible mount must improve spread immediately");
            player.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            assertClose(helper, spread(player, profile, false, 1), ordinarySpread,
                    "Removing the coat while mounted must restore ordinary spread immediately");
            player.setItemSlot(EquipmentSlot.CHEST, coat);
            player.stopRiding();
            assertClose(helper, spread(player, profile, false, 1), ordinarySpread,
                    "Dismounting must restore ordinary spread immediately");

            player.getInventory().selected = 1;
            var switchedProfile = heldGunProfile(player);
            assertClose(helper, spread(player, switchedProfile, false, 1), ordinarySpread,
                    "Switching guns on foot must leave ordinary spread in effect");

            helper.assertTrue(player.startRiding(mule, true), "Expected to mount the mule");
            mule.setOnGround(true);
            assertClose(helper, spread(player, switchedProfile, false, 1), ordinarySpread,
                    "Riding a mule must leave ordinary spread in effect");
        } finally {
            player.stopRiding();
            horse.discard();
            mule.discard();
        }
        helper.succeed();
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
        return spread(player, heldGunProfile(player), grounded, movement);
    }

    private static float spread(Player player, ShotProfile profile, boolean grounded, double movement) {
        player.setOnGround(grounded);
        player.xOld = player.getX() - movement;
        player.yOld = player.getY();
        player.zOld = player.getZ();
        return GunplayManager.getSpreadForEntity(profile, player);
    }

    private static ShotProfile heldGunProfile(Player player) {
        var stack = player.getMainHandItem();
        var gun = (GunItem) stack.getItem();
        return GunplayManager.compose(player, gun.getGun(), stack);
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
