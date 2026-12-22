package com.minecraft.fieldmed;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

public class FabricClient implements ClientModInitializer {
    public void onInitializeClient() {
        ModelLoadingPlugin.register(ctx -> ctx.addModels(FieldMedClient.MODELS));
        FieldMedClient.lookup = id -> Minecraft.getInstance().getModelManager().getModel(id);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> FieldMedClient.INSTANCE.tick());
    }
}