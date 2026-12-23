# Template and Pack Format

## 1. Design

Templates are versioned declarative documents describing a scene and references to known assets and built-in effects. They are data, not programs.

## 2. Required envelope

A template document should include:
- `format`: stable format identifier.
- `schemaVersion`: integer schema version.
- `id`: stable template identifier.
- `name`: display name.
- `engineCompatibility`: supported engine range.
- `canvas`: dimensions and coordinate convention.
- `assets`: bounded references to included or known assets.
- `scene`: layers and typed nodes.
- `metadata`: optional author and descriptive information.

## 3. Allowed content

Nodes may reference a finite registry of built-in component types and shader identifiers. Parameters must match the component schema and declared numeric ranges. Asset paths must resolve within the pack's sandboxed root.

## 4. Prohibited content

Reject scripts, bytecode, native libraries, shell commands, arbitrary URLs as runtime resources, arbitrary shader source, path traversal, symlinks escaping the pack, unknown component types and executable payloads.

## 5. Validation

Validate archive size and expanded size, file count, compression ratio, JSON depth, string lengths, numeric ranges, dimensions, node count, asset references and compatibility. Reject malformed or over-budget content before import. Never partially activate an invalid pack.

## 6. Integrity and provenance

Official downloadable packs should have a signed manifest and cryptographic hashes. Display pack origin and version. User-created packs can be imported locally but remain untrusted until validation. A hash proves integrity, not that the content is safe or legally reusable.

## 7. Versioning

Provide explicit schema migrations for supported older versions. If migration is not possible, preserve the original file and explain the incompatibility. Do not silently rewrite user templates.

## 8. Example (illustrative)

```json
{
  "format": "vagabond-scene",
  "schemaVersion": 1,
  "id": "sample.glowing-particles",
  "name": "Glowing Particles",
  "engineCompatibility": { "min": 1, "max": 1 },
  "canvas": { "width": 1080, "height": 1920 },
  "assets": [],
  "scene": {
    "layers": [
      {
        "id": "main",
        "nodes": [
          {
            "id": "emitter-1",
            "type": "particleEmitter",
            "shader": "builtin.softGlow",
            "parameters": {
              "rate": 40,
              "lifetime": 2.5,
              "opacity": 0.8
            }
          }
        ]
      }
    ]
  }
}
```

This example is a specification illustration, not evidence that the importer is implemented.
