package com.tterrag.registrate.fabric;

import com.tterrag.registrate.fabric.FluidData.RenderHandlerFactory;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.class_2960;

public record FluidData(String translationKey, int light) {
   public static RenderHandlerFactory createDefaultHandler() {
      return (stillTexture, flowingTexture) -> new LazyFluidRenderHandler(stillTexture, flowingTexture, flowingTexture, -1);
   }

   public static <T extends SimpleFlowableFluid> void registerRenderHandler(
      NonNullSupplier<RenderHandlerFactory> renderHandler, T entry, class_2960 stillTexture, class_2960 flowingTexture
   ) {
      EnvExecutor.runWhenOn(EnvType.CLIENT, () -> () -> {
         FluidRenderHandler handler = (FluidRenderHandler)((RenderHandlerFactory)renderHandler.get()).create(stillTexture, flowingTexture);
         FluidRenderHandlerRegistry.INSTANCE.register(entry, handler);
         FluidRenderHandlerRegistry.INSTANCE.register(entry.method_15751(), handler);
      });
   }
}
