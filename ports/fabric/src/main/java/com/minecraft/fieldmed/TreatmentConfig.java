package com.minecraft.fieldmed;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import java.nio.file.Files;
import java.nio.file.Path;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;

public final class TreatmentConfig {
    public static final TreatmentConfig IFAK = new TreatmentConfig("ifak", "Аптечка", 15, false, List.of(), List.of());
    public static final TreatmentConfig BANDAGE = new TreatmentConfig("bandage", "Бинт", 6, false, List.of(), List.of());
    public static final TreatmentConfig SYRINGE = new TreatmentConfig("syringe", "Шприц", 7, false,
            List.of("minecraft:regeneration 5 2"), List.of());
    public static final TreatmentConfig PANACEA = new TreatmentConfig("panacea", "Панацея", 0, false,
            List.of("minecraft:regeneration 15 2"), List.of("minecraft:poison", "minecraft:wither"));
    public static final TreatmentConfig COLA = new TreatmentConfig("cola", "Кола", 0, true,
            List.of("minecraft:speed 90 1", "minecraft:haste 90 1", "minecraft:regeneration 90 1",
                    "minecraft:resistance 90 1", "minecraft:hunger 30 1"), List.of());
    private record Values(int healHP, boolean allowAtFullHealth, List<String> effects, List<String> removeEffects) {}
    private final String key;
    private Values values;

    private TreatmentConfig(String key, String title, int hp, boolean full, List<String> add, List<String> clear) {
        this.key = key;
        values = new Values(hp,full,add,clear);
    }

    public static void load(Path path) {
        var gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            var json = Files.exists(path) ? gson.fromJson(Files.readString(path), JsonObject.class) : new JsonObject();
            for (var entry : List.of(IFAK, BANDAGE, SYRINGE, PANACEA, COLA)) {
                if (json.has(entry.key)) {
                    Values v = gson.fromJson(json.get(entry.key), Values.class);
                    if (v != null && v.healHP >= 0 && v.effects != null && v.removeEffects != null
                            && v.effects.stream().allMatch(s -> s != null && Effect.parse(s) != null)
                            && v.removeEffects.stream().allMatch(s -> s != null && validId(s))) entry.values = v;
                } else json.add(entry.key, gson.toJsonTree(entry.values));
            }
            if (!Files.exists(path)) Files.writeString(path, gson.toJson(json));
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("Cannot read FieldMed config {}", path, e);
        }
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
        if (values.allowAtFullHealth || player.getHealth() < player.getMaxHealth()) return true;
        return values.removeEffects.stream().anyMatch(id -> resolve(id).filter(player::hasEffect).isPresent());
    }

    public void apply(Player player) {
        for (String id : values.removeEffects) resolve(id).ifPresent(player::removeEffect);
        if (values.healHP > 0) player.heal(values.healHP);
        for (String entry : values.effects) {
            Effect effect = Effect.parse(entry);
            if (effect == null) continue;
            resolve(effect.id()).ifPresent(type -> player.addEffect(
                    new MobEffectInstance(type, effect.seconds() * 20, effect.level() - 1)));
        }
    }
}