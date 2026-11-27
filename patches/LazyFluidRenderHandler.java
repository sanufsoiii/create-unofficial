package com.tterrag.registrate.fabric;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.class_1011;
import net.minecraft.class_1058;
import net.minecraft.class_1059;
import net.minecraft.class_1723;
import net.minecraft.class_1920;
import net.minecraft.class_2338;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3610;
import net.minecraft.class_7368;
import net.minecraft.class_7764;
import net.minecraft.class_7771;

@Environment(EnvType.CLIENT)
public class LazyFluidRenderHandler extends SimpleFluidRenderHandler {
   private static final Map<class_2960, class_1058> PLACEHOLDERS = new ConcurrentHashMap<>();
   private volatile boolean resolved;

   public LazyFluidRenderHandler(class_2960 stillTexture, class_2960 flowingTexture) {
      super(stillTexture, flowingTexture);
   }

   public LazyFluidRenderHandler(class_2960 stillTexture, class_2960 flowingTexture, @Nullable class_2960 overlayTexture, int tint) {
      super(stillTexture, flowingTexture, overlayTexture, tint);
   }

   public class_1058[] getFluidSprites(@Nullable class_1920 view, @Nullable class_2338 pos, class_3610 state) {
      if (!this.resolved) {
         this.tryResolveSprites();
      }

      if (!this.resolved) {
         this.sprites[0] = placeholder(this.stillTexture);
         this.sprites[1] = placeholder(this.flowingTexture);
         if (this.sprites.length > 2 && this.overlayTexture != null) {
            this.sprites[2] = placeholder(this.overlayTexture);
         }
      }

      return this.sprites;
   }

   public void reloadTextures(class_1059 atlas) {
      super.reloadTextures(atlas);
      if (this.sprites[0] != null
         && this.sprites[1] != null
         && this.stillTexture.equals(this.sprites[0].method_45851().method_45816())
         && this.flowingTexture.equals(this.sprites[1].method_45851().method_45816())) {
         this.resolved = true;
      }
   }

   private void tryResolveSprites() {
      try {
         class_310 minecraft = class_310.method_1551();
         if (minecraft == null) {
            return;
         }

         class_1059 atlas = (class_1059)minecraft.method_1531().method_4619(class_1723.field_21668);
         if (atlas != null) {
            this.reloadTextures(atlas);
         }
      } catch (Throwable var3) {
      }
   }

   private static class_1058 placeholder(class_2960 texture) {
      return PLACEHOLDERS.computeIfAbsent(texture, LazyFluidRenderHandler::createPlaceholder);
   }

   private static class_1058 createPlaceholder(class_2960 texture) {
      class_1011 image = new class_1011(16, 16, false);
      class_7764 contents = new class_7764(texture, new class_7771(16, 16), image, class_7368.field_38688);
      return new LazyFluidRenderHandler.PlaceholderSprite(contents);
   }

   private static final class PlaceholderSprite extends class_1058 {
      private PlaceholderSprite(class_7764 contents) {
         super(class_1723.field_21668, contents, 16, 16, 0, 0);
      }
   }
}
