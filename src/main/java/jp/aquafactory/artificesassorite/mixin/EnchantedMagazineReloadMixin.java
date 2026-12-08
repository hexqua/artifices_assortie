package jp.aquafactory.artificesassorite.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.redspace.irons_artifice.data.ReloadResult;
import io.redspace.irons_artifice.item.GunplayManager;
import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazineEvents;
import jp.aquafactory.artificesassorite.item.modifier.jugglingreload.JugglingReloadEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GunplayManager.class, remap = false)
public abstract class EnchantedMagazineReloadMixin {
    @Inject(method = "attemptStartReload", at = @At("RETURN"))
    private static void artificesassortie$invalidateExtraShot(LivingEntity living, ItemStack gun,
                                                              CallbackInfoReturnable<ReloadResult> callback) {
        if (callback.getReturnValue() == ReloadResult.STARTING_RELOAD) {
            JugglingReloadEvents.reloadStarted(living, gun);
        }
    }

    // Spellbullet が装填完了を先頭から返す場合も、呼び出し結果から成功を判定する。
    @WrapMethod(method = "attemptFinishReload")
    private static ReloadResult artificesassortie$afterReload(LivingEntity living, ItemStack gun, int roundsToLoad,
                                                              Operation<ReloadResult> original) {
        ReloadResult result = original.call(living, gun, roundsToLoad);
        if (result == ReloadResult.FINISHED_RELOAD) {
            EnchantedMagazineEvents.refill(living, gun);
            JugglingReloadEvents.reloaded(living, gun);
        }
        return result;
    }
}
