// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.render.pdf;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.render.LabelRenderer;

/**
 * Renders a label to a single-page PDF sized exactly to the template's page.
 *
 * <p>Plan: one PDPage of {@code page.toPoints(width) x page.toPoints(height)}; text via
 * embedded TrueType fonts (PDType0Font) so output matches the Studio preview; barcodes and
 * QR codes drawn as vector rectangles from ZXing's BitMatrix for sharp printing.
 */
public final class PdfLabelRenderer implements LabelRenderer {

    @Override
    public String format() {
        return "pdf";
    }

    @Override
    public byte[] render(LabelTemplate template, LabelData data) {
        throw new UnsupportedOperationException("PDF rendering is not implemented yet");
    }
}
