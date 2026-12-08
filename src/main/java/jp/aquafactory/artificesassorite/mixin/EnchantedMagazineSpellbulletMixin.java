package jp.aquafactory.artificesassorite.mixin;

import io.redspace.irons_artifice.api.ComposeShotEvent;
import io.redspace.irons_artifice.api.GunShootEvent;
import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazineEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.ironsspellbullet.event.GunplayEvents", remap = false)
public abstract class EnchantedMagazineSpellbulletMixin {
    // クリエイティブでは装填内容より選択中の魔法が優先されるため、予備弾用の合成では魔法の付与を止める。
    @Inject(method = "onComposeShot", at = @At("HEAD"), cancellable = true)
    private void artificesassortie$composeReserveAsNormal(ComposeShotEvent event, CallbackInfo callback) {
        if (EnchantedMagazineEvents.canUseReserve(event.getEntity(), event.getShotProfile())) {
            callback.cancel();
        }
    }

    @Inject(method = "onGunShootPre", at = @At("HEAD"), cancellable = true)
    private void artificesassortie$preserveSpellChamber(GunShootEvent.Pre event, CallbackInfo callback) {
        if (EnchantedMagazineEvents.usesReserve(event.getShotProfile())) {
            callback.cancel();
        }
    }
}
