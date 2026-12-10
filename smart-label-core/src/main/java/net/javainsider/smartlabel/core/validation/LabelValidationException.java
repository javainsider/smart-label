// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.validation;

import java.util.List;

/** Thrown when a template is invalid, or when data does not satisfy a template's fields. */
public class LabelValidationException extends RuntimeException {

    private final List<String> problems;

    public LabelValidationException(List<String> problems) {
        super(String.join("; ", problems));
        this.problems = List.copyOf(problems);
    }

    public LabelValidationException(String message, Throwable cause) {
        super(message, cause);
        this.problems = List.of(message);
    }

    public List<String> problems() {
        return problems;
    }
}
