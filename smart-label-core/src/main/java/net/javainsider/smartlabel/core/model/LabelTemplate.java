// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * An immutable, parsed label template.
 *
 * <p>A template describes the layout of a label (page size, sections, elements) and the
 * data fields it expects. It contains no data itself: values are supplied at render time.
 * Instances are thread-safe and can be reused to render any number of labels.
 *
 * @param schemaVersion version of the template JSON Schema this template was written for
 * @param id            stable identifier, e.g. {@code retail-shelf-50x30}
 * @param name          human-readable name
 * @param version       the template's own revision number, incremented when the design changes
 * @param page          physical page size and printer resolution
 * @param fields        declared input fields, keyed by field name
 * @param sections      named groups of elements, drawn in order
 */
public record LabelTemplate(
        String schemaVersion,
        String id,
        String name,
        int version,
        Page page,
        Map<String, FieldDefinition> fields,
        List<Section> sections) {

    public LabelTemplate {
        Objects.requireNonNull(schemaVersion, "schemaVersion");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(page, "page");
        name = name == null ? id : name;
        fields = fields == null ? Map.of() : Map.copyOf(fields);
        sections = sections == null ? List.of() : List.copyOf(sections);
    }

    /** All elements across every section, in drawing order. */
    public List<Element> elements() {
        return sections.stream().flatMap(s -> s.elements().stream()).toList();
    }
}
