// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.render;

import java.util.Locale;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeMap;

/**
 * Finds {@link LabelRenderer} implementations on the classpath.
 *
 * <pre>{@code
 * byte[] pdf = Renderers.get("pdf").render(template, data);
 * }</pre>
 */
public final class Renderers {

    private static final Map<String, LabelRenderer> BY_FORMAT = load();

    private Renderers() {
    }

    /**
     * Returns the renderer for {@code format}.
     *
     * @throws IllegalArgumentException if no module providing that format is on the classpath
     */
    public static LabelRenderer get(String format) {
        LabelRenderer r = BY_FORMAT.get(format.toLowerCase(Locale.ROOT));
        if (r == null) {
            throw new IllegalArgumentException("No renderer for format '" + format
                    + "'. Available: " + available()
                    + ". Add the matching smart-label-render-* dependency.");
        }
        return r;
    }

    public static Set<String> available() {
        return BY_FORMAT.keySet();
    }

    private static Map<String, LabelRenderer> load() {
        Map<String, LabelRenderer> map = new TreeMap<>();
        for (LabelRenderer r : ServiceLoader.load(LabelRenderer.class)) {
            map.putIfAbsent(r.format().toLowerCase(Locale.ROOT), r);
        }
        return Map.copyOf(map);
    }
}
