# AKARI architecture decisions

## ADR-001: Keep the reading core separate from AI additions

**Decision:** Preserve the Mihon-derived reading/navigation/data layer as the core. Implement AKARI AI, translation, and extension-store features as separate modules with narrow interfaces.

**Reason:** Avoid destabilizing library, reader, download, and extension behavior while adding experimental systems.

## ADR-002: Advanced features live under More

**Decision:** Keep the primary navigation focused on reading. Place AI workspace, extension store, translation tools, and advanced settings in a dedicated More destination.

## ADR-003: Provider credentials are user-owned secrets

**Decision:** Never commit API tokens. Store user-provided credentials using Android secure storage; redact them from logs and diagnostics.

## ADR-004: Extensions are untrusted

**Decision:** Validate extension metadata and package compatibility, show requested permissions, and require explicit confirmation. Generated extension code must not execute automatically.

## ADR-005: Support modest Android devices

**Decision:** Target Android 11 / API 30 compatibility and profile memory/network work. Prefer lazy loading, bounded caches, background work, and opt-in expensive features.

## ADR-006: Preserve upstream legal notices

**Decision:** Retain Apache-2.0 license and applicable upstream notices for reused Mihon source/assets. AKARI branding does not remove upstream attribution obligations.
