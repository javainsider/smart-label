// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.validation;

import java.util.ArrayList;
import java.util.List;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.FieldDefinition;
import net.javainsider.smartlabel.core.model.FieldType;
import net.javainsider.smartlabel.core.model.LabelTemplate;

/** Checks label data against the fields a template declares. */
public final class DataValidator {

    private DataValidator() {
    }

    /**
     * Returns a list of problems (empty when the data is valid). In {@link ValidationMode#STRICT}
     * mode a non-empty list is thrown as a {@link LabelValidationException} instead.
     */
    public static List<String> validate(LabelTemplate template, LabelData data, ValidationMode mode) {
        List<String> problems = new ArrayList<>();
        for (FieldDefinition field : template.fields().values()) {
            Object value = data.get(field.name()).orElse(null);
            if (value == null) {
                if (field.required() && field.defaultValue() == null) {
                    problems.add("Missing required field '" + field.name() + "'");
                }
                continue;
            }
            if (!matchesType(field.type(), value)) {
                problems.add("Field '" + field.name() + "' should be " + field.type()
                        + " but was " + value.getClass().getSimpleName());
            }
            if (field.maxLength() != null && value.toString().length() > field.maxLength()) {
                problems.add("Field '" + field.name() + "' is longer than " + field.maxLength() + " characters");
            }
        }
        if (mode == ValidationMode.STRICT && !problems.isEmpty()) {
            throw new LabelValidationException(problems);
        }
        return problems;
    }

    private static boolean matchesType(FieldType type, Object value) {
        return switch (type) {
            case STRING, DATE -> true; // anything can be printed as text; date parsing comes with formatters
            case INTEGER -> value instanceof Integer || value instanceof Long
                    || value.toString().matches("-?\\d+");
            case DECIMAL -> value instanceof Number || value.toString().matches("-?\\d+(\\.\\d+)?");
            case BOOLEAN -> value instanceof Boolean
                    || value.toString().equalsIgnoreCase("true") || value.toString().equalsIgnoreCase("false");
            case LIST -> value instanceof List<?>;
        };
    }
}
