package org.betterx.betternether.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

@Mod.EventBusSubscriber(modid = "betternether", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BackportSpearModels {
    private static final Set<String> SPEARS = Set.of("cincinnasite_spear", "cincinnasite_spear_diamond", "nether_ruby_spear", "flaming_ruby_spear");

    private BackportSpearModels() {
    }

    @SubscribeEvent
    public static void register(ModelEvent.RegisterAdditional event) {
        if (ModList.get().isLoaded("vanillabackport")) SPEARS.forEach(name -> event.register(bakedId(name)));
    }

    private static ModelResourceLocation bakedId(String name) {
        return new ModelResourceLocation(new ResourceLocation("betternether", name + "_in_hand"), "inventory");
    }

    public static BakedModel inHand(ModelManager manager, ItemStack stack, BakedModel inventoryModel) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!"betternether".equals(id.getNamespace()) || !SPEARS.contains(id.getPath())) return inventoryModel;
        String item = id.getPath();
        return manager.getModel(bakedId(item));
    }
}
