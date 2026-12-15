package modelo.filtro;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.jbs.Identificado;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FiltroAccesoTest {
    @Test
    void redirectsWhenSessionHasNoIdentifiedUser() throws Exception {
        AtomicReference<String> redirect = new AtomicReference<>();
        AtomicBoolean chainInvoked = new AtomicBoolean();

        new FiltroAcceso().doFilter(
                request(session(null)),
                response(redirect),
                chain(chainInvoked));

        assertEquals("../index.xhtml", redirect.get());
        assertFalse(chainInvoked.get());
    }

    @Test
    void continuesWhenSessionHasIdentifiedUser() throws Exception {
        AtomicReference<String> redirect = new AtomicReference<>();
        AtomicBoolean chainInvoked = new AtomicBoolean();

        new FiltroAcceso().doFilter(
                request(session(new Identificado())),
                response(redirect),
                chain(chainInvoked));

        assertNull(redirect.get());
        assertTrue(chainInvoked.get());
    }

    private static HttpSession session(Object identified) {
        return proxy(HttpSession.class, (instance, method, args) -> {
            if (method.getName().equals("getAttribute")) {
                return args[0].equals("oIdentificado") ? identified : null;
            }
            throw new UnsupportedOperationException(method.getName());
        });
    }

    private static HttpServletRequest request(HttpSession session) {
        return proxy(HttpServletRequest.class, (instance, method, args) -> {
            if (method.getName().equals("getSession")) {
                return session;
            }
            throw new UnsupportedOperationException(method.getName());
        });
    }

    private static HttpServletResponse response(AtomicReference<String> redirect) {
        return proxy(HttpServletResponse.class, (instance, method, args) -> {
            if (method.getName().equals("sendRedirect")) {
                redirect.set((String) args[0]);
                return null;
            }
            throw new UnsupportedOperationException(method.getName());
        });
    }

    private static FilterChain chain(AtomicBoolean invoked) {
        return (request, response) -> invoked.set(true);
    }

    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { type }, handler));
    }
}
