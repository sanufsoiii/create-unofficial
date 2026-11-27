package com.simibubi.create.foundation.fluid;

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
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;

/**
 * Create's own fluid render handler. It is deliberately independent of Registrate's implementation so that a
 * separately installed registrate-fabric jar cannot replace the handler with one that returns uninitialized sprites.
 * <p>
 * Moonlight/Supplementaries query fluid sprites while registries are still loading, before Fabric's fluid renderer
 * reload has populated {@link SimpleFluidRenderHandler}'s sprite array. Returning nulls then aborts registry loading
 * with "FluidRenderHandler MUST have at least 2 textures". We resolve the real atlas sprites when possible and fall
 * back to placeholders carrying the correct texture ids until the atlas is ready.
 */
@Environment(EnvType.CLIENT)
public class CreateFluidRenderHandler extends SimpleFluidRenderHandler {
	private static final Map<ResourceLocation, TextureAtlasSprite> PLACEHOLDERS = new ConcurrentHashMap<>();

	private volatile boolean resolved;

	public CreateFluidRenderHandler(ResourceLocation stillTexture, ResourceLocation flowingTexture) {
		super(stillTexture, flowingTexture);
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
		return PLACEHOLDERS.computeIfAbsent(texture, CreateFluidRenderHandler::createPlaceholder);
	}

	private static TextureAtlasSprite createPlaceholder(ResourceLocation texture) {
		// Only used until the real atlas is available. The contents name is the real texture id, which is what
		// Moonlight uses to build its soft-fluid models.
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
