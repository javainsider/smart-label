# Smart Label

**Design labels visually. Print them from Java.**

Smart Label is a free, open-source Java library and visual Studio for creating product, shelf, shipping and inventory labels. You design a label template once in the Studio, save it as a JSON file, and the Java library combines that template with your data to produce labels as PDF, PNG or printer-ready output such as ZPL.

[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
![Status](https://img.shields.io/badge/status-early%20development-orange.svg)
![Java](https://img.shields.io/badge/java-17%2B-red.svg)

🌐 Website: [javainsider.github.io](https://javainsider.github.io)

> [!NOTE]
> Smart Label is in **early development**. There is no published release yet, and the APIs and template format shown below are planned and may change. Watch this repository to be notified of the first release.

---

## Why Smart Label?

Most label tools are either commercial desktop applications or hosted APIs that charge per label. Smart Label aims to be:

- **Free and self-hosted:** a plain Maven dependency, with no service to call and no per-label fees
- **Template-driven:** layouts live in JSON files, not in code, so changing a label needs no rebuild
- **Visual:** a browser-based Studio for people who would rather drag and drop than write coordinates
- **Printer-friendly:** sizes in real units (mm or inches) and output for both office printers and thermal label printers

## Features (planned)

| | |
|---|---|
| 🎨 **Visual Studio** | Drag-and-drop editor with rulers in mm, snapping, layers, and a live preview |
| 🧩 **JSON templates** | Readable, versioned template files validated against a published JSON Schema |
| 🔄 **Dynamic data** | `{{placeholders}}`, formatting (currency, dates), conditional elements, and repeating rows |
| ▥ **Barcodes & 2D codes** | Code 128, Code 39, EAN-13, UPC-A, QR Code, Data Matrix |
| 🖨️ **Multiple outputs** | PDF, PNG, ZPL (Zebra), TSPL (TSC), with more to come |
| 📦 **Starter templates** | Shelf price tag, product barcode, 4×6 shipping, asset tag, and warehouse bin label |
| 🔌 **Extensible** | Plug in custom element types and renderers through Java's `ServiceLoader` |

## How it works

```
┌──────────────┐   saves    ┌────────────────┐   loaded by   ┌──────────────┐   renders   ┌─────────────────┐
│  Studio (UI) │ ─────────► │ template.json  │ ────────────► │ Java library │ ──────────► │ PDF / PNG / ZPL │
└──────────────┘            └────────────────┘               └──────────────┘             └─────────────────┘
                                                                     ▲
                                                           your data │ (Map, JSON, POJO)
```

1. **Design:** lay out the label in the Studio and declare the fields it needs (SKU, price, address and so on).
2. **Export:** save the template as JSON and keep it in Git, a database, or on a server.
3. **Generate:** load the template in Java, pass your data, and get a label.

The library contains no template-specific code. It is a generic engine that renders any valid template, so users can create their own templates without touching Java.

## Template example

```json
{
  "schemaVersion": "1.0",
  "id": "retail-shelf-50x30",
  "name": "Retail Shelf Label",
  "page": { "width": 50, "height": 30, "unit": "mm", "dpi": 203 },
  "fields": {
    "name":  { "type": "string",  "required": true },
    "price": { "type": "decimal", "required": true, "format": "currency:USD" },
    "sku":   { "type": "string",  "required": true }
  },
  "sections": [
    {
      "id": "body",
      "elements": [
        { "id": "title",   "type": "text",    "x": 2, "y": 2,  "w": 46, "h": 6, "value": "{{name}}", "overflow": "shrink" },
        { "id": "price",   "type": "text",    "x": 2, "y": 9,  "w": 30, "h": 9, "value": "{{price}}", "font": { "size": 18, "weight": "bold" } },
        { "id": "barcode", "type": "barcode", "x": 2, "y": 20, "w": 32, "h": 8, "symbology": "CODE128", "value": "{{sku}}" },
        { "id": "qr",      "type": "qrcode",  "x": 38, "y": 18, "size": 10, "value": "https://example.com/p/{{sku}}" }
      ]
    }
  ]
}
```

## Usage (planned API)

```xml
<dependency>
  <groupId>net.javainsider</groupId>
  <artifactId>smart-label-core</artifactId>
  <version><!-- first release coming soon --></version>
</dependency>
```

```java
LabelTemplate template = LabelTemplates.load(Path.of("retail-shelf.json"));

Map<String, Object> data = Map.of(
    "name",  "Organic Coffee 500g",
    "price", 4.99,
    "sku",   "012345678905"
);

byte[] pdf = Renderers.pdf().render(template, data);   // PDF
String zpl = Renderers.zpl().render(template, data);   // send to a Zebra printer on port 9100
```

Templates are immutable and thread-safe once loaded, so you can load once and render thousands of labels.

## Project structure (planned)

```
smart-label/
├── schema/                      JSON Schema for templates + examples
├── smart-label-core/            template model, parsing, validation, data binding
├── smart-label-render-pdf/      PDF output (Apache PDFBox)
├── smart-label-render-image/    PNG output (Java2D)
├── smart-label-render-zpl/      Zebra ZPL output
├── smart-label-templates/       the starter templates
├── smart-label-preview-server/  preview service used by the Studio
└── studio/                      web-based template designer (React + TypeScript)
```

## Roadmap

- [ ] Template JSON Schema v1.0
- [ ] Core library: parsing, validation, data binding
- [ ] PDF and PNG renderers
- [ ] Five starter templates
- [ ] Studio MVP: open, edit, bind fields, export JSON
- [ ] Live preview service
- [ ] ZPL and TSPL renderers, tested on real printers
- [ ] First release on Maven Central
- [ ] Hosted Studio and documentation site

## Contributing

Contributions, ideas and feedback are welcome, and it's a great time to help shape the template format.

- Open an [issue](https://github.com/javainsider/smart-label/issues) to report a bug or suggest a feature.
- Pull requests should target the default branch and include tests where it makes sense.
- Please sign off your commits (`git commit -s`) to certify the [Developer Certificate of Origin](https://developercertificate.org/).

## License

Smart Label is licensed under the [Apache License 2.0](LICENSE). You are free to use it in personal and commercial projects, modify it, and distribute it.

---

Made by [Java Insider](https://javainsider.github.io).
