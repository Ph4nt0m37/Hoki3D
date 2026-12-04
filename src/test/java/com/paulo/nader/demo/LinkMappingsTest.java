package com.paulo.nader.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

class LinkMappingsTest {

    private LinkMappings linkMappings;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        linkMappings = new LinkMappings();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
    }

    @Test
    void returnsMainPageAndCreatesUserCookieWhenCookiesAreMissing() {
        when(request.getCookies()).thenReturn(null);

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index.html", view);

        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());

        Cookie cookie = cookieCaptor.getValue();
        assertEquals("userId", cookie.getName());
        assertFalse(cookie.getValue().isEmpty());
        assertTrue(cookie.getSecure());
        assertTrue(cookie.isHttpOnly());
    }

    @Test
    void createsUserCookieWhenRequestHasNoCookies() {
        when(request.getCookies()).thenReturn(new Cookie[0]);

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index.html", view);

        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());
        assertNotNull(cookieCaptor.getValue());
    }

    @Test
    void returnsMainPageForExistingRegularUserCookie() {
        Cookie userCookie = new Cookie("userId", "regular-user");
        when(request.getCookies()).thenReturn(new Cookie[] { userCookie });

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index.html", view);
    }

    @Test
    void returnsAdminPageForExistingAdminUserCookie() {
        Cookie userCookie = new Cookie("userId", "ADMIN-123");
        when(request.getCookies()).thenReturn(new Cookie[] { userCookie });

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index-admin.html", view);
    }

    @Test
    void ignoresUnrelatedCookiesAndCreatesUserCookie() {
        Cookie unrelatedCookie = new Cookie("theme", "dark");
        when(request.getCookies()).thenReturn(new Cookie[] { unrelatedCookie });

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index.html", view);
        verify(response).addCookie(org.mockito.ArgumentMatchers.any(Cookie.class));
    }

    @Test
    void returnsPageForAdminCookieAmongMultipleCookies() {
        Cookie unrelatedCookie = new Cookie("theme", "dark");
        Cookie adminCookie = new Cookie("userId", "ADMIN");
        when(request.getCookies()).thenReturn(
                new Cookie[] { unrelatedCookie, adminCookie });

        String view = linkMappings.getMainPage(request, response);

        assertEquals("index-admin.html", view);
    }

    @Test
    void existingRegularCookieDoesNotCreateAnotherCookie() {
        Cookie userCookie = new Cookie("userId", "regular-user");
        when(request.getCookies()).thenReturn(new Cookie[] { userCookie });

        linkMappings.getMainPage(request, response);

        org.mockito.Mockito.verifyNoInteractions(response);
    }

    @Test
    void existingAdminCookieDoesNotCreateAnotherCookie() {
        Cookie adminCookie = new Cookie("userId", "ADMIN-456");
        when(request.getCookies()).thenReturn(new Cookie[] { adminCookie });

        linkMappings.getMainPage(request, response);

        org.mockito.Mockito.verifyNoInteractions(response);
    }
}
