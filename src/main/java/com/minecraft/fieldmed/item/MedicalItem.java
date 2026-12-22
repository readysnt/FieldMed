package com.minecraft.fieldmed.item;

import com.minecraft.fieldmed.registry.ModItems;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import com.minecraft.fieldmed.TreatmentConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class MedicalItem extends Item {
    private final int useTicks;
    private final TreatmentConfig treatment;

    public MedicalItem(int stackSize, int useTicks, TreatmentConfig treatment) {
        super(new Item.Properties().stacksTo(stackSize));
        this.useTicks = useTicks;
        this.treatment = treatment;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (level.isClientSide) return;
        int tick = useTicks - remaining;
        SoundEvent sound = null;
        if (stack.is(ModItems.BANDAGE.get())) {
            sound = switch (tick) {
                case 7, 22 -> SoundEvents.ARMOR_EQUIP_LEATHER.value();
                case 14, 29, 38 -> SoundEvents.WOOL_STEP;
                case 42 -> SoundEvents.WOOL_BREAK;
                default -> null;
            };
        } else if (stack.is(ModItems.SYRINGE.get())) {
            sound = switch (tick) {
                case 4, 29 -> SoundEvents.ARMOR_EQUIP_LEATHER.value();
                case 12 -> SoundEvents.WOOL_HIT;
                case 14 -> SoundEvents.STONE_BUTTON_CLICK_ON;
                case 17 -> SoundEvents.BOTTLE_EMPTY;
                default -> null;
            };
            if (sound != null) level.playSound(null, user.getX(), user.getY(), user.getZ(), sound,
                    SoundSource.PLAYERS, tick == 17 ? .14f : .24f, 1.05f + (tick % 5) * .09f);
            return;
        } else if (stack.is(ModItems.COLA.get())) {
            sound = switch (tick) {
                case 5 -> SoundEvents.IRON_TRAPDOOR_OPEN;
                case 6 -> SoundEvents.CANDLE_EXTINGUISH;
                case 23 -> SoundEvents.GENERIC_DRINK;
                default -> null;
            };
        } else if (stack.is(ModItems.PANACEA.get())) {
            sound = switch (tick) {
                case 4 -> SoundEvents.ITEM_FRAME_REMOVE_ITEM;
                case 7 -> SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_OFF;
                case 16 -> SoundEvents.GENERIC_DRINK;
                default -> null;
            };
        }
        if (sound != null) {
            float volume = sound == SoundEvents.CANDLE_EXTINGUISH ? .13f : .32f;
            level.playSound(null, user.getX(), user.getY(), user.getZ(), sound, SoundSource.PLAYERS, volume, 1.65f);
        }
    }
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return useTicks;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!treatment.canTreat(player)) return InteractionResultHolder.pass(stack);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide || !(entity instanceof Player player) || !treatment.canTreat(player)) return stack;

        treatment.apply(player);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return stack;
    }
}
