package com.offerdesk.offer_desk.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.offerdesk.offer_desk.auth.security.RestAccessDeniedHandler;
import com.offerdesk.offer_desk.auth.security.RestAuthenticationEntryPoint;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

class RestSecurityHandlersTest {

    @Test
    void entryPointWritesUnauthorizedJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new RestAuthenticationEntryPoint()
                .commence(
                        new MockHttpServletRequest(),
                        response,
                        new BadCredentialsException("bad credentials"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
        assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("no-store");
        assertThat(response.getContentAsString())
                .contains("\"status\":401")
                .contains("Authentication is required");
    }

    @Test
    void accessDeniedHandlerWritesForbiddenJson() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        new RestAccessDeniedHandler()
                .handle(
                        new MockHttpServletRequest(),
                        response,
                        new AccessDeniedException("denied"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
        assertThat(response.getHeader(HttpHeaders.CACHE_CONTROL)).isEqualTo("no-store");
        assertThat(response.getContentAsString())
                .contains("\"status\":403")
                .contains("You do not have permission");
    }
}
