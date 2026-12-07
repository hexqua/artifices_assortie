package jp.aquafactory.artificesassorite.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.redspace.irons_artifice.gun.ShotProfile;
import io.redspace.irons_artifice.item.FireOutcome;
import io.redspace.irons_artifice.item.GunplayManager;
import jp.aquafactory.artificesassorite.item.armor.MarshalGunEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunplayManager.class, remap = false)
public abstract class MarshalArmorGunplayMixin {
    // 持ち替えと射撃・照準更新が同じ tick に起きても、新しい銃の持ち替え時刻を使う。
    @Inject(method = "tryFire", at = @At("HEAD"))
    private static void artificesassortie$trackGunBeforeFiring(LivingEntity shooter, Vec3 direction,
                                                               CallbackInfoReturnable<FireOutcome> callback) {
        MarshalGunEffects.trackHeldGun(shooter);
    }

    @Inject(method = "getSpreadForEntity", at = @At("HEAD"))
    private static void artificesassortie$trackGunBeforeSpread(ShotProfile profile, Entity shooter,
                                                               CallbackInfoReturnable<Float> callback) {
        MarshalGunEffects.trackHeldGun(shooter);
    }

    // 固定の上向き成分も含めるため、銃の反動値ではなく最終的な押し出しを補正する.
    @WrapOperation(method = "applyCharacterBlowback", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;push(DDD)V"))
    private static void artificesassortie$applyBootsToBlowback(LivingEntity shooter, double x, double y, double z,
                                                              Operation<Void> original) {
        double factor = MarshalGunEffects.reduceBlowback(shooter) ? MarshalGunEffects.SNEAK_BLOWBACK_MULTIPLIER : 1.0;
        original.call(shooter, x * factor, y * factor, z * factor);
    }
}
