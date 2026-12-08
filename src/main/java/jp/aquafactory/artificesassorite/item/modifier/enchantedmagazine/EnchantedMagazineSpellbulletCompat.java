package jp.aquafactory.artificesassorite.item.modifier.enchantedmagazine;

import com.ironsspellbullet.event.ActiveSpellBulletManager;
import com.ironsspellbullet.event.ReloadHelper;
import io.redspace.irons_artifice.item.BulletContainerContents;
import io.redspace.irons_artifice.item.BulletContainerItem;
import io.redspace.irons_artifice.registry.DataComponentRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.util.ArrayList;

final class EnchantedMagazineSpellbulletCompat {
    private EnchantedMagazineSpellbulletCompat() {}

    static boolean isLoaded() {
        return ModList.get().isLoaded("irons_spell_bullet");
    }

    static boolean isNormalSelected(Player player) {
        return Loaded.isNormalSelected(player);
    }

    static long takeNormalAmmo(Player player, long missing) {
        return player.hasInfiniteMaterials() ? missing : Loaded.takeNormalAmmo(player, missing);
    }

    // MOD の導入確認後にだけ Spellbullet のクラスを解決する。
    private static final class Loaded {
        private static boolean isNormalSelected(Player player) {
            return ActiveSpellBulletManager.NORMAL_BULLET.equals(ActiveSpellBulletManager.getSelectedSpell(player.getUUID()));
        }

        private static long takeNormalAmmo(Player player, long missing) {
            var inventory = player.getInventory();
            long remaining = missing;
            for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
                remaining -= takeFromStack(inventory.getItem(slot), remaining);
            }
            for (int slot = 0; slot < inventory.getContainerSize() && remaining > 0; slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (stack.getItem() instanceof BulletContainerItem) {
                    remaining -= takeFromContainer(stack, remaining);
                }
            }
            return missing - remaining;
        }

        private static int takeFromStack(ItemStack stack, long missing) {
            if (!ReloadHelper.isNormalBullet(stack)) {
                return 0;
            }
            int taken = (int) Math.min(missing, stack.getCount());
            stack.shrink(taken);
            return taken;
        }

        private static long takeFromContainer(ItemStack container, long missing) {
            var contents = BulletContainerItem.contents(container);
            var kept = new ArrayList<ItemStack>(contents.size());
            long remaining = missing;
            for (ItemStack stored : contents.stacks()) {
                ItemStack copy = stored.copy();
                remaining -= takeFromStack(copy, remaining);
                if (!copy.isEmpty()) {
                    kept.add(copy);
                }
            }
            if (remaining != missing) {
                container.set(DataComponentRegistry.BULLET_POUCH.get(), new BulletContainerContents(contents.capacity(), kept));
            }
            return missing - remaining;
        }
    }
}
