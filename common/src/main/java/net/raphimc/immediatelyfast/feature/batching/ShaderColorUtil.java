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
package net.raphimc.immediatelyfast.feature.batching;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;

public class ShaderColorUtil {

    public static int mixWithShaderColor(final int color) {
        final float[] shaderColor = RenderSystem.getShaderColor();
        final int argb = MathHelper.clamp((int) (shaderColor[3] * 255), 0, 255) << 24
                | MathHelper.clamp((int) (shaderColor[0] * 255), 0, 255) << 16
                | MathHelper.clamp((int) (shaderColor[1] * 255), 0, 255) << 8
                | MathHelper.clamp((int) (shaderColor[2] * 255), 0, 255);
        return ColorHelper.Argb.mixColor(color, argb);
    }

}
