package com.minecraft.fieldmed.item;

import com.minecraft.fieldmed.TreatmentConfig;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class FirstAidKit extends MedicalItem {
    public static final int DURATION = 60;

    public FirstAidKit() {
        super(4, DURATION, TreatmentConfig.IFAK);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        SoundEvent sound = switch (DURATION - remaining) {
            case 11 -> SoundEvents.IRON_TRAPDOOR_OPEN;
            case 21 -> SoundEvents.BUNDLE_REMOVE_ONE;
            case 39 -> SoundEvents.BOTTLE_EMPTY;
            case 32 -> SoundEvents.IRON_TRAPDOOR_CLOSE;
            default -> null;
        };
        if (sound != null) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(), sound, SoundSource.PLAYERS, .32f, 1.65f);
        }
    }
}