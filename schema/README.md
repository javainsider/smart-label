# Template schema

`label-template-1.0.schema.json` is the JSON Schema (draft 2020-12) for Smart Label templates. It is the contract between the Studio, which writes templates, and the Java library, which reads them.

- Point a template at the schema with `"$schema": "https://javainsider.github.io/smart-label/schema/label-template-1.0.schema.json"` to get autocomplete and validation in VS Code and IntelliJ.
- `examples/` holds a sample template. The full starter set lives in `smart-label-templates/src/main/resources/smartlabel/templates/`.

## Rules for changing the schema

1. Additive changes (new optional properties, new element types) keep `schemaVersion` `1.0`.
2. Breaking changes create a new file (`label-template-2.0.schema.json`); the Java library keeps reading older versions.
3. Update `studio/src/template/types.ts` and the parser in `smart-label-core` in the same pull request.
