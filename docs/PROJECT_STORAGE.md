# Local Project Storage

## Current implementation

The Android editor persists scenes in app-private storage. The storage layer supports catalog enumeration, rename, duplicate and delete operations in addition to explicit save and recovery.

The first storage milestone uses a versioned binary document envelope:
- Stable scene identity and a SHA-256-derived file name.
- Bounded payload size and node count.
- Explicit format version and magic signature.
- CRC32 integrity check before decoding.
- Full scene validation after decoding.
- Same-directory temporary writes followed by an atomic replacement.
- File descriptor sync before the staged file is renamed.
- No cloud dependency; save and recovery work offline.

A corrupt or unsupported saved project is reported and the Save Project action is disabled. The application does not silently replace an unreadable project with a blank draft.

## Current boundaries

- Multi-project storage operations and catalog enumeration are implemented; the Compose project-library screen is the next integration step.
- Save is explicit; autosave and background save are not implemented.
- Rename, duplicate and delete are available in the storage layer; user-facing library controls are not connected yet. Delete refuses to remove a corrupt project.
- The file format is internal to the application; migrations v1-v5 are supported.
- Android physical-device storage interruption and process-death tests remain required.

## Validation

Unit tests cover round-trip restoration (including Unicode and parent-child nodes), missing projects, invalid documents, checksum corruption and replacement of an existing valid snapshot. CI results must be checked for the exact commit before calling this milestone build-verified.


## Format v5 — emitter configuration

Format v5 adds per-node particle-emitter settings: emission rate, lifetime minimum/maximum, speed minimum/maximum, direction and angular spread. Formats v1–v4 remain readable and receive conservative default emitter values. Scene validation rejects non-finite values and invalid ranges before encoding. These fields are persisted now; renderer/JNI controls are a separate integration step and must not be described as active until wired and tested.


## Multi-project storage API

- `listProjects()` scans project files and validates signatures, supported versions, payload lengths, checksums, identities and decoded scene data. It returns valid projects sorted by name plus a count of corrupt files; damaged files are not deleted by listing.
- `rename(id, name)` preserves the stable project ID and uses the guarded atomic save path.
- `duplicate(id, newId, name)` writes a full independent scene copy under a distinct ID.
- `delete(id)` first requires a successful complete load. Corrupt or unsupported project data is preserved.
- UI integration, confirmation dialogs and device-level process-death tests remain pending.


## Portable project archives and restore

- `exportProject(id)` first fully loads and validates a project, then returns its bounded v1-v5 archive bytes. The Android document-picker integration can write these bytes to a user-selected destination.
- `importProject(bytes, newId, newName)` checks archive size, signature, supported format, payload length, checksum, decoded scene validity and string limits before saving.
- Import always uses a new caller-supplied project ID and refuses to overwrite any existing destination, including a damaged file.
- Tests cover full particle-setting round-trip, independent imported identity, checksum corruption rejection and collision protection.
- Android Storage Access Framework (document picker) wiring and user-facing backup/restore controls remain pending; these APIs do not claim that a file has been exported to external storage yet.


## Autosave and recovery

- The Compose editor debounces scene-state changes for 900 ms before persisting the current scene.
- The explicit Save Project action remains available for immediate persistence.
- A successful autosave refreshes the in-memory project catalog; a failure is surfaced in the storage status and does not bypass the storage layer's corrupt-file guard.
- On next launch, the local draft is loaded when it validates. Corrupt drafts are not overwritten automatically.
