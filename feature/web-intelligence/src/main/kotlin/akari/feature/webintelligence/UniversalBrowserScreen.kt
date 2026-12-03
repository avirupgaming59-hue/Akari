package akari.feature.webintelligence

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.util.Log
import android.view.ViewGroup
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import akari.core.common.UrlValidationResult
import akari.core.designsystem.AkariCompactButton
import akari.core.designsystem.AkariCompactOutlinedButton
import akari.core.designsystem.AkariCompactTonalButton
import akari.core.designsystem.AkariCompactUi
import akari.core.designsystem.AkariStatusPill
import akari.core.designsystem.SquareShape
import akari.feature.aicore.AIExecutionEngine
import akari.feature.aicore.AIRequest
import akari.feature.aicore.AIStreamEvent
import akari.feature.aicore.AITaskType
import kotlinx.coroutines.launch
import org.json.JSONTokener
import java.util.concurrent.atomic.AtomicBoolean

private const val TAG = "AkariBrowser"
private const val MAX_SILENT_RECOVERIES = 2
private const val SAFE_FALLBACK_URL = "https://example.org"

fun destroyWebViewSafely(webView: WebView?) {
    if (webView == null) return
    runCatching {
        webView.stopLoading()
        webView.webChromeClient = null
        webView.webViewClient = object : WebViewClient() {
            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?,
            ): Boolean = true
        }
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    }.onFailure {
        Log.w(TAG, "WebView cleanup warning: ${it.message}")
    }
}

