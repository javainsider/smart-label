// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.io;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.javainsider.smartlabel.core.model.Element;
import net.javainsider.smartlabel.core.model.FieldDefinition;
import net.javainsider.smartlabel.core.model.FieldType;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.model.Page;
import net.javainsider.smartlabel.core.model.Section;
import net.javainsider.smartlabel.core.model.Unit;
import net.javainsider.smartlabel.core.validation.LabelValidationException;

/**
 * Converts template JSON into the immutable model.
 *
 * <p>Parsing is done by hand from a {@link JsonNode} tree rather than by data binding, so the
 * model classes stay free of Jackson annotations and error messages can name the exact element.
 * Structural validation against the JSON Schema in {@code /schema} is a separate step (TODO).
 */
final class TemplateParser {

    /** Schema versions this library can read. */
    static final Set<String> SUPPORTED_SCHEMA_VERSIONS = Set.of("1.0");

    /** Keys handled as typed Element fields; everything else goes into Element.properties(). */
    private static final Set<String> ELEMENT_CORE_KEYS =
            Set.of("id", "type", "x", "y", "w", "h", "rotation", "visibleIf");

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<>() { };

    private TemplateParser() {
    }

    static LabelTemplate parse(InputStream in) {
        try {
            return parse(MAPPER.readTree(in));
        } catch (IOException e) {
            throw new LabelValidationException("Template is not valid JSON: " + e.getMessage(), e);
        }
    }

    static LabelTemplate parse(String json) {
        try {
            return parse(MAPPER.readTree(json));
        } catch (IOException e) {
            throw new LabelValidationException("Template is not valid JSON: " + e.getMessage(), e);
        }
    }

    private static LabelTemplate parse(JsonNode root) {
        String schemaVersion = text(root, "schemaVersion", "template");
        if (!SUPPORTED_SCHEMA_VERSIONS.contains(schemaVersion)) {
            throw new LabelValidationException(List.of("Unsupported schemaVersion '" + schemaVersion
                    + "'. Supported: " + SUPPORTED_SCHEMA_VERSIONS));
        }
        String id = text(root, "id", "template");

        JsonNode p = required(root, "page", "template");
        Page page = new Page(
                p.path("width").asDouble(),
                p.path("height").asDouble(),
                Unit.fromJson(p.path("unit").asText("mm")),
                p.path("dpi").asInt(203));

        Map<String, FieldDefinition> fields = new LinkedHashMap<>();
        root.path("fields").fields().forEachRemaining(e -> {
            JsonNode f = e.getValue();
            fields.put(e.getKey(), new FieldDefinition(
                    e.getKey(),
                    FieldType.fromJson(f.path("type").asText("string")),
                    f.path("required").asBoolean(false),
                    f.has("default") ? MAPPER.convertValue(f.get("default"), Object.class) : null,
                    f.hasNonNull("format") ? f.get("format").asText() : null,
                    f.hasNonNull("maxLength") ? f.get("maxLength").asInt() : null));
        });

        List<Section> sections = new ArrayList<>();
        for (JsonNode s : root.path("sections")) {
            String sectionId = text(s, "id", "section");
            List<Element> elements = new ArrayList<>();
            for (JsonNode e : s.path("elements")) {
                elements.add(parseElement(e, sectionId));
            }
            sections.add(new Section(sectionId, elements));
        }

        return new LabelTemplate(schemaVersion, id, root.path("name").asText(null),
                root.path("version").asInt(1), page, fields, sections);
    }

    private static Element parseElement(JsonNode e, String sectionId) {
        String where = "element in section '" + sectionId + "'";
        String id = text(e, "id", where);
        String type = text(e, "type", "element '" + id + "'");

        Map<String, Object> props = new LinkedHashMap<>(MAPPER.convertValue(e, MAP_TYPE));
        props.keySet().removeAll(ELEMENT_CORE_KEYS);

        // QR codes and other square elements may use "size" instead of w/h.
        double size = e.path("size").asDouble(0);
        double w = e.has("w") ? e.get("w").asDouble() : size;
        double h = e.has("h") ? e.get("h").asDouble() : size;

        return new Element(id, type,
                e.path("x").asDouble(0), e.path("y").asDouble(0), w, h,
                e.path("rotation").asInt(0),
                e.hasNonNull("visibleIf") ? e.get("visibleIf").asText() : null,
                props);
    }

    private static JsonNode required(JsonNode node, String key, String where) {
        JsonNode v = node.get(key);
        if (v == null || v.isNull()) {
            throw new LabelValidationException(List.of("Missing '" + key + "' in " + where));
        }
        return v;
    }

    private static String text(JsonNode node, String key, String where) {
        return required(node, key, where).asText();
    }
}
