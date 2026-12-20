package com.melsh.mod.client;

import com.melsh.mod.MelshMod;
import com.melsh.mod.entity.MelshEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MelshMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientSetup {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(MelshModel.LAYER_LOCATION, MelshModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(MelshMod.MELSH.get(), context ->
                new MobRenderer<MelshEntity, MelshModel<MelshEntity>>(
                        context, new MelshModel<>(context.bakeLayer(MelshModel.LAYER_LOCATION)), 0.7F) {
                    @Override
                    public ResourceLocation getTextureLocation(MelshEntity entity) {
                        return new ResourceLocation(MelshMod.MODID, "textures/entity/11720.png");
                    }
                });
    }
}
