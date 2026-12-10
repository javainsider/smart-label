// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.preview;

import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.io.LabelTemplates;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.render.Renderers;
import net.javainsider.smartlabel.core.validation.DataValidator;
import net.javainsider.smartlabel.core.validation.ValidationMode;
import net.javainsider.smartlabel.templates.StarterTemplates;

/**
 * HTTP API used by the Studio.
 *
 * <ul>
 *   <li>{@code GET  /api/templates} lists starter templates</li>
 *   <li>{@code GET  /api/templates/{id}} returns one starter template's JSON</li>
 *   <li>{@code POST /api/preview/{format}} with {@code {"template": {...}, "data": {...}}} returns the rendered label</li>
 * </ul>
 */
@RestController
@RequestMapping("/api")
public class PreviewController {

    @GetMapping("/templates")
    public List<Map<String, String>> templates() {
        return StarterTemplates.loadAll().stream()
                .map(t -> Map.of("id", t.id(), "name", t.name()))
                .toList();
    }

    @GetMapping(value = "/templates/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> template(@PathVariable("id") String id) throws Exception {
        for (StarterTemplates s : StarterTemplates.values()) {
            if (s.id().equals(id)) {
                try (var in = getClass().getClassLoader().getResourceAsStream(s.resource())) {
                    return ResponseEntity.ok(in.readAllBytes());
                }
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/preview/{format}")
    public ResponseEntity<byte[]> preview(@PathVariable("format") String format, @RequestBody PreviewRequest request) {
        LabelTemplate template = LabelTemplates.fromJson(request.template().toString());
        LabelData data = LabelData.of(request.data() == null ? Map.of() : request.data());

        // Previews are lenient: show what can be drawn rather than failing on incomplete sample data.
        DataValidator.validate(template, data, ValidationMode.LENIENT);

        byte[] output = Renderers.get(format).render(template, data);
        return ResponseEntity.ok().contentType(mediaTypeFor(format)).body(output);
    }

    private static MediaType mediaTypeFor(String format) {
        return switch (format.toLowerCase()) {
            case "png" -> MediaType.IMAGE_PNG;
            case "pdf" -> MediaType.APPLICATION_PDF;
            default -> MediaType.TEXT_PLAIN;
        };
    }

    /** Request body: the template JSON as written by the Studio, plus sample data. */
    public record PreviewRequest(JsonNode template, Map<String, Object> data) {
    }
}
