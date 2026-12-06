package org.betterx.betternether.integration;

import com.blackgear.vanillabackport.common.level.items.spear.SpearItem;
import org.betterx.betternether.items.materials.BNToolMaterial;
import org.betterx.betternether.registry.NetherItems;
import org.betterx.betternether.registry.NetherEnchantments;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.betterx.betternether.interfaces.InitialStackStateProvider;

import java.util.Map;

public final class VanillaBackportSpears {
    private VanillaBackportSpears() {
    }

    public static void register() {
        NetherItems.registerTool("cincinnasite_spear", new SpearItem(BNToolMaterial.CINCINNASITE,
                0.95F, 0.95F, 0.6F, 2.5F, 11.0F, 6.75F, 5.1F, 11.25F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("cincinnasite_spear_diamond", new SpearItem(BNToolMaterial.CINCINNASITE_DIAMOND,
                1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("nether_ruby_spear", new SpearItem(BNToolMaterial.NETHER_RUBY,
                1.05F, 1.075F, 0.5F, 3.0F, 10.0F, 6.5F, 5.1F, 10.0F, 4.6F, new Item.Properties()));
        NetherItems.registerTool("flaming_ruby_spear", new FirerubySpear());
    }

    private static final class FirerubySpear extends SpearItem implements InitialStackStateProvider {
        private FirerubySpear() {
            super(BNToolMaterial.FLAMING_RUBY, 1.15F, 1.2F, 0.4F, 2.5F, 9.0F, 5.5F, 5.1F,
                    8.75F, 4.6F, new Item.Properties().fireResistant());
        }

        @Override
        public void putEnchantments(ItemStack stack, Map<Enchantment, Integer> defaultEnchantments) {
            defaultEnchantments.put(NetherEnchantments.RUBY_FIRE, 1);
            EnchantmentHelper.setEnchantments(defaultEnchantments, stack);
        }
    }
}
