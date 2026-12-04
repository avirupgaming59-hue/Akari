# Cache and Performance

**Catalog range:** 446-493  
**Entries:** 48

## Category access

Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions.

- Show category title, monochrome category icon, purpose, count and search entry.
- Every setting row shows exact label, its unique icon, current value/status and a concise explanation.
- Global search indexes exact label, specification ID, category, explanation and Bengali/English synonyms; results open the exact editor.
- Visible Settings/More/gear entry points are mandatory; hidden gestures cannot be the sole access method.
- Manga entries reuse the existing canonical 10-group MangaReaderSettings/MangaReaderOverride and ReaderSettingsDrawer. Map catalog entries into existing groups; do not create a competing settings engine.
- Novel typography belongs in Novel Reader; video playback in AnimePlayerScreen; downloads and storage in their own screens/managers.

## Individual settings

### 446. Image Decode Cache

- **Specification ID:** `akari.setting.12-cache-performance.image_decode_cache`
- **Function:** Controls image decode cache in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 447. Decoded Image Cache Size

- **Specification ID:** `akari.setting.12-cache-performance.decoded_image_cache_size`
- **Function:** Controls decoded image cache size in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 448. Image Memory Cache Limit

- **Specification ID:** `akari.setting.12-cache-performance.image_memory_cache_limit`
- **Function:** Controls image memory cache limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 449. Image Disk Cache Limit

- **Specification ID:** `akari.setting.12-cache-performance.image_disk_cache_limit`
- **Function:** Controls image disk cache limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 450. Page Cache Limit

- **Specification ID:** `akari.setting.12-cache-performance.page_cache_limit`
- **Function:** Controls page cache limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 451. Thumbnail Cache Limit

- **Specification ID:** `akari.setting.12-cache-performance.thumbnail_cache_limit`
- **Function:** Controls thumbnail cache limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 452. Chapter Cache Limit

- **Specification ID:** `akari.setting.12-cache-performance.chapter_cache_limit`
- **Function:** Controls chapter cache limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 453. Cache Cleanup

- **Specification ID:** `akari.setting.12-cache-performance.cache_cleanup`
- **Function:** Controls cache cleanup in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 454. Automatic Cache Cleanup

- **Specification ID:** `akari.setting.12-cache-performance.automatic_cache_cleanup`
- **Function:** Controls automatic cache cleanup in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 455. Manual Cache Cleanup

- **Specification ID:** `akari.setting.12-cache-performance.manual_cache_cleanup`
- **Function:** Controls manual cache cleanup in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 456. Cache Expiration Time

- **Specification ID:** `akari.setting.12-cache-performance.cache_expiration_time`
- **Function:** Controls cache expiration time in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 457. Cache Retention Policy

- **Specification ID:** `akari.setting.12-cache-performance.cache_retention_policy`
- **Function:** Controls cache retention policy in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 458. Cache Priority

- **Specification ID:** `akari.setting.12-cache-performance.cache_priority`
- **Function:** Controls cache priority in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 459. Cache Compression

- **Specification ID:** `akari.setting.12-cache-performance.cache_compression`
- **Function:** Controls cache compression in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 460. Cache Storage Location

- **Specification ID:** `akari.setting.12-cache-performance.cache_storage_location`
- **Function:** Controls cache storage location in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 461. Cache on Internal Storage

- **Specification ID:** `akari.setting.12-cache-performance.cache_on_internal_storage`
- **Function:** Controls cache on internal storage in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 462. Cache on External Storage

- **Specification ID:** `akari.setting.12-cache-performance.cache_on_external_storage`
- **Function:** Controls cache on external storage in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 463. Cache on SD Card

- **Specification ID:** `akari.setting.12-cache-performance.cache_on_sd_card`
- **Function:** Controls cache on sd card in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 464. Cache on USB Storage

- **Specification ID:** `akari.setting.12-cache-performance.cache_on_usb_storage`
- **Function:** Controls cache on usb storage in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 465. Low Memory Mode

- **Specification ID:** `akari.setting.12-cache-performance.low_memory_mode`
- **Function:** Controls low memory mode in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 466. Memory Usage Limit

- **Specification ID:** `akari.setting.12-cache-performance.memory_usage_limit`
- **Function:** Controls memory usage limit in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 467. Maximum Concurrent Image Decoding

- **Specification ID:** `akari.setting.12-cache-performance.maximum_concurrent_image_decoding`
- **Function:** Controls maximum concurrent image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 468. Image Decoding Priority

- **Specification ID:** `akari.setting.12-cache-performance.image_decoding_priority`
- **Function:** Controls image decoding priority in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 469. Hardware Image Decoding

- **Specification ID:** `akari.setting.12-cache-performance.hardware_image_decoding`
- **Function:** Controls hardware image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 470. Software Image Decoding

- **Specification ID:** `akari.setting.12-cache-performance.software_image_decoding`
- **Function:** Controls software image decoding in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 471. GPU Rendering

- **Specification ID:** `akari.setting.12-cache-performance.gpu_rendering`
- **Function:** Controls gpu rendering in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 472. CPU Rendering

