package jp.aquafactory.artificesassorite.datagen;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import io.redspace.irons_artifice.registry.IronsArtificeItems;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.item.augmentation.AugmentationRecipe;
import jp.aquafactory.artificesassorite.item.modifier.spellimbuement.SpellImbuementRecipe;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

import static jp.aquafactory.artificesassorite.registry.ItemRegistry.*;

public final class VanillaRecipeProvider extends RecipeProvider {
    public VanillaRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        output.accept(id("smithing/modifier_augmentation"), new AugmentationRecipe(), null);
        SpecialRecipeBuilder.special(SpellImbuementRecipe::new)
                .save(output.withConditions(new ModLoadedCondition("irons_spellbooks")), id("crafting/spell_imbuement_school"));
        var createLoaded = new ModLoadedCondition("create");
        var createOutput = output.withConditions(createLoaded);
        var fallback = output.withConditions(new NotCondition(createLoaded));

        var brassSheet = AllItems.BRASS_SHEET.get();
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(brassSheet), RecipeCategory.MISC, BULLET_HEAD_MOLD.get())
                .unlockedBy("has_brass_sheet", has(brassSheet))
                .save(createOutput, id("stonecutting/bullet_head_mold"));
        SingleItemRecipeBuilder.stonecutting(Ingredient.of(brassSheet), RecipeCategory.MISC, ROUND_CASING_MOLD.get())
                .unlockedBy("has_brass_sheet", has(brassSheet))
                .save(createOutput, id("stonecutting/round_casing_mold"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ENCHANTED_MAGAZINE_MODIFIER.get())
                .pattern("GQ ")
                .pattern("EEQ")
                .pattern("GBB")
                .define('G', Items.GOLD_INGOT)
                .define('E', IronsArtificeItems.ENCHANTED_BULLET_MODIFIER.get())
                .define('B', Items.EXPERIENCE_BOTTLE)
                .define('Q', Items.QUARTZ_BLOCK)
                .unlockedBy("has_enchanted_bullet_modifier", has(IronsArtificeItems.ENCHANTED_BULLET_MODIFIER.get()))
                .save(fallback, id("crafting/enchanted_magazine_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, JUGGLING_RELOAD_COIN.get())
                .pattern(" E ")
                .pattern("OSO")
                .pattern(" M ")
                .define('S', IronsArtificeItems.SOULFIRE_COIN.get())
                .define('O', IronsArtificeItems.GUN_OIL.get())
                .define('E', IronsArtificeItems.ENCHANTED_BULLET_MODIFIER.get())
                .define('M', ENCHANTED_MAGAZINE_MODIFIER.get())
                .unlockedBy("has_soulfire_coin", has(IronsArtificeItems.SOULFIRE_COIN.get()))
                .save(fallback, id("crafting/juggling_reload_coin"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, HEALING_OIL_MODIFIER.get())
                .pattern(" M ")
                .pattern("MPM")
                .pattern("CG ")
                .define('M', Items.GLISTERING_MELON_SLICE)
                .define('P', DataComponentIngredient.of(false, DataComponents.POTION_CONTENTS,
                        new PotionContents(Potions.STRONG_HEALING), Items.POTION))
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('G', IronsArtificeItems.GUN_OIL.get())
                .unlockedBy("has_gun_oil", has(IronsArtificeItems.GUN_OIL.get()))
                .save(fallback, id("crafting/healing_oil_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, HARMING_OIL_MODIFIER.get())
                .pattern(" F ")
                .pattern("FPF")
                .pattern("CG ")
                .define('F', Items.FERMENTED_SPIDER_EYE)
                .define('P', DataComponentIngredient.of(false, DataComponents.POTION_CONTENTS,
                        new PotionContents(Potions.STRONG_HARMING), Items.POTION))
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('G', IronsArtificeItems.GUN_OIL.get())
                .unlockedBy("has_gun_oil", has(IronsArtificeItems.GUN_OIL.get()))
                .save(fallback, id("crafting/harming_oil_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, POTION_IMBUEMENT_MODIFIER.get())
                .pattern(" W ")
                .pattern("HPD")
                .pattern("CG ")
                .define('W', Items.NETHER_WART)
                .define('H', HEALING_OIL_MODIFIER.get())
                .define('P', IronsArtificeItems.VENOM_CAPSULE.get())
                .define('D', HARMING_OIL_MODIFIER.get())
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('G', Items.GLASS_BOTTLE)
                .unlockedBy("has_venom_capsule", has(IronsArtificeItems.VENOM_CAPSULE.get()))
                .save(fallback, id("crafting/potion_imbuement_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EXCAVATION_MODIFIER.get())
                .pattern(" P ")
                .pattern("DMD")
                .pattern("FCF")
                .define('P', Items.DIAMOND_PICKAXE)
                .define('D', Items.DIAMOND)
                .define('M', IronsArtificeItems.BREACHING_SHELL.get())
                .define('F', Items.FLINT)
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .unlockedBy("has_clockwork_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(fallback, id("crafting/excavation_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, EXCAVATION_MODIFIER.get())
                .pattern(" D ")
                .pattern("DMD")
                .pattern("FCF")
                .define('D', AllBlocks.MECHANICAL_DRILL.get())
                .define('M', IronsArtificeItems.BREACHING_SHELL.get())
                .define('F', Items.FLINT)
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .unlockedBy("has_clockwork_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(output.withConditions(createLoaded), id("compat/create/excavation_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MODIFIER_AUGMENTATION_KIT.get())
                .pattern("LPL")
                .pattern("CCC")
                .pattern("LNL")
                .define('P', Items.NETHERITE_PICKAXE)
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('L', Items.LEATHER)
                .define('N', Items.NETHERITE_INGOT)
                .unlockedBy("has_netherite_pickaxe", has(Items.NETHERITE_PICKAXE))
                .save(output, id("crafting/modifier_augmentation_kit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, PRECISION_FIRE_MODIFIER.get())
                .pattern(" RG")
                .pattern("SMR")
                .pattern("SS ")
                .define('S', Items.SPECTRAL_ARROW)
                .define('M', IronsArtificeItems.MECHANICAL_COMPONENTS.get())
                .define('R', Items.REDSTONE)
                .define('G', Items.SPYGLASS)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.MECHANICAL_COMPONENTS.get()))
                .save(fallback, id("crafting/precision_fire_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, GYROSCOPE_CALIBRATION_MODIFIER.get())
                .pattern(" Q ")
                .pattern("CPC")
                .pattern(" M ")
                .define('Q', Items.QUARTZ)
                .define('C', Tags.Items.INGOTS_COPPER)
                .define('P', Items.COMPASS)
                .define('M', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .unlockedBy("has_quartz", has(Items.QUARTZ))
                .save(fallback, id("crafting/gyroscope_calibration_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, SHOCK_ABSORBER_MODIFIER.get())
                .pattern(" N ")
                .pattern("SB ")
                .pattern(" M ")
                .define('N', Items.NETHERITE_SCRAP)
                .define('S', Items.SLIME_BALL)
                .define('B', IronsArtificeItems.BUFFER_SPRING.get())
                .define('M', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .unlockedBy("has_netherite_scrap", has(Items.NETHERITE_SCRAP))
                .save(fallback, id("crafting/shock_absorber_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, FORTUNE_MEDAL_MODIFIER.get())
                .pattern(" D ")
                .pattern("GMG")
                .pattern(" R ")
                .define('D', Tags.Items.DYES_GREEN)
                .define('G', Items.GOLD_INGOT)
                .define('M', IronsArtificeItems.MECHANICAL_COMPONENTS.get())
                .define('R', Items.RABBIT_FOOT)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.MECHANICAL_COMPONENTS.get()))
                .save(fallback, id("crafting/fortune_medal_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ITEM_TRANSFER_MODIFIER.get())
                .pattern("MI ")
                .pattern("ECE")
                .pattern(" GM")
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('M', IronsArtificeItems.MECHANICAL_COMPONENTS.get())
                .define('E', Items.ENDER_PEARL)
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GOLD_INGOT)
                .unlockedBy("has_clockwork_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(output, id("crafting/item_transfer_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, GRIP_HOLD_STABILIZATION_MODIFIER.get())
                .pattern(" V ")
                .pattern("HMH")
                .pattern("LIL")
                .define('V', IronsArtificeItems.GAS_VENT.get())
                .define('H', IronsArtificeItems.HAIR_TRIGGER.get())
                .define('M', IronsArtificeItems.MECHANICAL_COMPONENTS.get())
                .define('L', Items.LEATHER)
                .define('I', Items.IRON_BLOCK)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.MECHANICAL_COMPONENTS.get()))
                .save(fallback, id("crafting/grip_hold_stabilization_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GEARWORK_REPEATER.get())
                .pattern("N  ")
                .pattern(" RB")
                .pattern(" WC")
                .define('N', Items.NETHERITE_INGOT)
                .define('W', ItemTags.LOGS)
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('B', IronsArtificeItems.BULLET_BOX.get())
                .define('R', IronsArtificeItems.MECHANICAL_REPEATER.get())
                .unlockedBy("has_clockwork_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(fallback, id("crafting/gearwork_repeater"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ECHOWORK_LONG_GUN.get())
                .pattern("I  ")
                .pattern(" EC")
                .pattern(" WG")
                .define('I', Items.IRON_INGOT)
                .define('E', Items.ECHO_SHARD)
                .define('W', ItemTags.LOGS)
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('G', IronsArtificeItems.ANTIGRAVITY_MODIFIER.get())
                .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
                .save(fallback, id("crafting/echowork_long_gun"));

        // Create 用でも通常の作業台で作れるよう、バニラ形式として生成する。
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, GRIP_HOLD_STABILIZATION_MODIFIER.get())
                .pattern(" V ")
                .pattern("HMH")
                .pattern("CIC")
                .define('V', IronsArtificeItems.GAS_VENT.get())
                .define('H', IronsArtificeItems.HAIR_TRIGGER.get())
                .define('M', IronsArtificeItems.MECHANICAL_COMPONENTS.get())
                .define('C', AllItems.CARDBOARD.get())
                .define('I', Items.IRON_BLOCK)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.MECHANICAL_COMPONENTS.get()))
                .save(output.withConditions(createLoaded), id("compat/create/grip_hold_stabilization_modifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, GEARWORK_REPEATER.get())
                .pattern("N  ")
                .pattern(" RB")
                .pattern(" WC")
                .define('N', Items.NETHERITE_INGOT)
                .define('W', ItemTags.LOGS)
                .define('C', AllItems.PRECISION_MECHANISM)
                .define('B', IronsArtificeItems.BULLET_BOX.get())
                .define('R', IronsArtificeItems.MECHANICAL_REPEATER.get())
                .unlockedBy("has_precision_mechanism", has(AllItems.PRECISION_MECHANISM.get()))
                .save(output.withConditions(createLoaded), id("compat/create/gearwork_repeater"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ECHOWORK_LONG_GUN.get())
                .pattern("I  ")
                .pattern(" EC")
                .pattern(" WG")
                .define('I', Items.IRON_INGOT)
                .define('E', Items.ECHO_SHARD)
                .define('W', ItemTags.LOGS)
                .define('C', AllItems.PRECISION_MECHANISM)
                .define('G', IronsArtificeItems.ANTIGRAVITY_MODIFIER.get())
                .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
                .save(output.withConditions(createLoaded), id("compat/create/echowork_long_gun"));

        // 入手時期がMODに左右されないようにCreate 導入時でもレシピを変更しない.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, STANDING_SNIPE_MODIFIER.get())
                .pattern(" A ")
                .pattern("RCG")
                .pattern("ADA")
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('R', Items.REDSTONE)
                .define('D', Items.POLISHED_DEEPSLATE)
                .define('G', Items.DIAMOND)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, MOVING_FIRE_MODIFIER.get())
                .pattern(" A ")
                .pattern("RCG")
                .pattern("ASA")
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('R', Items.REDSTONE)
                .define('S', Items.SUGAR)
                .define('G', Items.DIAMOND)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MARSHAL_ARMOR_COAT.get())
                .pattern("L L")
                .pattern("LAL")
                .pattern("LGL")
                .define('A', Items.LEATHER_CHESTPLATE)
                .define('G', GYROSCOPE_CALIBRATION_MODIFIER.get())
                .define('L', Items.LEATHER)
                .unlockedBy("has_gyroscope_calibration_modifier", has(GYROSCOPE_CALIBRATION_MODIFIER.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MARSHAL_ARMOR_LEGGINGS.get())
                .pattern("LGL")
                .pattern("LAL")
                .pattern("L L")
                .define('A', Items.LEATHER_LEGGINGS)
                .define('G', GRIP_HOLD_STABILIZATION_MODIFIER.get())
                .define('L', Items.LEATHER)
                .unlockedBy("has_grip_hold_stabilization_modifier", has(GRIP_HOLD_STABILIZATION_MODIFIER.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, MARSHAL_ARMOR_BOOTS.get())
                .pattern("LAL")
                .pattern("SCS")
                .define('C', IronsArtificeItems.CLOCKWORK_COMPONENTS.get())
                .define('A', Items.LEATHER_BOOTS)
                .define('S', IronsArtificeItems.BUFFER_SPRING)
                .define('L', Items.LEATHER)
                .unlockedBy("has_mechanical_components", has(IronsArtificeItems.CLOCKWORK_COMPONENTS.get()))
                .save(output);

        // RecipeProvider の名前は固定のため、一つの Provider から形式別の生成処理へ委譲する。
        CreateRecipes.buildRecipes(output);
        SpellbooksRecipes.buildRecipes(output);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ArtificesAssortie.MODID, path);
    }
}
