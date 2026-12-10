# Smart Label: notes for Claude Code

Open-source (Apache 2.0) Java library + web Studio for generating labels from JSON templates.
Users design a template in the Studio, save it as JSON, and the Java library renders it with
their data to PDF, PNG or ZPL.

## Core principle

**The JSON Schema in `schema/` is the contract.** The Java library is a generic interpreter:
it must never contain template-specific code. Any change to the template format touches three
places in the same change:
1. `schema/label-template-1.0.schema.json`
2. `smart-label-core` (`io/TemplateParser.java`, model classes)
3. `studio/src/template/types.ts`

## Layout

| Path | What |
|---|---|
| `schema/` | JSON Schema (draft 2020-12) + example |
| `smart-label-core/` | model, parsing, validation, placeholder binding, renderer SPI. Only dependency: Jackson |
| `smart-label-render-pdf/` | PDF via Apache PDFBox 3 + ZXing |
| `smart-label-render-image/` | PNG via Java2D + ZXing; used by the preview server |
| `smart-label-render-zpl/` | ZPL II for Zebra printers, using native barcode commands |
| `smart-label-templates/` | 5 starter templates in `src/main/resources/smartlabel/templates/` |
| `smart-label-preview-server/` | Spring Boot app for Studio previews. Not published to Maven Central |
| `studio/` | React + TypeScript + Vite + react-konva |

## Conventions

- groupId `net.javainsider`, packages `net.javainsider.smartlabel.*`, Java 17 (`maven.compiler.release`).
- Every source file starts with `// SPDX-License-Identifier: Apache-2.0`.
- Model classes are immutable records with no Jackson annotations; parsing is done by hand in `TemplateParser`.
- Template geometry is in the template's unit (mm/in/pt). Convert with `Page.toDots()` / `Page.toPoints()`, never assume pixels.
- Element type-specific settings live in `Element.properties()`; renderers read what they understand.
- Renderers register via `META-INF/services/net.javainsider.smartlabel.core.render.LabelRenderer` and must be thread-safe.
- Public API needs Javadoc. Tests: JUnit 5 + AssertJ.
- Licenses: only Apache-2.0/MIT/BSD-compatible dependencies. Never iText (AGPL).
- Commits are signed off (`git commit -s`, DCO).

## Commands

```bash
mvn -B verify                                         # build + test all Java modules
mvn -pl smart-label-core test                         # one module
mvn -pl smart-label-preview-server -am spring-boot:run  # preview server on :8080
cd studio && npm install && npm run dev               # Studio on :5173 (proxies /api to :8080)
cd studio && npm run build                            # typecheck + production build
```

## Status

Skeleton stage. Parsing, data validation and basic placeholder resolution work.
Not yet implemented: placeholder formatters (`{{price | currency:USD}}`), JSON Schema validation
on load, all three renderers (they throw `UnsupportedOperationException`), and the Studio canvas.
