// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.Objects;

/**
 * Physical label size. All element coordinates in a template use the same {@link Unit}.
 *
 * @param width  label width in {@code unit}
 * @param height label height in {@code unit}
 * @param unit   measurement unit for the whole template
 * @param dpi    target printer resolution in dots per inch (e.g. 203, 300, 600)
 */
public record Page(double width, double height, Unit unit, int dpi) {

    public Page {
        Objects.requireNonNull(unit, "unit");
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Page width and height must be positive");
        }
        if (dpi <= 0) {
            throw new IllegalArgumentException("dpi must be positive");
        }
    }

    /** Converts a length in this page's unit to printer dots. */
    public int toDots(double value) {
        return (int) Math.round(unit.toInches(value) * dpi);
    }

    /** Converts a length in this page's unit to PDF points (1/72 inch). */
    public double toPoints(double value) {
        return unit.toInches(value) * 72.0;
    }
}
