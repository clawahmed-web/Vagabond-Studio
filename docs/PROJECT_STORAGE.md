# Local Project Storage

## Current implementation

The Android editor stores project files in app-private storage and works offline. The project store uses a versioned binary envelope with:
- Stable project identity and SHA-256-derived file names.
- Bounded payload size and node count.
- Format signature and explicit version.
- CRC32 integrity verification before decoding.
- Full scene validation after decoding.
- Same-directory temporary writes, file-descriptor sync and atomic replacement.
- Migrations for formats v1-v5.

A save cannot replace an existing project unless its current contents first pass validation. Corrupt or unsupported files are preserved and surfaced as errors; catalog enumeration reports damaged-file counts rather than deleting or hiding the underlying data.

## Project library

The Android Compose project library currently supports:
- Create a new project.
- Open an existing valid project.
- Rename while preserving its stable ID.
- Duplicate to a new independent ID.
- Delete after successful full validation, with UI confirmation.
- Refresh the catalog and report damaged files.

## Backup and restore

- `exportProject(id)` validates the on-disk project and returns its bounded archive bytes.
- `importProject(bytes, newId, newName)` checks size, signature, supported version, payload length, checksum, decoded scene validity and string limits.
- Import always writes under a new ID and refuses to overwrite any existing destination, including a damaged file.
- Android Storage Access Framework document pickers provide user-selected export and import destinations.
- Import opens the restored project as a new independent project.

## Autosave and session recovery

- Scene changes are debounced for 900 ms before autosaving to app-private storage.
- Manual Save remains available.
- Autosave refreshes the project catalog on success and surfaces storage failures.
- The last active project ID is stored in app-private SharedPreferences and restored on startup.
- If the stored project no longer exists, startup falls back to the local draft.
- If the stored project is corrupt, the load failure is reported; the corrupt file is not overwritten by the fallback draft.

## Validation and remaining work

Unit tests cover round-trip restoration, Unicode and hierarchy data, legacy migrations, invalid scene/emitter data, checksum corruption, corrupt-file preservation, catalog ordering, rename/duplicate/delete behavior, archive round-trip, import collision protection and independent restored identity.

Still required:
- Physical-device tests for process death, storage interruption and Android document-picker behavior.
- Device-level verification of recovery and autosave on low-, mid- and high-tier Android/HONOR hardware.
- Additional instrumentation coverage for lifecycle and OpenGL context recreation.

A CI pass verifies the tested code paths and APK assembly; it does not replace physical-device validation.
