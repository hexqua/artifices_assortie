package jp.aquafactory.artificesassorite.client;

import com.google.common.base.Suppliers;
import io.redspace.irons_artifice.client.armor.GenericArmorModel;
import jp.aquafactory.artificesassorite.ArtificesAssortie;
import jp.aquafactory.artificesassorite.item.armor.MarshalArmorItem;
import jp.aquafactory.artificesassorite.item.armor.MarshalGunEffects;
import jp.aquafactory.artificesassorite.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

import java.util.function.Supplier;

@EventBusSubscriber(modid = ArtificesAssortie.MODID, value = Dist.CLIENT)
public final class MarshalArmorRendering {
    private static final ResourceLocation MODEL =
            ResourceLocation.fromNamespaceAndPath(ArtificesAssortie.MODID, "geo/marshal_armor.geo.json");
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ArtificesAssortie.MODID, "textures/geo/marshal_armor.png");

    private MarshalArmorRendering() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        installRenderer(ItemRegistry.MARSHAL_ARMOR_COAT.get());
        installRenderer(ItemRegistry.MARSHAL_ARMOR_LEGGINGS.get());
        installRenderer(ItemRegistry.MARSHAL_ARMOR_BOOTS.get());
    }

    private static void installRenderer(MarshalArmorItem item) {
        item.geoRenderProvider.setValue(new GeoRenderProvider() {
            private final Supplier<GeoArmorRenderer<MarshalArmorItem>> renderer =
                    Suppliers.memoize(() -> new GeoArmorRenderer<>(new GenericArmorModel<MarshalArmorItem>(MODEL, TEXTURE)));

            @Override
            public <T extends LivingEntity> HumanoidModel<?> getGeoArmorRenderer(@Nullable T entity, ItemStack stack,
                    @Nullable EquipmentSlot slot, @Nullable HumanoidModel<T> original) {
                return renderer.get();
            }
        });
    }

    @SubscribeEvent
    public static void addTooltip(AddAttributeTooltipsEvent event) {
        var stack = event.getStack();
        Component description;
        if (stack.is(ItemRegistry.MARSHAL_ARMOR_COAT)) {
            description = Component.translatable(stack.getDescriptionId() + ".desc", MarshalGunEffects.DRAW_WINDOW_TICKS / 20);
        } else if (stack.is(ItemRegistry.MARSHAL_ARMOR_LEGGINGS) || stack.is(ItemRegistry.MARSHAL_ARMOR_BOOTS)) {
            description = Component.translatable(stack.getDescriptionId() + ".desc");
        } else {
            return;
        }
        event.addTooltipLines(Component.literal(" ").append(description).withStyle(ChatFormatting.GOLD));
    }
}
