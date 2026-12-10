// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.validation;

/** How strictly data is checked against a template's declared fields. */
public enum ValidationMode {
    /** Any missing required field or invalid value throws {@link LabelValidationException}. Use in production. */
    STRICT,
    /** Problems are reported but rendering continues with defaults or blanks. Use for previews. */
    LENIENT
}
