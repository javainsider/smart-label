// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

import net.javainsider.smartlabel.core.binding.PlaceholderResolver;
import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.io.LabelTemplates;
import net.javainsider.smartlabel.core.model.Element;
import net.javainsider.smartlabel.core.model.LabelTemplate;
import net.javainsider.smartlabel.core.model.Unit;
import net.javainsider.smartlabel.core.validation.DataValidator;
import net.javainsider.smartlabel.core.validation.LabelValidationException;
import net.javainsider.smartlabel.core.validation.ValidationMode;

class CoreTest {

    private static final String JSON = """
            {
              "schemaVersion": "1.0",
              "id": "test-label",
              "page": { "width": 50, "height": 30, "unit": "mm", "dpi": 203 },
              "fields": {
                "sku":     { "type": "string", "required": true },
                "price":   { "type": "decimal", "required": true },
                "company": { "type": "string", "default": "Acme" }
              },
              "sections": [
                { "id": "body", "elements": [
                  { "id": "title", "type": "text", "x": 2, "y": 2, "w": 46, "h": 5,
                    "value": "{{company}} - {{sku}}", "font": { "size": 8 } },
                  { "id": "qr", "type": "qrcode", "x": 38, "y": 18, "size": 10, "value": "{{sku}}" }
                ]}
              ]
            }
            """;

    @Test
    void parsesTemplate() {
        LabelTemplate t = LabelTemplates.fromJson(JSON);

        assertThat(t.id()).isEqualTo("test-label");
        assertThat(t.page().unit()).isEqualTo(Unit.MM);
        assertThat(t.fields()).containsKeys("sku", "price", "company");
        assertThat(t.elements()).hasSize(2);

        Element title = t.elements().get(0);
        assertThat(title.type()).isEqualTo("text");
        assertThat(title.string("value")).contains("{{company}} - {{sku}}");
        assertThat(title.object("font")).containsEntry("size", 8);

        Element qr = t.elements().get(1);
        assertThat(qr.width()).isEqualTo(10).isEqualTo(qr.height());
    }

    @Test
    void resolvesPlaceholdersWithDefaults() {
        LabelTemplate t = LabelTemplates.fromJson(JSON);
        var resolver = new PlaceholderResolver(t);

        String text = resolver.resolve("{{company}} - {{sku}}", LabelData.of(Map.of("sku", "000123")));

        assertThat(text).isEqualTo("Acme - 000123");
    }

    @Test
    void strictValidationRejectsMissingRequiredField() {
        LabelTemplate t = LabelTemplates.fromJson(JSON);

        assertThatThrownBy(() -> DataValidator.validate(t, LabelData.of(Map.of("sku", "1")), ValidationMode.STRICT))
                .isInstanceOf(LabelValidationException.class)
                .hasMessageContaining("price");
    }

    @Test
    void lenientValidationReportsInsteadOfThrowing() {
        LabelTemplate t = LabelTemplates.fromJson(JSON);

        var problems = DataValidator.validate(t, LabelData.empty(), ValidationMode.LENIENT);

        assertThat(problems).hasSize(2);
    }

    @Test
    void rejectsUnsupportedSchemaVersion() {
        assertThatThrownBy(() -> LabelTemplates.fromJson(JSON.replace("\"1.0\"", "\"9.9\"")))
                .isInstanceOf(LabelValidationException.class)
                .hasMessageContaining("schemaVersion");
    }

    @Test
    void convertsUnitsToPrinterDots() {
        LabelTemplate t = LabelTemplates.fromJson(JSON);

        assertThat(t.page().toDots(25.4)).isEqualTo(203); // 1 inch at 203 dpi
    }
}
