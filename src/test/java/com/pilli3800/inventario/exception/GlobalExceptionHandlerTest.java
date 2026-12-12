package com.pilli3800.inventario.exception;

import com.pilli3800.inventario.data.dto.response.general.SingleResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void debeMapearBadCredentialsYRuntimeException() {
        HttpServletRequest request = request("/api/login");

        SingleResponse<String> unauthorized = handler.handleBadCredentials(
                new BadCredentialsException("credenciales invalidas"),
                request
        );
        assertEquals(HttpStatus.UNAUTHORIZED.value(), unauthorized.status());
        assertEquals("/api/login", unauthorized.path());
        assertEquals("credenciales invalidas", unauthorized.content());

        SingleResponse<String> conflict = handler.handleRuntimeException(
                new IllegalStateException("conflicto"),
                request
        );
        assertEquals(HttpStatus.CONFLICT.value(), conflict.status());
        assertEquals("conflicto", conflict.content());
    }

    @Test
    void debeMapearValidationExceptionYConstraintViolationException() {
        HttpServletRequest request = request("/api/test");

        SingleResponse<List<String>> validation = handler.handleValidationException(
                new ValidationException(List.of("campo requerido")),
                request
        );
        assertEquals(400, validation.status());
        assertEquals(List.of("campo requerido"), validation.content());

        Path path = mock(Path.class);
        when(path.toString()).thenReturn("usuario.password");
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("debe tener longitud minima");

        SingleResponse<List<String>> constraint = handler.handleConstraintViolationException(
                new ConstraintViolationException(Set.of(violation)),
                request
        );
        assertEquals(List.of("usuario.password: debe tener longitud minima"), constraint.content());
    }

    @Test
    void debeMapearMethodArgumentNotValidException() throws Exception {
        HttpServletRequest request = request("/api/test/validate");
        BindingResult bindingResult = new BeanPropertyBindingResult(new Dummy(), "dummy");
        bindingResult.addError(new FieldError("dummy", "nombre", "obligatorio"));
        bindingResult.addError(new FieldError("dummy", "edad", "invalida"));

        Method method = Dummy.class.getDeclaredMethod("setNombre", String.class);
        MethodParameter methodParameter = new MethodParameter(method, 0);

        SingleResponse<List<String>> response = handler.handleMethodArgumentNotValidException(
                new MethodArgumentNotValidException(methodParameter, bindingResult),
                request
        );

        assertEquals(List.of("nombre: obligatorio", "edad: invalida"), response.content());
    }

    private HttpServletRequest request(String uri) {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRequestURI()).thenReturn(uri);
        return request;
    }

    private static final class Dummy {
        @SuppressWarnings("unused")
        public void setNombre(String nombre) {
        }
    }
}
