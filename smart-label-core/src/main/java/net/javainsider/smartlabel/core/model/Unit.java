// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.Locale;

/** Measurement units supported in templates. */
public enum Unit {
    MM(1.0 / 25.4),
    IN(1.0),
    PT(1.0 / 72.0);

    private final double inchesPerUnit;

    Unit(double inchesPerUnit) {
        this.inchesPerUnit = inchesPerUnit;
    }

    public double toInches(double value) {
        return value * inchesPerUnit;
    }

    /** Parses the JSON form ({@code "mm"}, {@code "in"}, {@code "pt"}). */
    public static Unit fromJson(String value) {
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
