package com.minecraft.fieldmed.registry;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.minecraft.fieldmed.TreatmentConfig;
import com.minecraft.fieldmed.item.FirstAidKit;
import com.minecraft.fieldmed.item.MedicalItem;

public class ModItems {
    private static Supplier<MedicalItem> register(String name, Supplier<MedicalItem> factory) {
        MedicalItem item = Registry.register(BuiltInRegistries.ITEM, ResourceLocation.fromNamespaceAndPath("fieldmed", name), factory.get());
        return () -> item;
    }

    public static final int COLA_USE_TICKS = 42;
    public static final Supplier<MedicalItem> COLA = register("cola", () -> new MedicalItem(2, COLA_USE_TICKS, TreatmentConfig.COLA));
    public static final Supplier<MedicalItem> IFAK =
            register("ifak", FirstAidKit::new);
    public static final int BANDAGE_USE_TICKS = 50;
    public static final Supplier<MedicalItem> BANDAGE =
            register("bandage", () -> new MedicalItem(16, BANDAGE_USE_TICKS, TreatmentConfig.BANDAGE));
    public static final Supplier<MedicalItem> SYRINGE =
            register("syringe", () -> new MedicalItem(4, 36, TreatmentConfig.SYRINGE));
    public static final Supplier<MedicalItem> PANACEA =
            register("panacea", () -> new MedicalItem(4, 20, TreatmentConfig.PANACEA));
}