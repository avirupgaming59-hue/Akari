# Deep Functional Specification — Cache and Performance

**Catalog range:** 446-493    
**Detailed entries:** 48

These are implementation contracts, not evidence that the feature already exists. Inspect Akari source and connect to the actual domain owner.

## Shared category rules
- Every setting is reachable through a visible labelled route and global Settings Search.
- Use appropriate controls and action feedback; do not make every item a toggle.
- Preserve media artwork and source files; display transformations are non-destructive.
- Do not invent platform/hardware capabilities, dependencies or test results.
- Reuse existing settings persistence/managers; do not create a second source of truth.

## Detailed setting-by-setting contracts

## 446. Image Decode Cache

**Specification ID:** `akari.setting.12-cache-performance.image_decode_cache`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 447. Decoded Image Cache Size

**Specification ID:** `akari.setting.12-cache-performance.decoded_image_cache_size`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 448. Image Memory Cache Limit

**Specification ID:** `akari.setting.12-cache-performance.image_memory_cache_limit`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 449. Image Disk Cache Limit

**Specification ID:** `akari.setting.12-cache-performance.image_disk_cache_limit`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 450. Page Cache Limit

**Specification ID:** `akari.setting.12-cache-performance.page_cache_limit`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 451. Thumbnail Cache Limit

**Specification ID:** `akari.setting.12-cache-performance.thumbnail_cache_limit`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 452. Chapter Cache Limit

**Specification ID:** `akari.setting.12-cache-performance.chapter_cache_limit`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 453. Cache Cleanup

**Specification ID:** `akari.setting.12-cache-performance.cache_cleanup`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 454. Automatic Cache Cleanup

**Specification ID:** `akari.setting.12-cache-performance.automatic_cache_cleanup`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 455. Manual Cache Cleanup

**Specification ID:** `akari.setting.12-cache-performance.manual_cache_cleanup`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. This operation can affect files, settings or cached data: show the target and impact, require explicit confirmation, and provide rollback/recovery where technically possible.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 456. Cache Expiration Time

**Specification ID:** `akari.setting.12-cache-performance.cache_expiration_time`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 457. Cache Retention Policy

**Specification ID:** `akari.setting.12-cache-performance.cache_retention_policy`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 458. Cache Priority

**Specification ID:** `akari.setting.12-cache-performance.cache_priority`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 459. Cache Compression

**Specification ID:** `akari.setting.12-cache-performance.cache_compression`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 460. Cache Storage Location

**Specification ID:** `akari.setting.12-cache-performance.cache_storage_location`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 461. Cache on Internal Storage

**Specification ID:** `akari.setting.12-cache-performance.cache_on_internal_storage`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 462. Cache on External Storage

**Specification ID:** `akari.setting.12-cache-performance.cache_on_external_storage`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 463. Cache on SD Card

**Specification ID:** `akari.setting.12-cache-performance.cache_on_sd_card`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 464. Cache on USB Storage

**Specification ID:** `akari.setting.12-cache-performance.cache_on_usb_storage`

**Exact functional meaning:** Changes a real cache budget/policy and calls the cache manager to enforce it. Show current bytes/items, new budget and whether cleanup is pending; do not report a limit applied until eviction completes.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Library → Downloads/Download Queue for actions, or Settings → Downloads & Network for defaults. A chapter/volume detail screen may expose Download. Use a file-picker/SAF action for a custom directory; do not ask the user to type a private filesystem path.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 465. Low Memory Mode

**Specification ID:** `akari.setting.12-cache-performance.low_memory_mode`

**Exact functional meaning:** Controls low memory mode in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 466. Memory Usage Limit

**Specification ID:** `akari.setting.12-cache-performance.memory_usage_limit`

**Exact functional meaning:** Controls memory usage limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 467. Maximum Concurrent Image Decoding

**Specification ID:** `akari.setting.12-cache-performance.maximum_concurrent_image_decoding`

**Exact functional meaning:** Controls maximum concurrent image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 468. Image Decoding Priority

**Specification ID:** `akari.setting.12-cache-performance.image_decoding_priority`

**Exact functional meaning:** Controls image decoding priority in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 469. Hardware Image Decoding

**Specification ID:** `akari.setting.12-cache-performance.hardware_image_decoding`

**Exact functional meaning:** Controls hardware image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 470. Software Image Decoding

**Specification ID:** `akari.setting.12-cache-performance.software_image_decoding`

**Exact functional meaning:** Controls software image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Reader Settings → Image Processing. Use a before/after preview on a sample page, adjust the selected parameter, then apply to the render pipeline. Original source image bytes must remain unchanged.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 471. GPU Rendering

**Specification ID:** `akari.setting.12-cache-performance.gpu_rendering`

**Exact functional meaning:** Controls gpu rendering in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 472. CPU Rendering

**Specification ID:** `akari.setting.12-cache-performance.cpu_rendering`

**Exact functional meaning:** Controls cpu rendering in the bounded cache/performance pipeline with memory/concurrency limits and actual status.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 473. Hardware Acceleration

**Specification ID:** `akari.setting.12-cache-performance.hardware_acceleration`

**Exact functional meaning:** Controls hardware acceleration in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 474. Software Rendering Fallback

**Specification ID:** `akari.setting.12-cache-performance.software_rendering_fallback`