- **Specification ID:** `akari.setting.12-cache-performance.cpu_rendering`
- **Function:** Controls cpu rendering in the bounded cache/performance pipeline with memory/concurrency limits and actual status.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 473. Hardware Acceleration

- **Specification ID:** `akari.setting.12-cache-performance.hardware_acceleration`
- **Function:** Controls hardware acceleration in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 474. Software Rendering Fallback

- **Specification ID:** `akari.setting.12-cache-performance.software_rendering_fallback`
- **Function:** Controls software rendering fallback in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 475. Background Image Loading

- **Specification ID:** `akari.setting.12-cache-performance.background_image_loading`
- **Function:** Applies background image loading to the correct app/reader surface; preserve original Manga and Video colors by default.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 476. Progressive Image Loading

- **Specification ID:** `akari.setting.12-cache-performance.progressive_image_loading`
- **Function:** Records or presents progressive image loading from actual reading-session events and durable progress data.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 477. Image Loading Priority

- **Specification ID:** `akari.setting.12-cache-performance.image_loading_priority`
- **Function:** Controls image loading priority in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 478. Image Loading Timeout

- **Specification ID:** `akari.setting.12-cache-performance.image_loading_timeout`
- **Function:** Controls image loading timeout in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Slider/bounded number
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 479. Failed Image Retry

- **Specification ID:** `akari.setting.12-cache-performance.failed_image_retry`
- **Function:** Controls failed image retry in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Action/destination
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 480. Image Loading Error Recovery

- **Specification ID:** `akari.setting.12-cache-performance.image_loading_error_recovery`
- **Function:** Controls image loading error recovery in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 481. Corrupted Image Handling

- **Specification ID:** `akari.setting.12-cache-performance.corrupted_image_handling`
- **Function:** Controls corrupted image handling in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 482. Missing Image Placeholder

- **Specification ID:** `akari.setting.12-cache-performance.missing_image_placeholder`
- **Function:** Controls missing image placeholder in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 483. Broken Page Detection

- **Specification ID:** `akari.setting.12-cache-performance.broken_page_detection`
- **Function:** Controls broken page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 484. Empty Page Detection

- **Specification ID:** `akari.setting.12-cache-performance.empty_page_detection`
- **Function:** Controls empty page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 485. Duplicate Page Detection

- **Specification ID:** `akari.setting.12-cache-performance.duplicate_page_detection`
- **Function:** Controls duplicate page detection in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 486. Automatic Page Sorting

- **Specification ID:** `akari.setting.12-cache-performance.automatic_page_sorting`
- **Function:** Controls automatic page sorting in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 487. Natural Filename Sorting

- **Specification ID:** `akari.setting.12-cache-performance.natural_filename_sorting`
- **Function:** Controls natural filename sorting in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 488. Numeric Filename Sorting

- **Specification ID:** `akari.setting.12-cache-performance.numeric_filename_sorting`
- **Function:** Controls numeric filename sorting in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 489. Alphabetical Filename Sorting

- **Specification ID:** `akari.setting.12-cache-performance.alphabetical_filename_sorting`
- **Function:** Controls alphabetical filename sorting in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Validated text/path/language input
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 490. Reverse Filename Sorting

- **Specification ID:** `akari.setting.12-cache-performance.reverse_filename_sorting`
- **Function:** Controls reverse filename sorting in local-library/storage with Android 11 scoped storage and SAF for user-selected folders.
- **Control:** Boolean only if truly binary
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 491. Custom Page Ordering

- **Specification ID:** `akari.setting.12-cache-performance.custom_page_ordering`
- **Function:** Controls custom page ordering in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 492. Manual Page Reordering

- **Specification ID:** `akari.setting.12-cache-performance.manual_page_reordering`
- **Function:** Controls manual page reordering in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

### 493. Page Sequence Correction

- **Specification ID:** `akari.setting.12-cache-performance.page_sequence_correction`
- **Function:** Controls page sequence correction in the cache and performance subsystem; it must change a real operation/value, expose state, validate input and report unsupported dependencies.
- **Control:** Enum/multi-choice selector; refine against semantics
- **UI location:** Settings → Performance & Storage → Cache; Manga Reader drawer → Memory & Cache; show measured usage and safe actions. Also reachable through global Settings Search.
- **Search:** Exact name, ID, category, explanation and Bengali/English synonyms; result opens this exact editor and focuses its control.
- **Persistence:** Store at the narrowest meaningful scope (global, device, series/manga, chapter, book, source or session); show inherited value and provide scoped Reset.
- **Test:** Verify actual subsystem effect, save/reopen, reset, invalid-value handling and conflicts with related settings.

## Acceptance rules

1. Do not make every entry a Boolean. Choose a control based on the real meaning.
2. Preserve all catalog identities; document aliases and share backing state only when semantics are identical.
3. Do not apply Manga bitmap settings to Novel text or Video playback.
4. Hardware/provider limitations must be explicit, never simulated.
5. OCR/translation needs real providers and visible progress/errors.
6. A setting is complete only after actual behavior and persistence are tested.