/*
 * This file is part of ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023-2025 RK_01/RaphiMC and contributors
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.raphimc.immediatelyfast.injection.mixins.core.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.Font;
import net.minecraft.client.font.FontStorage;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Shader;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;
import net.raphimc.immediatelyfast.ImmediatelyFast;
import net.raphimc.immediatelyfast.compat.CoreShaderBlacklist;
import net.raphimc.immediatelyfast.feature.core.ImmediatelyFastResourcePackMetadata;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.util.*;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {

    @Shadow
    @Final
    MinecraftClient client;

    @Shadow
    @Final
    private Map<String, Shader> shaders;

    @Inject(method = "loadShaders", at = @At("RETURN"))
    private void checkForCoreShaderModifications(ResourceManager manager, CallbackInfo ci) {
        if (ImmediatelyFast.config.experimental_disable_resource_pack_conflict_handling) {
            return;
        }

        String resourcePackWhichBreaksFontAtlasResizing = null;
        String resourcePackWhichBreaksHudBatching = null;
        try {
            final String defaultResourcePackName = this.client.getResourcePackProvider().getPack().getName();
            final Set<String> breakingResourcePackNames = new HashSet<>();
            for (Map.Entry<String, Shader> shaderProgramEntry : this.shaders.entrySet()) {
                if (!CoreShaderBlacklist.isBlacklisted(shaderProgramEntry.getKey())) continue;

                final Identifier vertexShaderIdentifier = new Identifier("shaders/core/" + shaderProgramEntry.getValue().getVertexShader().getName() + ".vsh");
                final String vertexShaderResourcePackName = manager.getResource(vertexShaderIdentifier).map(Resource::getResourcePackName).orElse(null);
                if (vertexShaderResourcePackName != null && !vertexShaderResourcePackName.equals(defaultResourcePackName)) {
                    breakingResourcePackNames.add(vertexShaderResourcePackName);
                }
                final Identifier fragmentShaderIdentifier = new Identifier("shaders/core/" + shaderProgramEntry.getValue().getFragmentShader().getName() + ".fsh");
                final String fragmentShaderResourcePackName = manager.getResource(fragmentShaderIdentifier).map(Resource::getResourcePackName).orElse(null);
                if (fragmentShaderResourcePackName != null && !fragmentShaderResourcePackName.equals(defaultResourcePackName)) {
                    breakingResourcePackNames.add(fragmentShaderResourcePackName);
                }
            }
            final List<ResourcePack> resourcePacks = manager.streamResourcePacks().toList();
            for (String resourcePackName : breakingResourcePackNames) {
                final ResourcePack resourcePack = resourcePacks.stream().filter(pack -> pack.getName().equals(resourcePackName)).findFirst().orElse(null);
                ImmediatelyFastResourcePackMetadata metadata = resourcePack != null ? resourcePack.parseMetadata(ImmediatelyFastResourcePackMetadata.SERIALIZER) : null;
                if (metadata == null) {
                    metadata = ImmediatelyFastResourcePackMetadata.DEFAULT;
                }
                if (!metadata.compatibleFeatures().contains("font_atlas_resizing")) {
                    resourcePackWhichBreaksFontAtlasResizing = resourcePackName;
                }
                if (!metadata.compatibleFeatures().contains("hud_batching")) {
                    resourcePackWhichBreaksHudBatching = resourcePackName;
                }
            }
        } catch (IOException e) {
            ImmediatelyFast.LOGGER.error("Failed to check for core shader modifications", e);
        }

        if (ImmediatelyFast.config.font_atlas_resizing) {
            if (resourcePackWhichBreaksFontAtlasResizing != null) {
                ImmediatelyFast.LOGGER.warn("Resource pack " + resourcePackWhichBreaksFontAtlasResizing + " is not compatible with font atlas resizing. Temporarily disabling font atlas resizing.");
                if (ImmediatelyFast.runtimeConfig.font_atlas_resizing) {
                    ImmediatelyFast.runtimeConfig.font_atlas_resizing = false;
                    this.immediatelyFast$reloadFontStorages();
                }
            } else if (!ImmediatelyFast.runtimeConfig.font_atlas_resizing) {
                ImmediatelyFast.LOGGER.info("Re-enabling font atlas resizing because no incompatible resource packs are loaded.");
                ImmediatelyFast.runtimeConfig.font_atlas_resizing = true;
                this.immediatelyFast$reloadFontStorages();
            }
        }
        if (ImmediatelyFast.config.hud_batching) {
            if (resourcePackWhichBreaksHudBatching != null) {
                ImmediatelyFast.LOGGER.warn("Resource pack " + resourcePackWhichBreaksHudBatching + " is not compatible with HUD batching. Temporarily disabling HUD batching.");
                ImmediatelyFast.runtimeConfig.hud_batching = false;
            } else if (!ImmediatelyFast.runtimeConfig.hud_batching) {
                ImmediatelyFast.LOGGER.info("Re-enabling HUD batching because no incompatible resource packs are loaded.");
                ImmediatelyFast.runtimeConfig.hud_batching = true;
            }
        }
        ImmediatelyFast.runtimeConfig.universal_batching_text = resourcePackWhichBreaksHudBatching == null;
    }

    @Unique
    private void immediatelyFast$reloadFontStorages() {
        // Force reload the font storages to rebuild the font atlas textures
        for (FontStorage storage : MinecraftClient.getInstance().fontManager.fontStorages.values()) {
            final List<Font> fonts = new ArrayList<>(storage.fonts);
            storage.fonts.clear();
            storage.setFonts(fonts);
        }
    }

}
