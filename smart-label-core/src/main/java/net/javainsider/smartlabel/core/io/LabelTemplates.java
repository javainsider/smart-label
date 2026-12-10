// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.core.io;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.javainsider.smartlabel.core.model.LabelTemplate;

/**
 * Entry point for loading templates from files, strings, streams or the classpath.
 *
 * <pre>{@code
 * LabelTemplate t = LabelTemplates.load(Path.of("retail-shelf.json"));
 * LabelTemplate t2 = LabelTemplates.fromJson(jsonFromDatabase);
 * }</pre>
 */
public final class LabelTemplates {

    private LabelTemplates() {
    }

    public static LabelTemplate load(Path path) {
        try (InputStream in = Files.newInputStream(path)) {
            return TemplateParser.parse(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read template " + path, e);
        }
    }

    public static LabelTemplate fromJson(String json) {
        return TemplateParser.parse(json);
    }

    public static LabelTemplate fromStream(InputStream in) {
        return TemplateParser.parse(in);
    }

    /** Loads a template bundled on the classpath, e.g. {@code "templates/retail-shelf.json"}. */
    public static LabelTemplate fromClasspath(String resource) {
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        try (InputStream in = cl.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalArgumentException("Template not found on classpath: " + resource);
            }
            return TemplateParser.parse(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read template " + resource, e);
        }
    }
}
