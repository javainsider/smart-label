// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.render.image;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.render.LabelRenderer;

/**
 * Renders a label to PNG at the template's DPI.
 *
 * <p>Plan: a {@code BufferedImage} of {@code page.toDots(width) x page.toDots(height)}, drawn
 * with Graphics2D (antialiasing off for thermal-printer fidelity, on for previews). This is
 * the renderer the preview server uses, so the Studio shows exactly what Java produces.
 */
public final class PngLabelRenderer implements LabelRenderer {

    @Override
    public String format() {
        return "png";
    }

    @Override
    public byte[] render(LabelTemplate template, LabelData data) {
        throw new UnsupportedOperationException("PNG rendering is not implemented yet");
    }
}
