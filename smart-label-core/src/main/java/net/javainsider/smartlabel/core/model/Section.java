// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.List;
import java.util.Objects;

/**
 * A named group of elements, such as {@code header}, {@code body} or {@code footer}.
 * Sections have no fixed meaning: template authors can create any sections they need.
 */
public record Section(String id, List<Element> elements) {

    public Section {
        Objects.requireNonNull(id, "id");
        elements = elements == null ? List.of() : List.copyOf(elements);
    }
}
