// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.binding;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.javainsider.smartlabel.core.data.LabelData;
import net.javainsider.smartlabel.core.model.FieldDefinition;
import net.javainsider.smartlabel.core.model.LabelTemplate;

/**
 * Replaces {@code {{field}}} placeholders in element values with data.
 *
 * <p>Supported now: plain fields and dot paths ({@code {{shipTo.city}}}), with the field's
 * declared default used when a value is missing.
 * <p>TODO: formatters ({@code {{price | currency:USD}}}, {@code {{date | date:dd-MMM-yyyy}}}).
 */
public final class PlaceholderResolver {

    private static final Pattern PLACEHOLDER =
            Pattern.compile("\\{\\{\\s*([\\w.]+)\\s*(?:\\|\\s*([^}]*?)\\s*)?}}");

    private final Map<String, FieldDefinition> fields;

    public PlaceholderResolver(LabelTemplate template) {
        this.fields = template.fields();
    }

    /** Resolves every placeholder in {@code text}; missing values become empty strings. */
    public String resolve(String text, LabelData data) {
        if (text == null || text.indexOf("{{") < 0) {
            return text;
        }
        Matcher m = PLACEHOLDER.matcher(text);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String path = m.group(1);
            Object value = data.get(path).orElseGet(() -> defaultFor(path));
            m.appendReplacement(out, Matcher.quoteReplacement(value == null ? "" : value.toString()));
        }
        m.appendTail(out);
        return out.toString();
    }

    /** True when the expression resolves to something other than empty, "false" or "0". */
    public boolean isTruthy(String expression, LabelData data) {
        if (expression == null || expression.isBlank()) {
            return true;
        }
        String v = resolve(expression, data).trim();
        return !(v.isEmpty() || v.equalsIgnoreCase("false") || v.equals("0"));
    }

    private Object defaultFor(String path) {
        String root = path.contains(".") ? path.substring(0, path.indexOf('.')) : path;
        FieldDefinition def = fields.get(root);
        return def == null ? null : def.defaultValue();
    }
}
