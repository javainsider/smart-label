// SPDX-License-Identifier: Apache-2.0
package net.javainsider.smartlabel.templates;

import java.util.List;

import net.javainsider.smartlabel.core.io.LabelTemplates;
import net.javainsider.smartlabel.core.model.LabelTemplate;

/**
 * The starter templates bundled with Smart Label.
 *
 * <pre>{@code
 * LabelTemplate shelf = StarterTemplates.RETAIL_SHELF.load();
 * }</pre>
 *
 * These are ordinary template files: copy one, open it in the Studio, and adapt it.
 */
public enum StarterTemplates {

    RETAIL_SHELF("retail-shelf-50x30"),
    PRODUCT_BARCODE("product-barcode-60x40"),
    SHIPPING_4X6("shipping-4x6"),
    ASSET_TAG("asset-tag-50x25"),
    WAREHOUSE_BIN("warehouse-bin-100x50");

    private static final String BASE = "smartlabel/templates/";

    private final String id;

    StarterTemplates(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    /** Classpath location of the template JSON. */
    public String resource() {
        return BASE + id + ".json";
    }

    public LabelTemplate load() {
        return LabelTemplates.fromClasspath(resource());
    }

    public static List<LabelTemplate> loadAll() {
        return List.of(values()).stream().map(StarterTemplates::load).toList();
    }
}