**Exact functional meaning:** Controls software rendering fallback in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 475. Background Image Loading

**Specification ID:** `akari.setting.12-cache-performance.background_image_loading`

**Exact functional meaning:** Applies background image loading to the correct app/reader surface; preserve original Manga and Video colors by default.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 476. Progressive Image Loading

**Specification ID:** `akari.setting.12-cache-performance.progressive_image_loading`

**Exact functional meaning:** Records or presents progressive image loading from actual reading-session events and durable progress data.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 477. Image Loading Priority

**Specification ID:** `akari.setting.12-cache-performance.image_loading_priority`

**Exact functional meaning:** Controls image loading priority in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 478. Image Loading Timeout

**Specification ID:** `akari.setting.12-cache-performance.image_loading_timeout`

**Exact functional meaning:** Controls image loading timeout in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Slider/bounded number. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 479. Failed Image Retry

**Specification ID:** `akari.setting.12-cache-performance.failed_image_retry`

**Exact functional meaning:** Controls failed image retry in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Action/destination. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 480. Image Loading Error Recovery

**Specification ID:** `akari.setting.12-cache-performance.image_loading_error_recovery`

**Exact functional meaning:** Controls image loading error recovery in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 481. Corrupted Image Handling

**Specification ID:** `akari.setting.12-cache-performance.corrupted_image_handling`

**Exact functional meaning:** Controls corrupted image handling in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 482. Missing Image Placeholder

**Specification ID:** `akari.setting.12-cache-performance.missing_image_placeholder`

**Exact functional meaning:** Controls missing image placeholder in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 483. Broken Page Detection

**Specification ID:** `akari.setting.12-cache-performance.broken_page_detection`

**Exact functional meaning:** Controls broken page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 484. Empty Page Detection

**Specification ID:** `akari.setting.12-cache-performance.empty_page_detection`

**Exact functional meaning:** Controls empty page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 485. Duplicate Page Detection

**Specification ID:** `akari.setting.12-cache-performance.duplicate_page_detection`

**Exact functional meaning:** Controls duplicate page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 486. Automatic Page Sorting

**Specification ID:** `akari.setting.12-cache-performance.automatic_page_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 487. Natural Filename Sorting

**Specification ID:** `akari.setting.12-cache-performance.natural_filename_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 488. Numeric Filename Sorting

**Specification ID:** `akari.setting.12-cache-performance.numeric_filename_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 489. Alphabetical Filename Sorting

**Specification ID:** `akari.setting.12-cache-performance.alphabetical_filename_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Validated text/path/language input. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 490. Reverse Filename Sorting

**Specification ID:** `akari.setting.12-cache-performance.reverse_filename_sorting`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Boolean only if truly binary. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 491. Custom Page Ordering

**Specification ID:** `akari.setting.12-cache-performance.custom_page_ordering`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Open Settings → Performance & Storage → Cache or Reader Settings → Memory & Cache. Show measured current usage, configured budget and the exact cleanup/retry action; destructive cache clearing requires confirmation.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 492. Manual Page Reordering

**Specification ID:** `akari.setting.12-cache-performance.manual_page_reordering`

**Exact functional meaning:** Changes the ordering comparator used by the actual page/chapter/file list. Apply a stable sort, preserve item identity and keep progress/bookmark references attached to their content IDs.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.

## 493. Page Sequence Correction

**Specification ID:** `akari.setting.12-cache-performance.page_sequence_correction`

**Exact functional meaning:** Controls page sequence correction in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.

**Where to find it:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.. Global Settings Search must also index it and open this exact editor.

**How to open and use it:** Tap the visible setting row to open its detail editor. Apply the value, preview where possible, and use a scope-specific Reset.

**Control design:** Enum/multi-choice selector; refine against semantics. Display current value, supported options, units/ranges and capability state. Preview visual changes; show progress/result for actions. Apply immediately only when safe; otherwise expose Apply/Cancel.

**Runtime owner:** Connect to MangaPageCacheManager, MangaDiskCacheManager, AdaptiveMemoryBudget, image decode dispatcher and cache index repository. Read the setting from the real rendering/scheduler/cache/download pipeline rather than maintaining UI-only state. Reuse current implementations and canonical storage. If the label overlaps an existing setting, keep the catalogue row as an alias to the same backing behavior and document that mapping.

**Persistence and default:** Inspect existing defaults and schema before choosing a value. Preserve the current Akari default unless a documented migration is required. Store UI preferences at global/device/reader scope; operations such as clearing cache or downloading are actions, not persistent Boolean flags. Never store a selected SAF folder as an arbitrary raw path; persist the granted content URI where supported.

**Search and direct access:** Index exact label, stable ID, category, explanation, common synonyms and Bengali/English terms. Search selection deep-links to this editor and returns to the prior screen on Back.

**Dependencies and failure handling:** Check Android API level, hardware/provider support, granted URI access, storage availability, memory budget and lifecycle. Show unavailable/permission-required/dependency-required states with the exact reason. Do not silently fall back to a fake implementation.

**Acceptance tests:** Open from the stated path; exercise the control/action; verify real visual/runtime effect; verify original files are unchanged; test permission denial/device without capability/low-memory condition; navigate away and reopen; reset or cancel; confirm errors and recovery are visible. Record actual results per setting.
