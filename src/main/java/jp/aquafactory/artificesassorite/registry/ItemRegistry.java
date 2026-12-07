package jp.aquafactory.artificesassorite.registry;

import io.redspace.irons_artifice.item.GunItem;
import io.redspace.irons_artifice.modifier.ModifierItem;
import jp.aquafactory.artificesassorite.item.armor.MarshalArmorItem;
import jp.aquafactory.artificesassorite.item.gun.GunProfiles;
import jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine.EnchantedMagazineItem;
import jp.aquafactory.artificesassorite.item.modifier.excavation.ExcavationModifier;
import jp.aquafactory.artificesassorite.item.modifier.spellimbuement.SpellImbuementItem;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.item.modifier.fortunemedal.FortuneMedalModifier;
import jp.aquafactory.artificesassorite.item.modifier.gripholdstabilization.GripHoldStabilizationModifier;
import jp.aquafactory.artificesassorite.item.modifier.gyroscope.GyroscopeCalibrationModifier;
import jp.aquafactory.artificesassorite.item.modifier.shockabsorber.ShockAbsorberModifier;
import jp.aquafactory.artificesassorite.item.modifier.itemtransfer.ItemTransferModifier;
import jp.aquafactory.artificesassorite.item.modifier.jugglingreload.JugglingReloadModifier;
import jp.aquafactory.artificesassorite.item.modifier.movementfire.MovementFireModifier;
import jp.aquafactory.artificesassorite.item.modifier.precisionfire.PrecisionFireModifier;
import jp.aquafactory.artificesassorite.item.modifier.potionoil.OilModifier;
import jp.aquafactory.artificesassorite.item.modifier.potionimbuement.PotionImbuementItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ItemRegistry {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ArtificesAssortie.MODID);
    public static final DeferredItem<GunItem> GEARWORK_REPEATER = ITEMS.registerItem("gearwork_repeater",
            properties -> new GunItem(properties, GunProfiles.GEARWORK_REPEATER));
    public static final DeferredItem<GunItem> ECHOWORK_LONG_GUN = ITEMS.registerItem("echowork_long_gun",
            properties -> new GunItem(properties, GunProfiles.ECHOWORK_LONG_GUN));
    public static final DeferredItem<MarshalArmorItem> MARSHAL_ARMOR_COAT = ITEMS.registerItem("marshal_armor_coat",
            properties -> new MarshalArmorItem(ArmorItem.Type.CHESTPLATE, properties));
    public static final DeferredItem<MarshalArmorItem> MARSHAL_ARMOR_LEGGINGS = ITEMS.registerItem("marshal_armor_leggings",
            properties -> new MarshalArmorItem(ArmorItem.Type.LEGGINGS, properties));
    public static final DeferredItem<MarshalArmorItem> MARSHAL_ARMOR_BOOTS = ITEMS.registerItem("marshal_armor_boots",
            properties -> new MarshalArmorItem(ArmorItem.Type.BOOTS, properties));
    public static final DeferredItem<Item> MODIFIER_AUGMENTATION_KIT = ITEMS.registerSimpleItem("modifier_augmentation_kit");
    public static final DeferredItem<SpellImbuementItem> SPELL_IMBUEMENT_MODIFIER = ITEMS.registerItem("spell_imbuement_modifier",
            properties -> new SpellImbuementItem(properties.stacksTo(1)));
    public static final DeferredItem<ModifierItem> PRECISION_FIRE_MODIFIER = ITEMS.registerItem("precision_fire_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new PrecisionFireModifier()));
    public static final DeferredItem<ModifierItem> GRIP_HOLD_STABILIZATION_MODIFIER = ITEMS.registerItem("grip_hold_stabilization_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new GripHoldStabilizationModifier()));

    public static final DeferredItem<ModifierItem> FORTUNE_MEDAL_MODIFIER = ITEMS.registerItem("fortune_medal_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new FortuneMedalModifier()));
    public static final DeferredItem<ModifierItem> ITEM_TRANSFER_MODIFIER = ITEMS.registerItem("item_transfer_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new ItemTransferModifier()));
    public static final DeferredItem<ModifierItem> EXCAVATION_MODIFIER = ITEMS.registerItem("excavation_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new ExcavationModifier()));
    public static final DeferredItem<ModifierItem> HEALING_OIL_MODIFIER = ITEMS.registerItem("healing_oil_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new OilModifier(true)));
    public static final DeferredItem<ModifierItem> HARMING_OIL_MODIFIER = ITEMS.registerItem("harming_oil_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new OilModifier(false)));
    public static final DeferredItem<Item> INCOMPLETE_PRECISION_FIRE_MODIFIER = ITEMS.registerSimpleItem("incomplete_precision_fire_modifier");
    public static final DeferredItem<PotionImbuementItem> POTION_IMBUEMENT_MODIFIER = ITEMS.registerItem("potion_imbuement_modifier",
            properties -> new PotionImbuementItem(properties.stacksTo(1)));
    public static final DeferredItem<ModifierItem> STANDING_SNIPE_MODIFIER = ITEMS.registerItem("standing_snipe_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), MovementFireModifier.STANDING_SNIPE));
    public static final DeferredItem<ModifierItem> MOVING_FIRE_MODIFIER = ITEMS.registerItem("moving_fire_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), MovementFireModifier.MOVING_FIRE));
    public static final DeferredItem<ModifierItem> GYROSCOPE_CALIBRATION_MODIFIER = ITEMS.registerItem("gyroscope_calibration_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new GyroscopeCalibrationModifier()));
    public static final DeferredItem<ModifierItem> SHOCK_ABSORBER_MODIFIER = ITEMS.registerItem("shock_absorber_modifier",
            properties -> new ModifierItem(properties.stacksTo(1), new ShockAbsorberModifier()));
    public static final DeferredItem<EnchantedMagazineItem> ENCHANTED_MAGAZINE_MODIFIER = ITEMS.registerItem("enchanted_magazine_modifier",
            properties -> new EnchantedMagazineItem(properties.stacksTo(1)));
    public static final DeferredItem<ModifierItem> JUGGLING_RELOAD_COIN = ITEMS.registerItem("juggling_reload_coin",
            properties -> new ModifierItem(properties.stacksTo(1), new JugglingReloadModifier()));
    public static final DeferredItem<Item> INCOMPLETE_JUGGLING_RELOAD_COIN = ITEMS.registerSimpleItem("incomplete_juggling_reload_coin");
    public static final DeferredItem<Item> INCOMPLETE_ENCHANTED_MAGAZINE_MODIFIER = ITEMS.registerSimpleItem("incomplete_enchanted_magazine_modifier");
    public static final DeferredItem<Item> INCOMPLETE_GYROSCOPE_CALIBRATION_MODIFIER = ITEMS.registerSimpleItem("incomplete_gyroscope_calibration_modifier");
    public static final DeferredItem<Item> INCOMPLETE_SHOCK_ABSORBER_MODIFIER = ITEMS.registerSimpleItem("incomplete_shock_absorber_modifier");
    public static final DeferredItem<Item> INCOMPLETE_FORTUNE_MEDAL_MODIFIER = ITEMS.registerSimpleItem("incomplete_fortune_medal_modifier");
    public static final DeferredItem<Item> INCOMPLETE_MODIFIER_AUGMENTATION_KIT = ITEMS.registerSimpleItem("incomplete_modifier_augmentation_kit");
    public static final DeferredItem<Item> INCOMPLETE_HEALING_OIL_MODIFIER = ITEMS.registerSimpleItem("incomplete_healing_oil_modifier");
    public static final DeferredItem<Item> INCOMPLETE_HARMING_OIL_MODIFIER = ITEMS.registerSimpleItem("incomplete_harming_oil_modifier");
    public static final DeferredItem<Item> INCOMPLETE_POTION_IMBUEMENT_MODIFIER = ITEMS.registerSimpleItem("incomplete_potion_imbuement_modifier");
    public static final DeferredItem<Item> BULLET_HEAD_MOLD = ITEMS.registerSimpleItem("bullet_head_mold");
    public static final DeferredItem<Item> ROUND_CASING_MOLD = ITEMS.registerSimpleItem("round_casing_mold");
    public static final DeferredItem<Item> BULLET_HEAD = ITEMS.registerSimpleItem("bullet_head");
    public static final DeferredItem<Item> EMPTY_CASING = ITEMS.registerSimpleItem("empty_casing");
    public static final DeferredItem<Item> PINCH_OF_GUNPOWDER = ITEMS.registerSimpleItem("pinch_of_gunpowder");
    public static final DeferredItem<Item> INCOMPLETE_BULLET = ITEMS.registerSimpleItem("incomplete_bullet");

    private ItemRegistry() {}
}
