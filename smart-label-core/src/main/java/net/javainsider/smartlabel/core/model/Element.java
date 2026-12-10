// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * One drawable item on a label: text, barcode, QR code, image, line, box and so on.
 *
 * <p>Elements are deliberately generic: common geometry is typed, and everything
 * type-specific (font, symbology, value, alignment...) lives in {@link #properties()}.
 * This keeps the library open to new element types without changing the model; a
 * renderer looks up the properties it understands for a given {@link #type()}.
 *
 * @param id         unique id within the template
 * @param type       element type, e.g. {@code text}, {@code barcode}, {@code qrcode}
 * @param x          left edge, in the page unit
 * @param y          top edge, in the page unit
 * @param width      width, in the page unit
 * @param height     height, in the page unit
 * @param rotation   clockwise rotation in degrees: 0, 90, 180 or 270
 * @param visibleIf  optional placeholder expression; the element is skipped when it resolves to false/empty
 * @param properties type-specific settings, as parsed from JSON
 */
public record Element(
        String id,
        String type,
        double x,
        double y,
        double width,
        double height,
        int rotation,
        String visibleIf,
        Map<String, Object> properties) {

    public Element {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(type, "type");
        properties = properties == null ? Map.of() : Map.copyOf(properties);
    }

    /** Returns a string property, if present. */
    public Optional<String> string(String key) {
        Object v = properties.get(key);
        return v == null ? Optional.empty() : Optional.of(v.toString());
    }

    /** Returns a numeric property, or {@code fallback} if absent. */
    public double number(String key, double fallback) {
        Object v = properties.get(key);
        return v instanceof Number n ? n.doubleValue() : fallback;
    }

    /** Returns a nested object property (e.g. {@code font}), or an empty map. */
    @SuppressWarnings("unchecked")
    public Map<String, Object> object(String key) {
        Object v = properties.get(key);
        return v instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }
}
