package com.minecraft.fieldmed;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TreatmentConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final TreatmentConfig IFAK = new TreatmentConfig("ifak", "Аптечка", 15, false, List.of(), List.of());
    public static final TreatmentConfig BANDAGE = new TreatmentConfig("bandage", "Бинт", 6, false, List.of(), List.of());
    public static final TreatmentConfig SYRINGE = new TreatmentConfig("syringe", "Шприц", 7, false,
            List.of("minecraft:regeneration 5 2"), List.of());
    public static final TreatmentConfig PANACEA = new TreatmentConfig("panacea", "Панацея", 0, false,
            List.of("minecraft:regeneration 15 2"), List.of("minecraft:poison", "minecraft:wither"));
    public static final TreatmentConfig COLA = new TreatmentConfig("cola", "Кола", 0, true,
            List.of("minecraft:speed 90 1", "minecraft:haste 90 1", "minecraft:regeneration 90 1",
                    "minecraft:resistance 90 1", "minecraft:hunger 30 1"), List.of());
    public static final ModConfigSpec SPEC = BUILDER.build();

    private final ModConfigSpec.IntValue healing;
    private final ModConfigSpec.BooleanValue allowFull;
    private final ModConfigSpec.ConfigValue<List<? extends String>> effects;
    private final ModConfigSpec.ConfigValue<List<? extends String>> remove;

    private TreatmentConfig(String key, String title, int hp, boolean full, List<String> add, List<String> clear) {
        BUILDER.comment(title).push(key);
        healing = BUILDER.comment("Мгновенное лечение в HP. 2 HP = 1 сердце, 0 отключает лечение.")
                .defineInRange("healHP", hp, 0, Integer.MAX_VALUE);
        allowFull = BUILDER.comment("Разрешить при полном здоровье. Снять активный эффект можно всегда.")
                .define("allowAtFullHealth", full);
        effects = BUILDER.comment("Эффекты в формате \"мод:эффект секунды уровень\". Уровень от 1 до 256.",
                "Пример: [\"minecraft:regeneration 5 2\", \"minecraft:speed 10 1\"]. Пустой список: [].")
                .defineListAllowEmpty("effects", add, () -> "minecraft:regeneration 5 1",
                        value -> value instanceof String text && Effect.parse(text) != null);
        remove = BUILDER.comment("Эффекты, снимаемые перед лечением. Например: [\"minecraft:poison\"].")
                .defineListAllowEmpty("removeEffects", clear, () -> "minecraft:poison",
                        value -> value instanceof String text && validId(text));
        BUILDER.pop();
    }

    private static boolean validId(String id) {
        return !id.isBlank() && ResourceLocation.tryParse(id) != null;
    }

    private static Optional<Holder.Reference<MobEffect>> resolve(String id) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        return key == null ? Optional.empty() : BuiltInRegistries.MOB_EFFECT.getHolder(key);
    }

    private record Effect(String id, int seconds, int level) {
        static Effect parse(String text) {
            String[] fields = text.strip().split("\\s+");
            if (fields.length != 3 || !validId(fields[0])) return null;
            try {
                int seconds = Integer.parseInt(fields[1]);
                int level = Integer.parseInt(fields[2]);
                if (seconds < 1 || seconds > Integer.MAX_VALUE / 20 || level < 1 || level > 256) return null;
                return new Effect(fields[0], seconds, level);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
    }

    public boolean canTreat(Player player) {
        if (allowFull.get() || player.getHealth() < player.getMaxHealth()) return true;
        return remove.get().stream().anyMatch(id -> resolve(id).filter(player::hasEffect).isPresent());
    }

    public void apply(Player player) {
        for (String id : remove.get()) resolve(id).ifPresent(player::removeEffect);
        if (healing.get() > 0) player.heal(healing.get());
        for (String entry : effects.get()) {
            Effect effect = Effect.parse(entry);
            if (effect == null) continue;
            resolve(effect.id()).ifPresent(type -> player.addEffect(
                    new MobEffectInstance(type, effect.seconds() * 20, effect.level() - 1)));
        }
    }
}
