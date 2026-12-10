// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.render.zpl;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.render.LabelRenderer;

/**
 * Renders a label to ZPL II commands (UTF-8 bytes), ready to send to a Zebra printer,
 * typically over TCP port 9100.
 *
 * <p>Plan: positions converted with {@code page.toDots(..)}; text with ^A0 scalable font and
 * ^FB field blocks for wrapping; barcodes and QR codes with the printer's native commands
 * (^BC Code 128, ^BE EAN-13, ^BU UPC-A, ^BQ QR) so they print at full resolution;
 * images converted to ^GF graphic fields; lines and boxes with ^GB.
 */
public final class ZplLabelRenderer implements LabelRenderer {

    @Override
    public String format() {
        return "zpl";
    }

    @Override
    public byte[] render(LabelTemplate template, LabelData data) {
        throw new UnsupportedOperationException("ZPL rendering is not implemented yet");
    }
}
