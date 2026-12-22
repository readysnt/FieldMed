package com.minecraft.fieldmed;

import com.minecraft.fieldmed.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(FieldMed.MODID)
public class FieldMed {
    public static final String MODID = "fieldmed";

    public FieldMed(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, TreatmentConfig.SPEC, "fieldmed-server.toml");
        ModItems.ITEMS.register(bus);
        DeferredRegister<CreativeModeTab> tabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
        tabs.register("medicine", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.fieldmed"))
                .icon(() -> ModItems.IFAK.get().getDefaultInstance())
                .displayItems((params, output) -> ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                .build());
        tabs.register(bus);
    }
}