package com.minecraft.fieldmed;

import com.minecraft.fieldmed.registry.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Mod(value = FieldMed.MODID, dist = Dist.CLIENT)
public class FieldMedClient {
    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(ResourceLocation.fromNamespaceAndPath(FieldMed.MODID, "item/" + name));
    }

    private static final ModelResourceLocation VIAL = part("vial"), VIAL_LID = part("vial_lid"), CAPSULE = part("capsule"), TRAY = part("tray"), LID = part("lid"),
            NEEDLE = part("needle"), PEN = part("pen"), TRIGGER = part("trigger"),
            ROLL = part("bandage"), GAUZE = part("gauze"), CAN = part("can"), TAB = part("pull_tab"), PISTON = part("piston");

    public FieldMedClient(IEventBus bus) {
        bus.addListener((ModelEvent.RegisterAdditional event) -> {
            event.register(VIAL);
            event.register(VIAL_LID);
            event.register(CAPSULE);
            event.register(TRAY);
            event.register(LID);
            event.register(NEEDLE);
            event.register(PISTON);
            event.register(PEN);
            event.register(TRIGGER);
            event.register(ROLL);
            event.register(GAUZE);
            event.register(CAN);
            event.register(TAB);
        });
        NeoForge.EVENT_BUS.addListener(this::render);
        NeoForge.EVENT_BUS.addListener(this::tick);
    }

    private static float ease(float tick, float from, float to) {
        float t = Mth.clamp((tick - from) / (to - from), 0, 1);
        return t * t * (3 - 2 * t);
    }

    // Cubic Hermite segments with time-aware tangents preserve velocity through keyframes.
    private record Key(float tick, float x, float y, float z) {
        Vector3f point() { return new Vector3f(x, y, z); }
    }

    private static Vector3f sample(float t, Key[] keys) {
        int i = 0;
        while (i + 1 < keys.length && keys[i + 1].tick < t) i++;
        if (i == keys.length - 1 || t <= keys[0].tick) return keys[i].point();
        Key a = keys[Math.max(0, i - 1)], b = keys[i], c = keys[i + 1], d = keys[Math.min(i + 2, keys.length - 1)];
        float span = c.tick - b.tick;
        float u = (t - b.tick) / span;
        return b.point().lerp(c.point(), u * u * (3 - 2 * u))
                .fma(span * u * (1 - u) * (1 - u) / (c.tick - a.tick), c.point().sub(a.point()))
                .fma(span * u * u * (u - 1) / (d.tick - b.tick), d.point().sub(b.point()));
    }

    // Camera space. Negative Z points forward, 20 ticks per second.
    // Match the vanilla right-hand transform and ifak.json at both ends.
    private static final Key[] CASE = {
        new Key(0,19.6f,-16.01f,-25.2f), new Key(3,19,-15,-25.6f),
        new Key(9,14,-9,-26), new Key(11,13.7f,-8.7f,-26),
        new Key(12.5f,14.7f,-9.6f,-26.5f), new Key(16,13.8f,-8.5f,-26),
        new Key(21,13,-8.8f,-26), new Key(25,13.7f,-9.4f,-26.4f),
        new Key(32,17,-16,-26), new Key(37,19,-23,-25),
        new Key(45,19.5f,-23.5f,-25), new Key(51,19,-19,-25),
        new Key(57,19.4f,-15.7f,-25.2f), new Key(60,19.6f,-16.01f,-25.2f)
    };
    private static final Key[] TILT = {
        new Key(0,24,-24,0), new Key(8,28,-15,3), new Key(11,26,-13,2),
        new Key(13,34,-19,-7), new Key(17,25,-13,3), new Key(22,27,-14,1),
        new Key(30,34,-22,-12), new Key(36,20,-28,-8),
        new Key(48,21,-26,-6), new Key(57,25,-23,1), new Key(60,24,-24,0)
    };
    // Offset from the left latch before contact, then from the injector grip.
    private static final Key[] REACH = {
        new Key(0,-30,-16,10), new Key(5,-19,-6,6), new Key(8,-10,3,3),
        new Key(11,0,0,0), new Key(13,-1,3,-1), new Key(16,-3,6,0),
        new Key(19,-1,3,0), new Key(21,0,0,0), new Key(22,0,0,0)
    };
    // Lift out of the tray, wind up, drive across the body and withdraw.
    private static final Key[] PATH = {
        new Key(21,12,-9,-24), new Key(24,10,-4,-23), new Key(28,1,1,-21),
        new Key(33,-6,0,-18), new Key(36,-8,1,-17),
        new Key(39,1,-2,-13), new Key(45,1,-2,-13),
        new Key(49,-5,1,-17), new Key(53,-10,-3,-17), new Key(60,-21,-19,-12)
    };

    private void render(RenderHandEvent event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean use = player.isUsingItem();
        var stack = use ? player.getUseItem() : event.getItemStack();
        boolean syringe = stack.is(ModItems.SYRINGE.get());
        boolean pill = stack.is(ModItems.PANACEA.get());
        boolean cola = stack.is(ModItems.COLA.get());
        boolean wrap = stack.is(ModItems.BANDAGE.get());
        if (!use && !(wrap || syringe || cola || (pill && pills
                && event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND))) return;
        if (!wrap && !pill && !syringe && !cola && !stack.is(ModItems.IFAK.get())) return;
        event.setCanceled(true);
        if (use && event.getHand() != player.getUsedItemHand()) return;
        float progress = use ? Mth.clamp((player.getTicksUsingItem() + event.getPartialTick())
                / stack.getUseDuration(player), 0, 1) : 0;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(1/35f, 1/35f, 1/35f);
        if (wrap || pill || syringe || cola) {
            if (pill) {
                panacea(event, player, use ? progress * 20 : player.tickCount - equippedAt + event.getPartialTick(), use);
            } else {
                if (event.getHand() == net.minecraft.world.InteractionHand.OFF_HAND) pose.scale(-1,1,1);
                if (!use) pose.translate(0, .25f * Mth.sin((player.tickCount + event.getPartialTick()) * .11f)
                        - 18 * event.getEquipProgress(), 0);
                if (wrap) bandage(event, player, progress * ModItems.BANDAGE_USE_TICKS, use);
                else if (syringe) syringe(event, player, progress * 100);
                else cola(event, player, progress * ModItems.COLA_USE_TICKS, use);
            }
            pose.popPose();
            return;
        }
        float t = progress * 60;
        float kick = ease(t, 38, 39.5f) - ease(t, 39.5f, 42);
        Vector3f box = sample(t, CASE);
        float size = Mth.lerp(ease(t, 0, 9) - ease(t, 51, 60), 35f * .62f / 16f, 1f);
        Vector3f angles = sample(t, TILT).mul(Mth.DEG_TO_RAD);
        Quaternionf rotation = new Quaternionf().rotationXYZ(angles.x, angles.y, angles.z);
        Vector3f wrist = rotation.transform(new Vector3f(1,-4,1)).mul(size).add(box);
        arm(event, player, true, wrist.x, wrist.y, wrist.z, 10, -10, 14);

        pose.pushPose();
        pose.translate(box.x, box.y, box.z);
        pose.mulPose(rotation);
        pose.scale(size, size, size);
        draw(event, TRAY);
        float lid = -128 * ease(t, 11, 14) + 25 * ease(t, 14, 16.5f)
                - 8 * ease(t, 16.5f, 19) + 111 * ease(t, 27, 32);
        pose.translate(0, .5, -4.5);
        pose.mulPose(Axis.XP.rotationDegrees(lid));
        pose.translate(0, -.5, 4.5);
        draw(event, LID);
        pose.popPose();

        renderInjector(event, player, t, box, rotation, kick);
        pose.popPose();
    }

    private static void renderInjector(RenderHandEvent event, LocalPlayer player, float t, Vector3f box,
                                       Quaternionf rotation, float kick) {
        float lift = ease(t, 21, 24);
        float contact = ease(t, 36, 39) - ease(t, 45, 49);
        float press = ease(t, 39, 45);
        float yaw = 32 * ease(t, 23, 34) - 47 * ease(t, 46, 57);
        float pitch = 14 * ease(t, 21, 27) - 37 * ease(t, 27, 36) + 4 * kick + 36 * ease(t, 45, 54);
        Quaternionf needle = new Quaternionf(rotation).rotateY(Mth.PI).slerp(
                new Quaternionf().rotationY(-yaw * Mth.DEG_TO_RAD).rotateZ(pitch * Mth.DEG_TO_RAD)
                        .rotateY(Mth.PI), lift);
        Vector3f center = rotation.transform(new Vector3f(0,0,2)).add(box).lerp(sample(t, PATH), lift);
        // Aim just below the lower right edge, keeping the barrel in view.
        center.lerp(new Vector3f(11, -9 - .35f * kick, -16), contact);

        Vector3f latch = rotation.transform(new Vector3f(-7,1,5)).add(box);
        Vector3f grip = needle.transform(new Vector3f(3.9f - .8f * press,1,-2.1f)).add(center);
        Vector3f hand = latch.lerp(grip, ease(t, 13, 21)).add(sample(t, REACH));
        arm(event, player, false, hand.x, hand.y, hand.z,
                -12 - 6 * contact, -8 + 4 * contact, 12 - 8 * contact);

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        pose.mulPose(needle);
        draw(event, NEEDLE);
        pose.translate(-1.85 * press, 0, 0);
        draw(event, PISTON);
        pose.popPose();
    }

    private static final Key[] VIAL_DRAW = {
        new Key(0,12,-30,-30), new Key(5,6,-11,-30), new Key(8,6,-12,-30),
        new Key(11,7,-13,-30), new Key(16,10,-11,-30), new Key(20,10,-12,-30)
    };
    private static final Key[] POUR = {
        new Key(0,10,-12,-30), new Key(2,9,-11,-30), new Key(5,3,-8,-30),
        new Key(7,3.5f,-8.6f,-30), new Key(10,11,-10,-31),
        new Key(14,19,-15,-29), new Key(20,22,-31,-28)
    };
    private static final Key[] PALM = {
        new Key(0,-15,-27,-29), new Key(4,-5,-16,-29), new Key(7,-4,-16,-29),
        new Key(10,-6,-15,-28), new Key(12,-5,-14,-26),
        new Key(15,-1,-10,-16), new Key(17,2,-8,-9), new Key(20,1,-17,-8)
    };

    private static void panacea(RenderHandEvent event, LocalPlayer player, float t, boolean use) {
        PoseStack pose = event.getPoseStack();
        Vector3f jar = sample(t, use ? POUR : VIAL_DRAW);
        float tilt = use ? 118 * ease(t,1,5) - 128 * ease(t,6,10) + 10 * ease(t,10,13)
                : 15 * ease(t,2,7) - 20 * ease(t,7,12) + 5 * ease(t,12,17);
        Quaternionf angle = new Quaternionf().rotationZ((tilt - 9) * Mth.DEG_TO_RAD)
                .rotateX((14 + (use ? 29 * (ease(t,7,10) - ease(t,10,14)) : 0)) * Mth.DEG_TO_RAD)
                .rotateY(-.15f);
        Vector3f grip = angle.transform(new Vector3f(3.2f,-1,-1.4f)).add(jar);
        arm(event, player, true, grip.x,grip.y,grip.z,11,-11,13);
        pose.pushPose();
        pose.translate(jar.x,jar.y,jar.z);
        pose.mulPose(angle);
        draw(event, VIAL);
        pose.popPose();

        if (!use) {
            if (t >= 17) return;
            Vector3f lid = angle.transform(new Vector3f(0,4.56f,0)).add(jar);
            float pull = ease(t,8,12);
            float away = ease(t,10,17);
            lid.add(-3 * pull - 17 * away, 3 * pull - 23 * away, 5 * away);
            pose.pushPose();
            pose.translate(lid.x,lid.y,lid.z);
            pose.mulPose(angle);
            pose.mulPose(Axis.YP.rotationDegrees(82 * ease(t,5,9)));
            pose.translate(0,-4.56,0);
            draw(event, VIAL_LID);
            pose.popPose();
            if (player.getOffhandItem().isEmpty()) {
                float reach = 1 - ease(t,0,6);
                arm(event,player,false,lid.x - 1 - 20 * reach,lid.y - 17 * reach,lid.z + 2,-13,-10,12);
            }
            return;
        }

        Vector3f palm = sample(t, PALM);
        arm(event,player,false,palm.x,palm.y,palm.z,-12,-9,12);
        if (t < 4 || t >= 16) return;
        Vector3f pill = angle.transform(new Vector3f(0,4.35f,0)).add(jar);
        float fall = Mth.clamp((t - 4) / 3, 0, 1);
        pill.lerp(palm.add(0,3.35f,0),fall * fall);
        pill.y += .55f * (ease(t,7,7.7f) - ease(t,7.7f,8.6f));
        pose.pushPose();
        pose.translate(pill.x,pill.y,pill.z);
        pose.mulPose(Axis.ZP.rotationDegrees(105 - 121 * fall + 18 * ease(t,7,9)));
        pose.mulPose(Axis.YP.rotationDegrees(25 * fall));
        draw(event, CAPSULE);
        pose.popPose();
    }

    private int equippedAt;
    private boolean pills;
    private boolean treating;

    private void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
        LocalPlayer player = Minecraft.getInstance().player;
        boolean vial = player != null && player.getMainHandItem().is(ModItems.PANACEA.get());
        if (vial) {
            if (!pills || (treating && !player.isUsingItem())) equippedAt = player.tickCount;
            if (!player.isUsingItem() && player.tickCount - equippedAt == 8)
                player.playSound(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_OFF, .32f, 1.4f);
        }
        pills = vial;
        treating = vial && player.isUsingItem();
    }

    private static final Key[] INJECTION = {new Key(0,12,-10,-26), new Key(7,14,-13,-25), new Key(19,9,-3,-23),
         new Key(24,7,-2,-22), new Key(34,-3,-9,-16), new Key(37,-4,-11,-15),
         new Key(43,-3,-10,-16), new Key(68,-3,-10,-16), new Key(75,-2,-11,-16),
         new Key(83,4,-4,-21), new Key(89,9,-6,-22), new Key(100,16,-25,-23)};

    private static void syringe(RenderHandEvent event, LocalPlayer player, float t) {
        Vector3f center = sample(t, INJECTION);
        float roll = -14 + 39 * ease(t,5,21) - 46 * ease(t,24,36)
                + 9 * ease(t,36,43) + 32 * ease(t,74,85);
        float pitch = 8 - 47 * (ease(t,22,36) - ease(t,74,84));
        Quaternionf angle = new Quaternionf().rotationXYZ(pitch * Mth.DEG_TO_RAD, -.22f, roll * Mth.DEG_TO_RAD);
        Vector3f grip = angle.transform(new Vector3f(3,-1,-1)).add(center);
        arm(event, player, true, grip.x, grip.y, grip.z, 14,-10,10);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        pose.mulPose(angle);
        draw(event, PEN);
        pose.translate(0, 6.45 - .85 * ease(t,36,48), 0);
        draw(event, TRIGGER);
        pose.popPose();
    }

    private static final Key[] SIP = {
        new Key(0,12,-11,-27), new Key(3,9,-11,-27), new Key(5,8,-12,-27),
        new Key(6,9,-12.7f,-27), new Key(8,9,-11,-26), new Key(11,5,-10,-20),
        new Key(14,1,-7,-13), new Key(15,1,-6.5f,-12.5f), new Key(18,.9f,-6.3f,-12.4f),
        new Key(26,.7f,-5.9f,-12.2f), new Key(32,.9f,-6.1f,-12.4f),
        new Key(35,1,-6.4f,-12.5f), new Key(36,2,-7,-14),
        new Key(39,8,-13,-22), new Key(42,14,-26,-26)
    };

    private static void cola(RenderHandEvent event, LocalPlayer player, float t, boolean use) {
        Vector3f center = sample(t, SIP);
        float sip = ease(t,8,15) - ease(t,35,40);
        float snap = ease(t,4,6) - ease(t,6,8);
        float roll = -12 + 15 * ease(t,0,4) - 7 * snap - 9 * ease(t,35,41);
        float pitch = 9 + 74 * sip + 5 * snap + 5 * (ease(t,15,27) - ease(t,29,36));
        Quaternionf angle = new Quaternionf().rotationXYZ(pitch * Mth.DEG_TO_RAD,
                -.22f * (1 - sip), roll * Mth.DEG_TO_RAD);
        Vector3f grip = angle.transform(new Vector3f(3,-1,-1)).add(center);
        arm(event, player, true, grip.x,grip.y,grip.z,14,-10,10);
        if (use && t < 11) {
            float reach = ease(t,0,4) - ease(t,6,11);
            Vector3f left = angle.transform(new Vector3f(-2,7 + snap,0)).add(center);
            left.add(-20 * (1 - reach) - 3 * snap,-21 * (1 - reach),2);
            arm(event, player, false, left.x,left.y,left.z,-14,-10,11);
        }
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(center.x,center.y,center.z);
        pose.mulPose(angle);
        draw(event, CAN);
        // Hinge the ring at the rivet, then let it spring back against the lid.
        pose.translate(0,5.7,.3);
        pose.mulPose(Axis.XP.rotationDegrees(78 * ease(t,4,6) - 66 * ease(t,6,8)));
        pose.translate(0,-5.7,-.3);
        draw(event, TAB);
        pose.popPose();
    }

    // In arm space the wrist is at zero and the elbow is along -Y.
    // Follow the four flat faces of the skin instead of passing through its corners.
    private static Vector3f wrapPoint(float side, float halfWidth, float depth) {
        float x = 1 - 2 * easeLinear(side,0,1) + 2 * easeLinear(side,2,3);
        float z = 1 - 2 * easeLinear(side,1,2) + 2 * easeLinear(side,3,4);
        return new Vector3f(x * halfWidth, -depth, z * 3.52f);
    }

    private static float easeLinear(float t, float start, float end) {
        return Mth.clamp((t - start) / (end - start), 0, 1);
    }

    private static void gauze(RenderHandEvent event, Vector3f start, Vector3f end) {
        Vector3f delta = new Vector3f(end).sub(start);
        float length = delta.length();
        if (length < .01f) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(start.x + delta.x * .5f, start.y + delta.y * .5f, start.z + delta.z * .5f);
        pose.mulPose(Axis.YP.rotation((float) Math.atan2(-delta.z, delta.x)));
        pose.mulPose(Axis.ZP.rotation((float) Math.asin(Mth.clamp(delta.y / length, -1, 1))));
        pose.scale(length + .06f, 3.12f, 1);
        draw(event, GAUZE);
        pose.popPose();
    }

    private static void bandage(RenderHandEvent event, LocalPlayer player, float t, boolean use) {
        // The shared renderer uses 24 units per block for arms, 35 for the scene.
        // Restore vanilla skin scale for this action, including the cloth around it.
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(35f / 24, 35f / 24, 35f / 24);
        float reach = ease(t,0,7);
        float release = ease(t,43,50);
        float preload = ease(t,36,40);
        float yank = ease(t,40,43);
        float recoil = ease(t,41,43) - ease(t,43,47);
        float turns = easeLinear(t,7,37) * 2;
        // Accelerate through the underside and slow as the roll comes over the top.
        turns -= .055f * Mth.sin(turns * Mth.TWO_PI);
        float phase = turns * Mth.TWO_PI + Mth.PI / 4;
        Vector3f wrist = new Vector3f(2 + 1.15f * preload - 3.3f * recoil - 9 * release,
                -9 - 22 * (1 - reach + release) + .42f * Mth.sin(phase) + .7f * recoil,
                -25 + .65f * Mth.cos(phase) + 4 * release);
        // Aim the forearm back toward a fixed shoulder outside the camera frustum.
        Vector3f elbow = new Vector3f(-14,-24,-4).sub(wrist).normalize();
        Quaternionf frame = new Quaternionf().rotationTo(new Vector3f(0,1,0), new Vector3f(elbow).negate());
        if (use) arm(event,player,false,wrist.x,wrist.y,wrist.z,elbow.x,elbow.y,elbow.z);

        float depth = 4.4f + 2 * turns;
        Vector3f roll = frame.transform(new Vector3f(7.6f * Mth.cos(phase), -depth, 7.6f * Mth.sin(phase))).add(wrist);
        // Right hand takes up the slack, then snaps away against the resisting left hand.
        roll.add(3 * preload + 13 * yank, -1.2f * preload + 2 * yank - 12 * release, 2 * yank);
        Vector3f ready = new Vector3f(12,-10,-20);
        roll.lerp(ready,1 - reach);
        float halfWidth = player.getSkin().model().id().equals("slim") ? 2.77f : 3.52f;
        if (use && t >= 7) {
            pose.pushPose();
            pose.translate(wrist.x,wrist.y,wrist.z);
            pose.mulPose(frame);
            Vector3f edge = wrapPoint(0,halfWidth,4.4f);
            for (int lap = 0; lap < 2; lap++) {
                float sides = Mth.clamp((turns - lap) * 4,0,4);
                if (lap == 1 && sides == 0) break;
                float width = halfWidth + lap * .14f;
                if (lap == 1) edge = wrapPoint(0,width,6.4f).mul(1,1,1.04f);
                for (int face = 0; face < sides; face++) {
                    float stop = Math.min(face + 1, sides);
                    Vector3f next = wrapPoint(stop,width,4.4f + lap * 2 + stop * .5f);
                    next.z *= 1 + .04f * lap;
                    gauze(event,edge,next);
                    edge = next;
                }
            }
            if (t < 42) {
                Vector3f localRoll = frame.transformInverse(new Vector3f(roll).sub(wrist));
                gauze(event,edge,localRoll);
            }
            pose.popPose();
        }

        Quaternionf orientation = new Quaternionf().rotationXYZ(2.07f,0,-.85f).slerp(frame, reach);
        orientation.rotateY(-turns * Mth.TWO_PI * 2.5f).rotateZ(.45f * yank);
        Vector3f grip = orientation.transform(new Vector3f(0,3.55f,0)).add(roll);
        Vector3f rightShoulder = new Vector3f(14,-31,-3).sub(grip);
        arm(event,player,true,grip.x,grip.y,grip.z,rightShoulder.x,rightShoulder.y,rightShoulder.z);
        pose.pushPose();
        pose.translate(roll.x,roll.y,roll.z);
        pose.mulPose(orientation);
        float radius = 1 - .115f * turns;
        pose.scale(radius,1,radius);
        draw(event, ROLL);
        pose.popPose();
        pose.popPose();
    }

    private static void draw(RenderHandEvent event, ModelResourceLocation id) {
        Minecraft mc = Minecraft.getInstance();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(16, 16, 16);
        pose.translate(-.5, -.5, -.5);
        mc.getBlockRenderer().getModelRenderer().renderModel(pose.last(),
                event.getMultiBufferSource().getBuffer(RenderType.entityCutout(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_BLOCKS)), null,
                mc.getModelManager().getModel(id), 1, 1, 1, event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static void arm(RenderHandEvent event, LocalPlayer player, boolean right,
                            float x, float y, float z, float dx, float dy, float dz) {
        if (player.isInvisible() || !(Minecraft.getInstance().getEntityRenderDispatcher()
                .getRenderer(player) instanceof PlayerRenderer renderer)) return;
        var model = renderer.getModel();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), new Vector3f(-dx, -dy, -dz).normalize()));
        pose.scale(24, 24, 24);
        float offset = player.getSkin().model().id().equals("slim") ? .5f : 1;
        pose.translate((right ? offset : -offset) / 16, -8.5 / 16, 0);
        limb(event, player, right ? model.rightArm : model.leftArm);
        if (player.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE))
            limb(event, player, right ? model.rightSleeve : model.leftSleeve);
        pose.popPose();
    }

    private static void limb(RenderHandEvent event, LocalPlayer player, ModelPart part) {
        PartPose old = part.storePose();
        boolean visible = part.visible;
        try {
            part.visible = true;
            part.loadPose(PartPose.ZERO);
            part.render(event.getPoseStack(), event.getMultiBufferSource().getBuffer(
                    RenderType.entityTranslucent(player.getSkin().texture())), event.getPackedLight(), OverlayTexture.NO_OVERLAY);
        } finally {
            part.loadPose(old);
            part.visible = visible;
        }
    }
}
