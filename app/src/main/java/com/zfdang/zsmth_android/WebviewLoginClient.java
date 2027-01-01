package com.zfdang.zsmth_android;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.http.SslError;
import android.os.Build;
import android.util.Log;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.net.URI;

// login chains:
// https://www.newsmth.net/nForum/index
//   ==> POST: https://www.newsmth.net/nForum/user/ajax_login.json (sets www.newsmth.net cookies)
//     ==> location.replace('/nForum/#!mainpage') -> https://www.newsmth.net/nForum/#!mainpage
public class WebviewLoginClient extends WebViewClient {

    public static final String LOGIN_URL = "https://www.newsmth.net/nForum/index";

    private static final String TAG = "WebviewLoginClient";
    private static final String WWW_HOST = "www.newsmth.net";
    private static final String MOBILE_HOST = "m.newsmth.net";
    private final String username;
    private final String password;

    Activity activity;
    private String lastPageUrl;
    private boolean loginCompleted = false;

    public WebviewLoginClient(Activity activity, String username, String password) {
        this.activity = activity;
        this.username = username;
        this.password = password;
    }

    static boolean isLoginPageUrl(String url) {
        URI uri = parseHttpUri(url);
        if (uri == null) {
            return false;
        }
        String host = uri.getHost();
        String path = normalizePath(uri.getPath());
        if (WWW_HOST.equalsIgnoreCase(host)) {
            return "/nForum/index".equals(path) || "/".equals(path);
        }
        if (MOBILE_HOST.equalsIgnoreCase(host)) {
            return "/user/login".equals(path);
        }
        return false;
    }

    static boolean isLogoutPageUrl(String url) {
        URI uri = parseHttpUri(url);
        if (uri == null) {
            return false;
        }
        return MOBILE_HOST.equalsIgnoreCase(uri.getHost()) && "/user/logout".equals(normalizePath(uri.getPath()));
    }

    static boolean isLoginSuccessUrl(String url) {
        URI uri = parseHttpUri(url);
        if (uri == null) {
            return false;
        }
        String host = uri.getHost();
        String path = normalizePath(uri.getPath());
        if (WWW_HOST.equalsIgnoreCase(host)) {
            return "/nForum".equals(path) || "/nForum/mainpage".equals(path);
        }
        if (MOBILE_HOST.equalsIgnoreCase(host)) {
            return "/index".equals(path) || "/".equals(path);
        }
        return false;
    }

