package com.zfdang.zsmth_android;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WebviewLoginClientTest {

    @Test
    public void usesDesktopNForumLoginUrlForSharedCookies() {
        assertEquals("https://www.newsmth.net/nForum/index", WebviewLoginClient.LOGIN_URL);
        assertEquals("https://www.newsmth.net/nForum/index", WebviewLoginActivity.LOGIN_URL);
    }

    @Test
    public void recognizesLoginPageUrls() {
        assertTrue(WebviewLoginClient.isLoginPageUrl("https://www.newsmth.net/nForum/index"));
        assertTrue(WebviewLoginClient.isLoginPageUrl("https://www.newsmth.net/"));
        assertTrue(WebviewLoginClient.isLoginPageUrl("https://m.newsmth.net/user/login"));
        assertTrue(WebviewLoginClient.isLoginPageUrl("https://m.newsmth.net/user/login/"));

        assertFalse(WebviewLoginClient.isLoginPageUrl("https://www.newsmth.net/nForum/#!mainpage"));
        assertFalse(WebviewLoginClient.isLoginPageUrl("https://www.newsmth.net/nForum/mainpage"));
        assertFalse(WebviewLoginClient.isLoginPageUrl("https://m.newsmth.net/index"));
        assertFalse(WebviewLoginClient.isLoginPageUrl("https://m.newsmth.net/user/logout"));
        assertFalse(WebviewLoginClient.isLoginPageUrl("https://evil.example/nForum/index"));
        assertFalse(WebviewLoginClient.isLoginPageUrl(null));
        assertFalse(WebviewLoginClient.isLoginPageUrl("not a url"));
    }

    @Test
    public void recognizesMobileLogoutPageUrls() {
        assertTrue(WebviewLoginClient.isLogoutPageUrl("https://m.newsmth.net/user/logout"));
        assertTrue(WebviewLoginClient.isLogoutPageUrl("https://m.newsmth.net/user/logout/"));

        assertFalse(WebviewLoginClient.isLogoutPageUrl("https://m.newsmth.net/user/login"));
        assertFalse(WebviewLoginClient.isLogoutPageUrl("https://www.newsmth.net/nForum/index"));
        assertFalse(WebviewLoginClient.isLogoutPageUrl(null));
    }

    @Test
    public void recognizesPostLoginRedirectUrls() {
        assertTrue(WebviewLoginClient.isLoginSuccessUrl("https://www.newsmth.net/nForum/#!mainpage"));
        assertTrue(WebviewLoginClient.isLoginSuccessUrl("https://www.newsmth.net/nForum/"));
        assertTrue(WebviewLoginClient.isLoginSuccessUrl("https://www.newsmth.net/nForum/mainpage"));
        assertTrue(WebviewLoginClient.isLoginSuccessUrl("https://m.newsmth.net/index"));
        assertTrue(WebviewLoginClient.isLoginSuccessUrl("https://m.newsmth.net/index?m=0108"));

        assertFalse(WebviewLoginClient.isLoginSuccessUrl("https://www.newsmth.net/nForum/index"));
        assertFalse(WebviewLoginClient.isLoginSuccessUrl("https://www.newsmth.net/"));
        assertFalse(WebviewLoginClient.isLoginSuccessUrl("https://m.newsmth.net/user/login"));
        assertFalse(WebviewLoginClient.isLoginSuccessUrl("https://m.newsmth.net/user/logout"));
        assertFalse(WebviewLoginClient.isLoginSuccessUrl("https://evil.example/nForum/#!mainpage"));
        assertFalse(WebviewLoginClient.isLoginSuccessUrl(null));
    }

    @Test
    public void buildsSafeAutofillScriptForDesktopAndMobileLogin() {
        String script = WebviewLoginClient.buildAutofillScript("alice", "p'a\"ss\\word\n<ok>");

        assertTrue(script.contains("getElementById('id')"));
        assertTrue(script.contains("getElementById('pwd')"));
        assertTrue(script.contains("mobile-user"));
        assertTrue(script.contains("mobile-password"));
        assertTrue(script.contains("CookieDate"));
        assertTrue(script.contains("new Event('input'"));
        assertTrue(script.contains("\"alice\""));
        assertTrue(script.contains("\"p\\'a\\\"ss\\\\word\\n\\u003cok\\u003e\""));
        assertFalse(script.contains("TencentCaptcha"));
    }

    @Test
    public void escapesNullStringsSafely() {
        assertEquals("\"\"", WebviewLoginClient.escapeJsString(null));
    }
}
