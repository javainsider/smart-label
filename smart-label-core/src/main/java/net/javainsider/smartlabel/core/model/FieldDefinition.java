// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.Objects;

/**
 * A data field that a template expects at render time, e.g. {@code sku} or {@code price}.
 *
 * @param name         field name used in placeholders: {@code {{name}}}
 * @param type         value type
 * @param required     whether rendering must fail when the value is missing (in strict mode)
 * @param defaultValue value used when none is supplied; may be {@code null}
 * @param format       optional display format, e.g. {@code currency:USD} or {@code date:dd-MMM-yyyy}
 * @param maxLength    optional maximum length for string values; {@code null} means unlimited
 */
public record FieldDefinition(
        String name,
        FieldType type,
        boolean required,
        Object defaultValue,
        String format,
        Integer maxLength) {

    public FieldDefinition {
        Objects.requireNonNull(name, "name");
        type = type == null ? FieldType.STRING : type;
    }
}