class AkariBrowserWebViewClient(
    private val analyzer: WebIntelligenceAnalyzer,
    private val onUrlUpdated: (String) -> Unit,
    private val onLoadingChanged: (Boolean) -> Unit,
    private val onCanGoBackChanged: (Boolean) -> Unit,
    private val onPageError: (String?) -> Unit,
    private val onRendererGone: (didCrash: Boolean) -> Unit,
) : WebViewClient() {

    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?,
    ): Boolean {
        val next = request?.url?.toString().orEmpty()
        if (next == "about:blank") return false
        return when (val check = analyzer.validateTargetUrl(next)) {
            is UrlValidationResult.Valid -> false
            is UrlValidationResult.Rejected -> {
                onPageError(check.reason)
                true
            }
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        onLoadingChanged(true)
        onPageError(null)
        if (!url.isNullOrBlank() && url != "about:blank") {
            onUrlUpdated(url)
        }
        onCanGoBackChanged(view?.canGoBack() == true)
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        onLoadingChanged(false)
        onCanGoBackChanged(view?.canGoBack() == true)
    }

    override fun onReceivedError(
        view: WebView?,
        request: WebResourceRequest?,
        error: WebResourceError?,
    ) {
        if (request?.isForMainFrame == true) {
            onLoadingChanged(false)
            val desc = error?.description?.toString()?.takeIf { it.isNotBlank() } ?: "Page failed to load"
            onPageError("Load error: $desc")
        }
    }

    override fun onRenderProcessGone(
        view: WebView?,
        detail: RenderProcessGoneDetail?,
    ): Boolean {
        val didCrash = detail?.didCrash() ?: true
        if (didCrash) {
            Log.e(TAG, "WebView renderer process crashed; isolating and destroying dead WebView.")
        } else {
            Log.w(TAG, "System reclaimed WebView renderer process; preparing clean recovery.")
        }
        destroyWebViewSafely(view)
        onLoadingChanged(false)
        onCanGoBackChanged(false)
        onRendererGone(didCrash)
        // Always return true so Chromium does not terminate the host AKARI process.
        return true
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalBrowserScreen(
    analyzer: WebIntelligenceAnalyzer,
    aiEngine: AIExecutionEngine,
    initialUrl: String = "https://en.wikipedia.org/wiki/Manga",
    onNavigateBack: () -> Unit,
    onSendToExtensionBuilder: (url: String, selectorsSummary: String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    var urlInput by remember { mutableStateOf(initialUrl) }
    var activeUrl by remember { mutableStateOf(initialUrl) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var webViewGeneration by remember { mutableIntStateOf(0) }
    var rendererTerminated by remember { mutableStateOf(false) }
    var rendererDidCrash by remember { mutableStateOf(false) }
    var silentRecoveryCount by remember { mutableIntStateOf(0) }
    var pendingRecovery by remember { mutableStateOf(false) }

    var report by remember { mutableStateOf<WebStructureReport?>(null) }
    var showReaderSheet by remember { mutableStateOf(false) }
    var aiSummary by remember { mutableStateOf<String?>(null) }

    BackHandler(enabled = canGoBack && !rendererTerminated) {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            canGoBack = false
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webViewRef?.onPause()
                Lifecycle.Event.ON_RESUME -> {
                    webViewRef?.onResume()
                    if (pendingRecovery) {
                        pendingRecovery = false
                        rendererTerminated = false
                        webViewGeneration++
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun navigateTo(raw: String) {
        when (val check = analyzer.validateTargetUrl(raw)) {
            is UrlValidationResult.Valid -> {
                validationError = null
                activeUrl = check.normalizedUrl
                urlInput = check.normalizedUrl
                if (rendererTerminated) {
                    rendererTerminated = false
                    webViewGeneration++
                } else {
                    webViewRef?.loadUrl(check.normalizedUrl)
                }
            }
            is UrlValidationResult.Rejected -> {
                validationError = check.reason
            }
        }
    }

    fun recoverWebView(targetUrl: String, resetCounters: Boolean = false) {
        if (resetCounters) {
            silentRecoveryCount = 0
        }
        validationError = null
        activeUrl = targetUrl
        urlInput = targetUrl
        rendererTerminated = false
        pendingRecovery = false
        webViewGeneration++
    }

    fun inspectLiveDom() {
        val wv = webViewRef ?: return
        if (rendererTerminated) return
        wv.evaluateJavascript("(function(){return document.documentElement.outerHTML;})();") { rawJson ->
            val html = runCatching { JSONTokener(rawJson).nextValue()?.toString() }.getOrNull().orEmpty()
            if (html.isNotBlank()) {
                val analyzed = analyzer.analyzeHtml(wv.url ?: activeUrl, html)
                report = analyzed
                showReaderSheet = true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                expandedHeight = AkariCompactUi.TopBarHeight,
                title = { Text("Universal Browser & Web Intelligence", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.size(40.dp).testTag("browser_back_btn")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(19.dp))
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (rendererTerminated) {
                                recoverWebView(activeUrl, resetCounters = true)
                            } else {
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.size(38.dp),
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(18.dp))
                    }
                    IconButton(
                        onClick = ::inspectLiveDom,
                        enabled = !rendererTerminated && webViewRef != null,
                        modifier = Modifier.size(38.dp).testTag("inspect_dom_btn"),
                    ) {
                        Icon(Icons.Default.Analytics, contentDescription = "Inspect DOM", modifier = Modifier.size(18.dp))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    singleLine = true,
                    label = { Text("HTTPS URL") },
                    textStyle = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                AkariCompactButton(onClick = { navigateTo(urlInput) }, modifier = Modifier.testTag("browser_go_btn")) {
                    Text("Go", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (validationError != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = validationError.orEmpty(),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }

            if (isLoading && !rendererTerminated) {
                LinearProgressIndicator(
                    progress = { (loadProgress.coerceIn(5, 100)) / 100f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AkariStatusPill(label = "HTTPS + SSRF Guard", icon = Icons.Default.Shield)
                AkariCompactTonalButton(
                    onClick = ::inspectLiveDom,
                    enabled = !rendererTerminated && webViewRef != null,
                ) {
                    Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                    Text(" Smart Reader / DOM", style = MaterialTheme.typography.labelMedium)
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (rendererTerminated) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("browser_renderer_recovery_card"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = "Renderer interrupted",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (rendererDidCrash) {
                                            "Browser Renderer Interrupted"
                                        } else {
                                            "Browser Renderer Reclaimed"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                                Text(
                                    text = "Chromium's web renderer process stopped unexpectedly while handling this page. AKARI isolated the fault so your library and session remain safe.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AkariCompactButton(
                                        onClick = { recoverWebView(activeUrl, resetCounters = true) },
                                        modifier = Modifier.testTag("browser_recover_reload_btn"),
                                    ) {
                                        Text("Recover & Reload", style = MaterialTheme.typography.labelMedium)
                                    }
                                    AkariCompactOutlinedButton(
                                        onClick = { recoverWebView(SAFE_FALLBACK_URL, resetCounters = true) },
                                        modifier = Modifier.testTag("browser_recover_safe_btn"),
                                    ) {
                                        Text("Open Safe Page", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    key(webViewGeneration) {
                        val cleanedUp = remember(webViewGeneration) { AtomicBoolean(false) }
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                @SuppressLint("SetJavaScriptEnabled")
                                val wv = WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.allowFileAccess = false
                                    settings.allowContentAccess = false
                                    settings.useWideViewPort = true
                                    settings.loadWithOverviewMode = true
                                    settings.builtInZoomControls = true
                                    settings.displayZoomControls = false
                                    settings.safeBrowsingEnabled = true
                                    setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_BOUND, true)
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                            loadProgress = newProgress
                                        }
                                    }
                                    webViewClient = AkariBrowserWebViewClient(
                                        analyzer = analyzer,
                                        onUrlUpdated = { urlInput = it },
                                        onLoadingChanged = { isLoading = it },
                                        onCanGoBackChanged = { canGoBack = it },
                                        onPageError = { validationError = it },
                                        onRendererGone = { didCrash ->
                                            if (cleanedUp.compareAndSet(false, true)) {
                                                webViewRef = null
                                            }
                                            rendererDidCrash = didCrash
                                            if (!didCrash && silentRecoveryCount < MAX_SILENT_RECOVERIES) {
                                                silentRecoveryCount++
                                                if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                                                    rendererTerminated = false
                                                    webViewGeneration++
                                                } else {
                                                    pendingRecovery = true
                                                    rendererTerminated = true
                                                }
                                            } else {
                                                rendererTerminated = true
                                            }
                                        },
                                    )
                                    when (analyzer.validateTargetUrl(activeUrl)) {
                                        is UrlValidationResult.Valid -> loadUrl(activeUrl)
                                        is UrlValidationResult.Rejected -> loadUrl(SAFE_FALLBACK_URL)
                                    }
                                }
                                webViewRef = wv
                                wv
                            },
                            onRelease = { wv ->
                                if (cleanedUp.compareAndSet(false, true)) {
                                    destroyWebViewSafely(wv)
                                }
                                if (webViewRef === wv) {
                                    webViewRef = null
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showReaderSheet && report != null) {
        val r = report!!
        ModalBottomSheet(onDismissRequest = { showReaderSheet = false }, shape = SquareShape) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AkariStatusPill(label = r.classification.name, icon = Icons.Default.Public)
                    AkariStatusPill(label = "Fingerprint ${r.structureFingerprint}", icon = Icons.Default.Analytics)
                }
                Text(r.title, style = MaterialTheme.typography.titleMedium)
                if (r.boundaryReason != null) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(
                            r.boundaryReason,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(AkariCompactUi.CardPadding),
                        )
                    }
                }
                Text("Robots Policy: ${r.robotsPolicy}", style = MaterialTheme.typography.labelSmall)

                if (r.selectorCandidates.isNotEmpty()) {
                    Text("Detected Selectors", style = MaterialTheme.typography.titleSmall)
                    r.selectorCandidates.forEach { cand ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)) {
                            Column(modifier = Modifier.padding(AkariCompactUi.CardPadding)) {
                                Text("${cand.purpose} (${cand.matchCount} matches)", style = MaterialTheme.typography.titleSmall)
                                Text(cand.cssSelector, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                if (cand.sampleText.isNotBlank()) {
                                    Text(cand.sampleText, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AkariCompactButton(
                        onClick = {
                            val summary = r.selectorCandidates.joinToString("; ") { "${it.purpose}=${it.cssSelector}" }
                            showReaderSheet = false
                            onSendToExtensionBuilder(r.url, summary)
                        },
                    ) {
                        Icon(Icons.Default.Extension, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" Build Extension", style = MaterialTheme.typography.labelMedium)
                    }
                    AkariCompactTonalButton(
                        onClick = {
                            scope.launch {
                                val prompt = "Analyze this page structure for ${r.url}. Title: ${r.title}. Selectors: ${r.selectorCandidates.joinToString { it.cssSelector }}. Text snippet: ${r.extractedReaderText.take(600)}"
                                aiEngine.execute(AIRequest(AITaskType.WEB_ANALYSIS, prompt)).collect { ev ->
                                    when (ev) {
                                        is AIStreamEvent.Chunk -> aiSummary = ev.accumulatedText
                                        is AIStreamEvent.Completed -> aiSummary = ev.finalText
                                        is AIStreamEvent.Failed -> aiSummary = ev.errorMessage
                                    }
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(AkariCompactUi.IconSize))
                        Text(" AI Analyze", style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (!aiSummary.isNullOrBlank()) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Text(aiSummary.orEmpty(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(AkariCompactUi.CardPadding))
                    }
                }

                if (r.extractedReaderText.isNotBlank()) {
                    Text("Smart Reader Mode Extract", style = MaterialTheme.typography.titleSmall)
                    Text(r.extractedReaderText, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
