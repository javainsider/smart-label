// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.Locale;

/** Types a template field can declare. */
public enum FieldType {
    STRING,
    INTEGER,
    DECIMAL,
    BOOLEAN,
    DATE,
    /** A list of objects, used by repeating elements such as tables. */
    LIST;

    public static FieldType fromJson(String value) {
        return valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}
