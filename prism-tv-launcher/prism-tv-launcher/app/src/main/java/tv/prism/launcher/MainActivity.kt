package tv.prism.launcher

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView

    inner class PrismTVBridge {
        @JavascriptInterface
        fun getInstalledApps(): String {
            val arr = JSONArray()
            val seen = mutableSetOf<String>()
            val intents = listOf(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER),
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            )
            for (queryIntent in intents) {
                val resolved = packageManager.queryIntentActivities(queryIntent, PackageManager.MATCH_ALL)
                for (info in resolved) {
                    val pkg = info.activityInfo.packageName
                    if (pkg == packageName || !seen.add(pkg)) continue
                    val label = info.loadLabel(packageManager).toString()
                    val obj = JSONObject()
                    obj.put("packageName", pkg)
                    obj.put("name", label)
                    arr.put(obj)
                }
            }
            return arr.toString()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )

        webView = WebView(this).apply {
            setBackgroundColor(0xFF06070B.toInt())
            isFocusable = true
            isFocusableInTouchMode = true
            addJavascriptInterface(PrismTVBridge(), "PrismTVBridge")
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT
                mediaPlaybackRequiresUserGesture = false
                loadWithOverviewMode = true
                useWideViewPort = true
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url?.toString() ?: return false
                    if (url.startsWith("intent:")) {
                        return try {
                            val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                            val launch = intent.getPackage()?.let {
                                packageManager.getLeanbackLaunchIntentForPackage(it)
                                    ?: packageManager.getLaunchIntentForPackage(it)
                            }
                            if (launch != null) {
                                startActivity(launch)
                            } else {
                                intent.getStringExtra("browser_fallback_url")?.let { fallback ->
                                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallback)))
                                }
                            }
                            true
                        } catch (_: Exception) {
                            true
                        }
                    }
                    return false
                }
            }
            loadUrl(BuildConfig.PRISM_URL)
        }

        setContentView(webView)
        webView.requestFocus()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP,
                KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT,
                KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_ENTER -> {
                    webView.requestFocus()
                }
                KeyEvent.KEYCODE_BACK -> {
                    webView.evaluateJavascript(
                        "window.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));",
                        null
                    )
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
}
