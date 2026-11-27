package com.tterrag.registrate.fabric;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;

/**
 * A fluid render handler that can answer sprite queries before Fabric's fluid renderer reload has run.
 * <p>
 * {@link SimpleFluidRenderHandler} keeps its sprites in a null-filled array until
 * {@link #reloadTextures(TextureAtlas)} is called. Mods such as Moonlight read the handler while registries are
 * loaded, which can happen before the block atlas is stitched. Returning nulls there breaks their registry loading.
 * <p>
 * This handler tries to resolve the real atlas sprites on demand and otherwise returns small placeholder sprites
 * carrying the correct texture ids. The placeholders are replaced by the real sprites as soon as the atlas is ready.
 */
@Environment(EnvType.CLIENT)
public class LazyFluidRenderHandler extends SimpleFluidRenderHandler {
	private static final Map<ResourceLocation, TextureAtlasSprite> PLACEHOLDERS = new ConcurrentHashMap<>();

	private volatile boolean resolved;

	public LazyFluidRenderHandler(ResourceLocation stillTexture, ResourceLocation flowingTexture) {
		super(stillTexture, flowingTexture);
	}

	public LazyFluidRenderHandler(ResourceLocation stillTexture, ResourceLocation flowingTexture,
			@Nullable ResourceLocation overlayTexture, int tint) {
		super(stillTexture, flowingTexture, overlayTexture, tint);
	}

	@Override
	public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter view, @Nullable BlockPos pos,
			FluidState state) {
		if (!resolved) {
			tryResolveSprites();
		}
		if (!resolved) {
			sprites[0] = placeholder(stillTexture);
			sprites[1] = placeholder(flowingTexture);
			if (sprites.length > 2 && overlayTexture != null) {
				sprites[2] = placeholder(overlayTexture);
			}
		}
		return sprites;
	}

	@Override
	public void reloadTextures(TextureAtlas atlas) {
		super.reloadTextures(atlas);
		if (sprites[0] != null && sprites[1] != null && stillTexture.equals(sprites[0].contents().name())
				&& flowingTexture.equals(sprites[1].contents().name())) {
			resolved = true;
		}
	}

	private void tryResolveSprites() {
		try {
			Minecraft minecraft = Minecraft.getInstance();
			if (minecraft == null) {
				return;
			}
			TextureAtlas atlas = (TextureAtlas) minecraft.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS);
			if (atlas != null) {
				reloadTextures(atlas);
			}
		} catch (Throwable ignored) {
			// The atlas has not been uploaded yet. The placeholder sprites below keep callers working.
		}
	}

	private static TextureAtlasSprite placeholder(ResourceLocation texture) {
		return PLACEHOLDERS.computeIfAbsent(texture, LazyFluidRenderHandler::createPlaceholder);
	}

	private static TextureAtlasSprite createPlaceholder(ResourceLocation texture) {
		// These are only handed out until the real atlas is available. They carry the real texture id, which is
		// what mods such as Moonlight use to build their own fluid models.
		NativeImage image = new NativeImage(16, 16, false);
		SpriteContents contents = new SpriteContents(texture, new FrameSize(16, 16), image, ResourceMetadata.EMPTY);
		return new PlaceholderSprite(contents);
	}

	private static final class PlaceholderSprite extends TextureAtlasSprite {
		private PlaceholderSprite(SpriteContents contents) {
			super(InventoryMenu.BLOCK_ATLAS, contents, 16, 16, 0, 0);
		}
	}
}