    private static URI parseHttpUri(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        try {
            URI uri = URI.create(url.trim());
            String scheme = uri.getScheme();
            String host = uri.getHost();
            if (scheme == null || host == null) {
                return null;
            }
            if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
                return null;
            }
            return uri;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static String normalizePath(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }
        while (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return path;
    }

    static String escapeJsString(String value) {
        StringBuilder sb = new StringBuilder();
        sb.append('"');
        if (value != null) {
            for (int i = 0; i < value.length(); i++) {
                char ch = value.charAt(i);
                switch (ch) {
                    case '\\':
                        sb.append("\\\\");
                        break;
                    case '"':
                        sb.append("\\\"");
                        break;
                    case '\'':
                        sb.append("\\'");
                        break;
                    case '\n':
                        sb.append("\\n");
                        break;
                    case '\r':
                        sb.append("\\r");
                        break;
                    case '\t':
                        sb.append("\\t");
                        break;
                    case '<':
                        sb.append("\\u003c");
                        break;
                    case '>':
                        sb.append("\\u003e");
                        break;
                    case '\u2028':
                        sb.append("\\u2028");
                        break;
                    case '\u2029':
                        sb.append("\\u2029");
                        break;
                    default:
                        if (ch < 0x20) {
                            sb.append(String.format("\\u%04x", (int) ch));
                        } else {
                            sb.append(ch);
                        }
                        break;
                }
            }
        }
        sb.append('"');
        return sb.toString();
    }

    static String buildAutofillScript(String username, String password) {
        return "(function(u, p) {"
                + "function setVal(el, val) {"
                + "  if (!el) return false;"
                + "  var proto = window.HTMLInputElement && window.HTMLInputElement.prototype;"
                + "  var desc = proto && Object.getOwnPropertyDescriptor(proto, 'value');"
                + "  if (desc && desc.set) { desc.set.call(el, val); } else { el.value = val; }"
                + "  el.dispatchEvent(new Event('input', { bubbles: true }));"
                + "  el.dispatchEvent(new Event('change', { bubbles: true }));"
                + "  return true;"
                + "}"
                + "function enhanceDesktopForm() {"
                + "  var form = document.getElementById('f_login');"
                + "  if (!form || form.dataset.zsmthStyled) return;"
                + "  form.dataset.zsmthStyled = '1';"
                + "  var meta = document.querySelector('meta[name=\"viewport\"]');"
                + "  if (!meta && document.head) {"
                + "    meta = document.createElement('meta');"
                + "    meta.name = 'viewport';"
                + "    meta.content = 'width=device-width, initial-scale=1';"
                + "    document.head.appendChild(meta);"
                + "  }"
                + "  var preImg = document.getElementById('preImg');"
                + "  if (preImg) { preImg.style.display = 'none'; }"
                + "  var loginDiv = document.getElementById('login');"
                + "  if (loginDiv) { loginDiv.style.margin = '24px 16px'; loginDiv.style.textAlign = 'left'; }"
                + "  form.style.display = 'flex';"
                + "  form.style.flexDirection = 'column';"
                + "  form.style.gap = '12px';"
                + "  var inputs = form.querySelectorAll('input.input-text, select, input.submit');"
                + "  for (var i = 0; i < inputs.length; i++) {"
                + "    inputs[i].style.width = '100%';"
                + "    inputs[i].style.boxSizing = 'border-box';"
                + "    inputs[i].style.fontSize = '16px';"
                + "    inputs[i].style.height = '44px';"
                + "    inputs[i].style.padding = '8px 12px';"
                + "  }"
                + "  var cookieSel = form.querySelector('select[name=\"CookieDate\"]');"
                + "  if (cookieSel && cookieSel.value === '0') { cookieSel.value = '2'; }"
                + "  var hideIds = ['s-mode', 'b_guest', 'b_reg', 'b_reset'];"
                + "  for (var j = 0; j < hideIds.length; j++) {"
                + "    var hEl = document.getElementById(hideIds[j]);"
                + "    if (hEl) { hEl.style.display = 'none'; }"
                + "  }"
                + "  if (loginDiv && loginDiv.scrollIntoView) { loginDiv.scrollIntoView({ block: 'start' }); }"
                + "}"
                + "function tryFill() {"
                + "  enhanceDesktopForm();"
                + "  var userEl = document.getElementById('id') || document.getElementById('mobile-user') || document.getElementsByName('id')[0];"
                + "  var passEl = document.getElementById('pwd') || document.getElementById('mobile-password') || document.getElementsByName('passwd')[0];"
                + "  if (!userEl || !passEl) return false;"
                + "  if (u && !userEl.dataset.zsmthFilled) { setVal(userEl, u); userEl.dataset.zsmthFilled = '1'; }"
                + "  if (p && !passEl.dataset.zsmthFilled) { setVal(passEl, p); passEl.dataset.zsmthFilled = '1'; }"
                + "  return true;"
                + "}"
                + "if (tryFill()) return;"
                + "var attempts = 0;"
                + "var timer = setInterval(function() {"
                + "  attempts++;"
                + "  if (tryFill() || attempts >= 50) { clearInterval(timer); }"
                + "}, 200);"
                + "})(" + escapeJsString(username) + ", " + escapeJsString(password) + ");";
    }

    private void completeLogin() {
        if (loginCompleted) {
            return;
        }
        loginCompleted = true;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                CookieManager.getInstance().flush();
            }
        } catch (Throwable t) {
            Log.w(TAG, "Failed to flush cookies after login", t);
        }
        Intent resultIntent = new Intent();
        activity.setResult(Activity.RESULT_OK, resultIntent);
        activity.finish();
    }

    private boolean handleNavigationUrl(WebView view, String url) {
        if (isLoginSuccessUrl(url)) {
            if (isLogoutPageUrl(lastPageUrl)) {
                lastPageUrl = LOGIN_URL;
                if (view != null) {
                    view.loadUrl(LOGIN_URL);
                }
                return true;
            }
            completeLogin();
            return true;
        }
        return false;
    }

    private void injectAutofillScript(WebView view) {
        if (view == null) {
            return;
        }
        final String js = buildAutofillScript(this.username, this.password);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            view.evaluateJavascript(js, s -> { });
        } else {
            view.loadUrl("javascript:" + js);
        }
    }

    @Override
    public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && request != null && request.getUrl() != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && !request.isForMainFrame()) {
                return false;
            }
            return handleNavigationUrl(view, request.getUrl().toString());
        }
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean shouldOverrideUrlLoading(WebView view, String url) {
        return handleNavigationUrl(view, url);
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
        if (handleNavigationUrl(view, url)) {
            return;
        }
        if (url != null) {
            lastPageUrl = url;
        }
    }

    @Override
    public void doUpdateVisitedHistory(WebView view, String url, boolean isReload) {
        super.doUpdateVisitedHistory(view, url, isReload);
        if (url != null) {
            lastPageUrl = url;
        }
        if (isLoginPageUrl(url)) {
            injectAutofillScript(view);
        }
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        if (handleNavigationUrl(view, url)) {
            super.onPageFinished(view, url);
            return;
        }
        if (url != null) {
            lastPageUrl = url;
        }
        if (isLoginPageUrl(url)) {
            injectAutofillScript(view);
        }
        super.onPageFinished(view, url);
    }

    @Override
    public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
        super.onReceivedError(view, request, error);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Log.e(TAG, "WebView error: " + error.getDescription() + " for URL: " + request.getUrl());
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
        super.onReceivedError(view, errorCode, description, failingUrl);
        Log.e(TAG, "WebView error: " + description + " (code: " + errorCode + ") for URL: " + failingUrl);
    }

    // Handle SSL errors: some devices / WebView versions may fail TLS handshake for certain cert chains.
    // For better UX, allow proceeding for our known host (m.newsmth.net) while keeping other hosts safe.
    @Override
    public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
        try {
            String host = (error != null && error.getUrl() != null) ? error.getUrl() : null;
            if (host == null && view != null && view.getUrl() != null) {
                host = view.getUrl();
            }
            Log.e(TAG, "onReceivedSslError for host: " + host + ", primaryError=" + (error != null ? error.getPrimaryError() : "null"));
            // Be conservative: only proceed automatically for our own domain to avoid security issues.
            if (host != null && host.contains("newsmth.net")) {
                handler.proceed();
                Log.w(TAG, "Proceeding SSL error for trusted host: " + host);
            } else {
                handler.cancel();
                Log.w(TAG, "Cancelled SSL for host: " + host);
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception in onReceivedSslError", e);
            try {
                handler.cancel();
            } catch (Exception ignored) {}
        }
    }
}
