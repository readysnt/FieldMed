package com.minecraft.fieldmed.registry;

import com.minecraft.fieldmed.FieldMed;
import com.minecraft.fieldmed.TreatmentConfig;
import com.minecraft.fieldmed.item.FirstAidKit;
import com.minecraft.fieldmed.item.MedicalItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FieldMed.MODID);

    public static final int COLA_USE_TICKS = 42;
    public static final DeferredItem<MedicalItem> COLA = ITEMS.register("cola", () -> new MedicalItem(2, COLA_USE_TICKS, TreatmentConfig.COLA));
    public static final DeferredItem<MedicalItem> IFAK =
            ITEMS.register("ifak", FirstAidKit::new);
    public static final int BANDAGE_USE_TICKS = 50;
    public static final DeferredItem<MedicalItem> BANDAGE =
            ITEMS.register("bandage", () -> new MedicalItem(16, BANDAGE_USE_TICKS, TreatmentConfig.BANDAGE));
    public static final DeferredItem<MedicalItem> SYRINGE =
            ITEMS.register("syringe", () -> new MedicalItem(4, 36, TreatmentConfig.SYRINGE));
    public static final DeferredItem<MedicalItem> PANACEA =
            ITEMS.register("panacea", () -> new MedicalItem(4, 20, TreatmentConfig.PANACEA));
}