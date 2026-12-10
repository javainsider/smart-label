// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.data;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The values for one label, keyed by field name.
 *
 * <p>Nested values can be reached with dot paths, e.g. {@code {{shipTo.city}}} when
 * {@code shipTo} is itself a map.
 */
public final class LabelData {

    private final Map<String, Object> values;

    private LabelData(Map<String, Object> values) {
        this.values = Collections.unmodifiableMap(new LinkedHashMap<>(values));
    }

    public static LabelData of(Map<String, ?> values) {
        return new LabelData(values == null ? Map.of() : Map.copyOf(values));
    }

    public static LabelData empty() {
        return new LabelData(Map.of());
    }

    /** Looks up a value by name or dot path. */
    public Optional<Object> get(String path) {
        Object current = values;
        for (String part : path.split("\\.")) {
            if (!(current instanceof Map<?, ?> map)) {
                return Optional.empty();
            }
            current = map.get(part);
            if (current == null) {
                return Optional.empty();
            }
        }
        return Optional.of(current);
    }

    public Map<String, Object> asMap() {
        return values;
    }
}
