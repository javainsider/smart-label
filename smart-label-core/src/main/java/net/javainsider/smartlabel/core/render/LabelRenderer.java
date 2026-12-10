// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.render;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.LabelTemplate;

/**
 * Service provider interface for output formats (PDF, PNG, ZPL...).
 *
 * <p>Implementations live in separate modules and register themselves in
 * {@code META-INF/services/net.javainsider.smartlabel.core.render.LabelRenderer},
 * so users only pay for the formats they add as dependencies.
 * Implementations must be thread-safe.
 */
public interface LabelRenderer {

    /** Short format name used for lookup, e.g. {@code "pdf"}, {@code "png"}, {@code "zpl"}. */
    String format();

    /** Renders one label. Data is assumed to be validated already. */
    byte[] render(LabelTemplate template, LabelData data);
}
