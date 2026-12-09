package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.offerdesk.offer_desk.auth.security.RestSecurityHandlers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

class RestSecurityHandlersTest {

    private final RestSecurityHandlers handlers = new RestSecurityHandlers();

    @Test
    void writesUnauthorizedJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        handlers.commence(
                new MockHttpServletRequest(),
                response,
                new BadCredentialsException("bad credentials"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
        assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("no-store");
    }

    @Test
    void writesForbiddenJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        handlers.handle(
                new MockHttpServletRequest(),
                response,
                new AccessDeniedException("denied"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
        assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("no-store");
    }
}
