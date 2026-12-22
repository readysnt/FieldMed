package com.minecraft.fieldmed;

import com.minecraft.fieldmed.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class FieldMed implements ModInitializer {
    public void onInitialize() {
        TreatmentConfig.load(FabricLoader.getInstance().getConfigDir().resolve("fieldmed.json"));
        var icon = ModItems.IFAK.get();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("fieldmed","medicine"),
                FabricItemGroup.builder().title(Component.translatable("itemGroup.fieldmed"))
                        .icon(icon::getDefaultInstance).displayItems((ctx, out) -> {
                            out.accept(icon);
                            out.accept(ModItems.BANDAGE.get());
                            out.accept(ModItems.SYRINGE.get());
                            out.accept(ModItems.PANACEA.get());
                            out.accept(ModItems.COLA.get());
                        }).build());
    }
}