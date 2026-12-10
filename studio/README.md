# Smart Label Studio

Browser-based designer for Smart Label templates (React + TypeScript + Vite + react-konva).

## Run locally

```bash
# 1. Start the preview server (from the repo root)
mvn -pl smart-label-preview-server -am spring-boot:run

# 2. Start the Studio
cd studio
npm install
npm run dev        # http://localhost:5173
```

The Vite dev server forwards `/api/*` to the preview server on port 8080.

## Structure

```
src/
├── main.tsx            entry point
├── App.tsx             app shell
└── template/types.ts   TypeScript mirror of schema/label-template-1.0.schema.json
```

The JSON Schema in `/schema` is the contract between the Studio and the Java library. Change it, the TypeScript types and the Java parser together.
