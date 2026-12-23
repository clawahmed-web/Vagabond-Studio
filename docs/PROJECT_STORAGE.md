# Local Project Storage

## Current implementation

The Android editor now has an explicit **Save Project** action for its current local draft. On startup, it attempts to recover the last saved draft from app-private storage.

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

- This milestone persists one working draft, not a multi-project library.
- Save is explicit; autosave and background save are not implemented.
- No project rename, duplicate, delete, import or export UI exists yet.
- The file format is internal to the application; migrations beyond format version 1 are pending.
- Android physical-device storage interruption and process-death tests remain required.

## Validation

Unit tests cover round-trip restoration (including Unicode and parent-child nodes), missing projects, invalid documents, checksum corruption and replacement of an existing valid snapshot. CI results must be checked for the exact commit before calling this milestone build-verified.


## Format v5 — emitter configuration

Format v5 adds per-node particle-emitter settings: emission rate, lifetime minimum/maximum, speed minimum/maximum, direction and angular spread. Formats v1–v4 remain readable and receive conservative default emitter values. Scene validation rejects non-finite values and invalid ranges before encoding. These fields are persisted now; renderer/JNI controls are a separate integration step and must not be described as active until wired and tested.
