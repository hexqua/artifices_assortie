package jp.aquafactory.artificesassorite.datagen;

import io.redspace.irons_artifice.registry.IronsArtificeItems;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.item.augmentation.GunAugmentation;
import jp.aquafactory.artificesassorite.registry.ItemRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public final class ModItemTagsProvider extends ItemTagsProvider {
    private ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper helper) {
        super(output, lookup, CompletableFuture.completedFuture(TagLookup.empty()), ArtificesAssortie.MODID, helper);
    }

    public static void gatherData(GatherDataEvent event) {
        event.getGenerator().addProvider(event.includeServer(), new ModItemTagsProvider(event.getGenerator().getPackOutput(),
                event.getLookupProvider(), event.getExistingFileHelper()));
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider registries) {
        tag(ItemTags.CHEST_ARMOR).add(ItemRegistry.MARSHAL_ARMOR_COAT.get());
        tag(ItemTags.LEG_ARMOR).add(ItemRegistry.MARSHAL_ARMOR_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(ItemRegistry.MARSHAL_ARMOR_BOOTS.get());
        tag(GunAugmentation.AUGMENTABLE_GUNS).add(IronsArtificeItems.FLINTLOCK_PISTOL.get(), IronsArtificeItems.MUSKET.get(),
                IronsArtificeItems.BLUNDERBUSS.get(), IronsArtificeItems.BLACKPOWDER_REVOLVER.get(), IronsArtificeItems.SIX_SHOOTER.get());

        // 鍛冶型未対応.
        tag(ItemTags.TRIMMABLE_ARMOR).remove(
                ItemRegistry.MARSHAL_ARMOR_COAT.get(),
                ItemRegistry.MARSHAL_ARMOR_LEGGINGS.get(),
                ItemRegistry.MARSHAL_ARMOR_BOOTS.get()
        );
    }
}
