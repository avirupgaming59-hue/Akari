package com.akari.reader.localization

import androidx.compose.runtime.compositionLocalOf
import org.json.JSONObject

data class AkariStrings(
    val appName: String = "AKARI",
    val navLibrary: String = "Library",
    val navUpdates: String = "Updates",
    val navHistory: String = "History",
    val navBrowse: String = "Browse",
    val navMore: String = "More",
    val all: String = "All",
    val manga: String = "Manga",
    val novels: String = "Novels",
    val anime: String = "Anime",
    val searchHint: String = "Search titles, authors, or sources…",
    val importLocal: String = "Import File",
    val emptyLibraryTitle: String = "Your Sanctuary is Quiet",
    val emptyLibraryBody: String = "Discover manga, public-domain novels, and anime in Browse—or import CBZ, EPUB, TXT, or video files directly from your device.",
    val browseSources: String = "Browse Catalogs",
    val addToLibrary: String = "Add to Library",
    val inLibrary: String = "In Library",
    val chaptersAndEpisodes: String = "Chapters & Episodes",
    val download: String = "Download",
    val downloaded: String = "Downloaded",
    val downloads: String = "Downloads",
    val extensions: String = "Extension Ecosystem",
    val aiWorkspace: String = "AKARI AI Workspace",
    val themeStudio: String = "Theme & Color Studio",
    val languageManager: String = "Language & Localization",
    val coreSettings: String = "Core Settings",
    val translateTab: String = "Translate",
    val assistantTab: String = "Assistant",
    val authorTab: String = "Author",
    val providersTab: String = "Providers",
    val glossary: String = "Glossary",
    val clearAll: String = "Clear All",
    val untrustedExtensionTitle: String = "Extension Permission Review",
    val approveAndInstall: String = "Approve & Install",
    val cancel: String = "Cancel",
    val save: String = "Save",
    val testConnection: String = "Test Connection",
    val themeModeLabel: String = "Theme Mode",
    val amoledBlack: String = "Pure AMOLED Black",
    val lightMode: String = "Light",
    val darkMode: String = "Dark",
    val systemDefault: String = "System Default",
    val floatingAiOrb: String = "Floating AKARI AI Orb",
    val readerPreferences: String = "Reader Defaults",
    val noticesAndLicenses: String = "Licenses & Attribution"
) {
    fun toJsonMapString(): String {
        return JSONObject().apply {
            put("appName", appName)
            put("navLibrary", navLibrary)
            put("navUpdates", navUpdates)
            put("navHistory", navHistory)
            put("navBrowse", navBrowse)
            put("navMore", navMore)
            put("all", all)
            put("manga", manga)
            put("novels", novels)
            put("anime", anime)
            put("searchHint", searchHint)
            put("importLocal", importLocal)
            put("emptyLibraryTitle", emptyLibraryTitle)
            put("emptyLibraryBody", emptyLibraryBody)
            put("browseSources", browseSources)
            put("addToLibrary", addToLibrary)
            put("inLibrary", inLibrary)
            put("chaptersAndEpisodes", chaptersAndEpisodes)
            put("download", download)
            put("downloaded", downloaded)
            put("downloads", downloads)
            put("extensions", extensions)
            put("aiWorkspace", aiWorkspace)
            put("themeStudio", themeStudio)
            put("languageManager", languageManager)
            put("coreSettings", coreSettings)
            put("translateTab", translateTab)
            put("assistantTab", assistantTab)
            put("authorTab", authorTab)
            put("providersTab", providersTab)
            put("glossary", glossary)
            put("clearAll", clearAll)
            put("untrustedExtensionTitle", untrustedExtensionTitle)
            put("approveAndInstall", approveAndInstall)
            put("cancel", cancel)
            put("save", save)
            put("testConnection", testConnection)
            put("themeModeLabel", themeModeLabel)
            put("amoledBlack", amoledBlack)
            put("lightMode", lightMode)
            put("darkMode", darkMode)
            put("systemDefault", systemDefault)
            put("floatingAiOrb", floatingAiOrb)
            put("readerPreferences", readerPreferences)
            put("noticesAndLicenses", noticesAndLicenses)
        }.toString(2)
    }

    companion object {
        val English = AkariStrings()

        val Bengali = AkariStrings(
            appName = "আকারি (AKARI)",
            navLibrary = "লাইব্রেরি",
            navUpdates = "আপডেট",
            navHistory = "ইতিহাস",
            navBrowse = "ব্রাউজ",
            navMore = "আরও",
            all = "সব",
            manga = "মাঙ্গা",
            novels = "উপন্যাস",
            anime = "অ্যানিমে",
            searchHint = "শিরোনাম, লেখক বা সোর্স খুঁজুন…",
            importLocal = "ফাইল ইম্পোর্ট",
            emptyLibraryTitle = "আপনার পাঠাগার এখনো খালি",
            emptyLibraryBody = "ব্রাউজ থেকে মাঙ্গা, উপন্যাস ও অ্যানিমে খুঁজুন অথবা ডিভাইস থেকে CBZ, EPUB, TXT বা ভিডিও ফাইল ইম্পোর্ট করুন।",
            browseSources = "ক্যাটালগ দেখুন",
            addToLibrary = "লাইব্রেরিতে যোগ করুন",
            inLibrary = "লাইব্রেরিতে আছে",
            chaptersAndEpisodes = "অধ্যায় ও পর্ব",
            download = "ডাউনলোড",
            downloaded = "ডাউনলোড সম্পন্ন",
            downloads = "ডাউনলোডসমূহ",
            extensions = "এক্সটেনশন ইকোসিস্টেম",
            aiWorkspace = "আকারি এআই ওয়ার্কস্পেস",
            themeStudio = "থিম ও কালার স্টুডিও",
            languageManager = "ভাষা ও লোকালাইজেশন",
            coreSettings = "মূল সেটিংস",
            translateTab = "অনুবাদ",
            assistantTab = "সহকারী",
            authorTab = "তৈরি",
            providersTab = "প্রোভাইডার",
            glossary = "শব্দকোষ",
            clearAll = "সব মুছুন",
            untrustedExtensionTitle = "এক্সটেনশন অনুমতি পর্যালোচনা",
            approveAndInstall = "অনুমোদন ও ইনস্টল",
            cancel = "বাতিল",
            save = "সংরক্ষণ",
            testConnection = "সংযোগ পরীক্ষা",
            themeModeLabel = "থিম মোড",
            amoledBlack = "পিওর অ্যামোলেড ব্ল্যাক",
            lightMode = "লাইট",
            darkMode = "ডার্ক",
            systemDefault = "সিস্টেম ডিফল্ট",
            floatingAiOrb = "ভাসমান আকারি এআই বাটন",
            readerPreferences = "রিডার সেটিংস",
            noticesAndLicenses = "লাইসেন্স ও কৃতজ্ঞতা"
        )

        val Japanese = AkariStrings(
            appName = "あかり (AKARI)",
            navLibrary = "ライブラリ",
            navUpdates = "更新",
            navHistory = "履歴",
            navBrowse = "探す",
            navMore = "その他",
            all = "すべて",
            manga = "マンガ",
            novels = "小説",
            anime = "アニメ",
            searchHint = "作品名・著者・ソースを検索…",
            importLocal = "ファイル読込",
            emptyLibraryTitle = "ライブラリは空です",
            emptyLibraryBody = "「探す」からマンガ・小説・アニメを見つけるか、端末からCBZ・EPUB・TXT・動画を読み込みます。",
            browseSources = "カタログを見る",
            addToLibrary = "ライブラリに追加",
            inLibrary = "追加済み",
            chaptersAndEpisodes = "チャプター・エピソード",
            download = "ダウンロード",
            downloaded = "保存済み",
            downloads = "ダウンロード",
            extensions = "拡張エコシステム",
            aiWorkspace = "AKARI AI ワークスペース",
            themeStudio = "テーマ・カラー設定",
            languageManager = "言語・ローカライズ",
            coreSettings = "基本設定",
            translateTab = "翻訳",
            assistantTab = "アシスタント",
            authorTab = "作成",
            providersTab = "プロバイダー",
            glossary = "用語集",
            clearAll = "すべて消去",
            untrustedExtensionTitle = "拡張機能の権限確認",
            approveAndInstall = "許可してインストール",
            cancel = "キャンセル",
            save = "保存",
            testConnection = "接続テスト",
            themeModeLabel = "テーマモード",
            amoledBlack = "純黒 AMOLED",
            lightMode = "ライト",
            darkMode = "ダーク",
            systemDefault = "システム設定",
            floatingAiOrb = "フローティング AI ボタン",
            readerPreferences = "リーダー設定",
            noticesAndLicenses = "ライセンス・謝辞"
        )

        fun resolve(code: String, customPacksJson: Map<String, String>): AkariStrings {
            val base = when (code) {
                "bn" -> Bengali
                "ja" -> Japanese
                else -> English
            }
            val rawOverride = customPacksJson[code] ?: return base
            return runCatching {
                val j = JSONObject(rawOverride)
                base.copy(
                    appName = j.optString("appName", base.appName),
                    navLibrary = j.optString("navLibrary", base.navLibrary),
                    navUpdates = j.optString("navUpdates", base.navUpdates),
                    navHistory = j.optString("navHistory", base.navHistory),
                    navBrowse = j.optString("navBrowse", base.navBrowse),
                    navMore = j.optString("navMore", base.navMore),
                    all = j.optString("all", base.all),
                    manga = j.optString("manga", base.manga),
                    novels = j.optString("novels", base.novels),
                    anime = j.optString("anime", base.anime),
                    searchHint = j.optString("searchHint", base.searchHint),
                    importLocal = j.optString("importLocal", base.importLocal),
                    emptyLibraryTitle = j.optString("emptyLibraryTitle", base.emptyLibraryTitle),
                    emptyLibraryBody = j.optString("emptyLibraryBody", base.emptyLibraryBody),
                    browseSources = j.optString("browseSources", base.browseSources),
                    addToLibrary = j.optString("addToLibrary", base.addToLibrary),
                    inLibrary = j.optString("inLibrary", base.inLibrary),
                    chaptersAndEpisodes = j.optString("chaptersAndEpisodes", base.chaptersAndEpisodes),
                    download = j.optString("download", base.download),
                    downloaded = j.optString("downloaded", base.downloaded),
                    downloads = j.optString("downloads", base.downloads),
                    extensions = j.optString("extensions", base.extensions),
                    aiWorkspace = j.optString("aiWorkspace", base.aiWorkspace),
                    themeStudio = j.optString("themeStudio", base.themeStudio),
                    languageManager = j.optString("languageManager", base.languageManager),
                    coreSettings = j.optString("coreSettings", base.coreSettings),
                    translateTab = j.optString("translateTab", base.translateTab),
                    assistantTab = j.optString("assistantTab", base.assistantTab),
                    authorTab = j.optString("authorTab", base.authorTab),
                    providersTab = j.optString("providersTab", base.providersTab),
                    glossary = j.optString("glossary", base.glossary),
                    clearAll = j.optString("clearAll", base.clearAll),
                    untrustedExtensionTitle = j.optString("untrustedExtensionTitle", base.untrustedExtensionTitle),
                    approveAndInstall = j.optString("approveAndInstall", base.approveAndInstall),
                    cancel = j.optString("cancel", base.cancel),
                    save = j.optString("save", base.save),
                    testConnection = j.optString("testConnection", base.testConnection),
                    themeModeLabel = j.optString("themeModeLabel", base.themeModeLabel),
                    amoledBlack = j.optString("amoledBlack", base.amoledBlack),
                    lightMode = j.optString("lightMode", base.lightMode),
                    darkMode = j.optString("darkMode", base.darkMode),
                    systemDefault = j.optString("systemDefault", base.systemDefault),
                    floatingAiOrb = j.optString("floatingAiOrb", base.floatingAiOrb),
                    readerPreferences = j.optString("readerPreferences", base.readerPreferences),
                    noticesAndLicenses = j.optString("noticesAndLicenses", base.noticesAndLicenses)
                )
            }.getOrDefault(base)
        }
    }
}

val LocalAkariStrings = compositionLocalOf { AkariStrings.English }
