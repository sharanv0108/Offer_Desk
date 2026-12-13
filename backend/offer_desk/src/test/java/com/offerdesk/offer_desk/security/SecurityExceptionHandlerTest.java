package com.offerdesk.offer_desk.security;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.servlet.HandlerExceptionResolver;

class SecurityExceptionHandlerTest {

    private final HandlerExceptionResolver resolver = mock(HandlerExceptionResolver.class);
    private final SecurityExceptionHandler handler = new SecurityExceptionHandler(resolver);

    @Test
    void authenticationFailuresAreHandedToTheGlobalExceptionHandler() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        BadCredentialsException exception = new BadCredentialsException("bad credentials");

        handler.commence(request, response, exception);

        verify(resolver).resolveException(request, response, null, exception);
    }

    @Test
    void accessDeniedIsHandedToTheGlobalExceptionHandler() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        AccessDeniedException exception = new AccessDeniedException("denied");

        handler.handle(request, response, exception);

        verify(resolver).resolveException(request, response, null, exception);
    }
}
