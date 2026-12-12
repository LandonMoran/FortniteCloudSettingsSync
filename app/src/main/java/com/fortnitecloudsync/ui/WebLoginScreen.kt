package com.fortnitecloudsync.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.fortnitecloudsync.data.AppBackend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONTokener

// Reads the finished page as text and as source. Epic's reply can arrive either way:
// plain text, JSON inside <pre>, or JSON the browser has formatted.
private const val JS_READ_PAGE = "(function(){" +
    "var t=(document.body&&document.body.innerText)||'';" +
    "var s=(document.documentElement&&document.documentElement.outerHTML)||'';" +
    "return JSON.stringify({t:t,s:s});})();"

/**
 * In-app Epic Games sign-in, following FA11y's flow.
 *
 * The browser starts on Epic's own sign-in page. Once the user is signed in, the app asks
 * Epic's redirect page for the authorization code. Epic only fills that code in when the
 * browser is signed in to Fortnite's own sign-in; when it is not, the app goes back to the
 * sign-in page and says so.
 *
 * All of the page reading is done by the `epic-auth` module (`EpicSigninBackend.readPage`,
 * which is FA11y's code), so this screen only loads URLs and passes page text along. The code
 * is never written to the log.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebLoginScreen(
    onCodeCaptured: (String) -> Unit,
    onCancel: () -> Unit,
    onLog: (String) -> Unit = {},
    /** Why the code exchange failed, when it did. */
    signInError: String? = null,
    onRetry: () -> Unit = {}
) {
    var loading by remember { mutableStateOf(true) }
    var captured by remember { mutableStateOf(false) }
    var finishing by remember { mutableStateOf(false) }
    var banner by remember { mutableStateOf<String?>(null) }
    var showRetry by remember { mutableStateOf(false) }
    var loginUrl by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler(onBack = onCancel)

    val webView = remember {
        CookieManager.getInstance().setAcceptCookie(true)
        WebView(context).apply {
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            // Present as a normal mobile Chrome browser (not an "; wv" WebView) so
            // Epic serves its standard mobile login page.
            settings.userAgentString =
                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/120.0.0.0 Mobile Safari/537.36"
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    loading = true
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    loading = false
                    // Only the page path goes to the log: a sign-in URL can carry a code.
                    onLog("Epic page loaded: ${pagePath(url)}")
                    if (captured) return
                    // Epic's redirect page is the one that hands over the code.
                    val codePage = (url ?: "").contains("/id/api/redirect")
                    // Epic fills its answer in after the page load, and a slow answer
                    // arrives late, so every page is read again a few times before the
                    // URL alone is used.
                    val maxReads = if (codePage) 4 else 3
                    var reads = 0
                    // The next read of this page. It is held in a variable because the
                    // reader and the answer handler call each other.
                    var read: () -> Unit = {}

                    // Give one page to the reader and carry out what it says. A page the
                    // browser cannot hand back is read as empty text, which is exactly
                    // what Python is given then, and the URL alone still decides what to
                    // do with the account page and Fortnite's own sign-in page.
                    fun ask(text: String, source: String) {
                        scope.launch {
                            val step = try {
                                withContext(Dispatchers.IO) {
                                    AppBackend.readSignInPage(url ?: "", text, source)
                                }
                            } catch (e: Exception) {
                                onLog("The sign-in reader failed: ${e.message ?: "unknown reason"}")
                                banner = "The sign-in reader failed. Sign in again."
                                showRetry = true
                                return@launch
                            }
                            when (step.action) {
                                "code" -> {
                                    val code = step.code
                                    if (!captured && !code.isNullOrBlank()) {
                                        captured = true
                                        finishing = true
                                        banner = "Signing in to Epic. Wait for the app."
                                        showRetry = false
                                        onLog("Epic sent the sign-in code.")
                                        onCodeCaptured(code)
                                    }
                                }
                                "load" -> {
                                    if (step.message != null) {
                                        banner = step.message
                                        onLog("Epic's page had no code yet.")
                                    }
                                    step.url?.let { next ->
                                        onLog("Following Epic's next page.")
                                        view.loadUrl(next)
                                    }
                                }
                                "stop" -> {
                                    banner = step.message
                                    showRetry = true
                                    onLog("Epic did not sign this browser in to Fortnite. Sign in again.")
                                }
                                else -> {
                                    // Still working on the code page: read it again, then
                                    // say what is happening so the screen is not frozen.
                                    if (codePage && reads < maxReads) {
                                        onLog("Epic's page had no code yet. Try $reads of $maxReads.")
                                        view.postDelayed({ if (!captured) read() }, 1500)
                                    } else if (banner == null) {
                                        banner = "Finish signing in on Epic's page. " +
                                            "The app carries on by itself."
                                    }
                                }
                            }
                        }
                    }

                    read = {
                        reads += 1
                        view.evaluateJavascript(JS_READ_PAGE) { raw ->
                            val value = runCatching { JSONTokener(raw).nextValue() as? String }
                                .getOrNull()
                            val page = value?.let { runCatching { JSONObject(it) }.getOrNull() }
                            if (page == null) {
                                onLog("Epic's page could not be read. Try $reads of $maxReads.")
                                if (reads < maxReads) {
                                    view.postDelayed({ if (!captured) read() }, 1500)
                                    return@evaluateJavascript
                                }
                                if (codePage) {
                                    // Without the answer there is no code to read, so he
                                    // starts over instead of waiting on a silent page.
                                    banner = "Epic's answer could not be read. " +
                                        "Sign in again to get a new code."
                                    showRetry = true
                                } else {
                                    ask("", "")
                                }
                                return@evaluateJavascript
                            }
                            ask(page.optString("t", ""), page.optString("s", ""))
                        }
                    }
                    // Epic's redirect page fills its answer in after the page load, so
                    // give it a moment before reading, or a fresh code is missed.
                    if (codePage) {
                        view.postDelayed({ if (!captured) read() }, 1200)
                    } else {
                        read()
                    }
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        onLog("Epic's page did not load: ${error?.description ?: "unknown reason"}")
                    }
                }
            }
        }
    }

    // The code is traded for a token outside this screen: when that fails, say why here
    // instead of leaving "Signing in to Epic" on the screen. Only an answer to a code this
    // screen handed over counts: an older sentence, such as one from a launch that never
    // had a session, must not stop the page reader, or the browser would sit on Epic's
    // account page and the code would never be asked for.
    LaunchedEffect(signInError) {
        if (signInError != null && finishing) {
            captured = true
            finishing = false
            showRetry = true
            banner = signInError
        }
    }

    LaunchedEffect(Unit) {
        onLog("Sign-in opened. Epic's page is loading.")
        val urls = try {
            withContext(Dispatchers.IO) { AppBackend.signInStart() }
        } catch (e: Exception) {
            onLog("The sign-in reader failed: ${e.message ?: "unknown reason"}")
            banner = "The app could not start the sign-in reader. Reinstall the app."
            showRetry = true
            return@LaunchedEffect
        }
        loginUrl = urls.loginUrl
        webView.loadUrl(urls.loginUrl)
    }

    DisposableEffect(Unit) {
        onDispose { webView.destroy() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sign in to Epic") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel sign-in and go back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Text(
                text = "Epic's own sign-in page. It signs in your Epic account.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
            banner?.let { message ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { liveRegion = LiveRegionMode.Assertive }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        if (showRetry || finishing) {
                            TextButton(onClick = {
                                banner = null
                                showRetry = false
                                finishing = false
                                captured = false
                                onRetry()
                                scope.launch {
                                    runCatching {
                                        withContext(Dispatchers.IO) { AppBackend.resetSignIn() }
                                    }
                                    if (loginUrl.isNotBlank()) webView.loadUrl(loginUrl)
                                }
                            }) { Text("Sign in again") }
                        }
                    }
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { webView }
                )
                if (loading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** Where a URL points, for the log: scheme and host and path, never the query. */
private fun pagePath(url: String?): String {
    if (url.isNullOrBlank()) return "?"
    val withoutScheme = url.substringAfter("://", url)
    return withoutScheme.substringBefore('?').substringBefore('#').take(72).ifEmpty { "?" }
}
