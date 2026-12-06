package jp.aquafactory.artificesassorite.item.armor;

import io.redspace.irons_artifice.item.BaseGeoArmorItem;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.Map;

public final class MarshalArmorItem extends BaseGeoArmorItem {
    private static final int DURABILITY_MULTIPLIER = 37;

    // 帽子と同じ耐久倍率と素材を使う,
    // 防御力は帽子が3のため、防具強度無しダイヤ防具相当として設定.
    private static final Holder<ArmorMaterial> MATERIAL = Holder.direct(new ArmorMaterial(
            Map.of(Type.CHESTPLATE, 8, Type.LEGGINGS, 6, Type.BOOTS, 3),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER), List.of(), 0, 0));

    public MarshalArmorItem(Type type, Properties properties) {
        super(MATERIAL, type, properties.durability(type.getDurability(DURABILITY_MULTIPLIER)));
    }
}
