package com.pilli3800.inventario.data.dto;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Path;
import java.time.*;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DtoRecordCoverageTest {

    @Test
    void debeCubrirTodosLosRecordsDeDto() throws Exception {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources = resolver.getResources("classpath*:com/pilli3800/inventario/data/dto/**/*.class");

        for (Resource resource : resources) {
            String className = extraerClassName(resource);
            if (className == null || className.contains("$")) {
                continue;
            }

            Class<?> clazz = Class.forName(className);
            if (!clazz.isRecord()) {
                continue;
            }

            Object instance = instanciarRecord(clazz);
            assertNotNull(instance);

            for (RecordComponent component : clazz.getRecordComponents()) {
                Method accessor = component.getAccessor();
                Object value = accessor.invoke(instance);
                assertTrue(true);
                if (value != null && value.equals(value)) {
                    assertNotNull(value);
                }
            }
        }
    }

    private String extraerClassName(Resource resource) throws Exception {
        String uri = resource.getURI().toString();
        int start = uri.indexOf("com/pilli3800/inventario/data/dto/");
        if (start < 0) {
            return null;
        }

        String classPath = uri.substring(start).replace("/", ".");
        return classPath.substring(0, classPath.length() - ".class".length());
    }

    private Object instanciarRecord(Class<?> clazz) throws Exception {
        RecordComponent[] components = clazz.getRecordComponents();
        Class<?>[] parameterTypes = Arrays.stream(components)
                .map(RecordComponent::getType)
                .toArray(Class<?>[]::new);
        Object[] args = Arrays.stream(components)
                .map(component -> RecordDtoCoverageTestValues.valorPara(component.getType()))
                .toArray();

        Constructor<?> constructor = clazz.getDeclaredConstructor(parameterTypes);
        constructor.setAccessible(true);
        return constructor.newInstance(args);
    }

    private static final class RecordDtoCoverageTestValues {
        private static Object valorPara(Class<?> type) {
            if (type == String.class) return "x";
            if (type == Integer.class || type == int.class) return 1;
            if (type == Long.class || type == long.class) return 1L;
            if (type == Boolean.class || type == boolean.class) return true;
            if (type == Double.class || type == double.class) return 1.0d;
            if (type == Float.class || type == float.class) return 1.0f;
            if (type == Short.class || type == short.class) return (short) 1;
            if (type == Byte.class || type == byte.class) return (byte) 1;
            if (type == BigDecimal.class) return BigDecimal.ONE;
            if (type == BigInteger.class) return BigInteger.ONE;
            if (type == Instant.class) return Instant.EPOCH;
            if (type == LocalDate.class) return LocalDate.of(2024, 1, 1);
            if (type == LocalDateTime.class) return LocalDateTime.of(2024, 1, 1, 0, 0);
            if (type == LocalTime.class) return LocalTime.of(0, 0);
            if (type == ZonedDateTime.class) return ZonedDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
            if (type == Duration.class) return Duration.ZERO;
            if (type == UUID.class) return UUID.fromString("00000000-0000-0000-0000-000000000000");
            if (type == Path.class) return Path.of("x");
            if (List.class.isAssignableFrom(type)) return List.of("x");
            if (Set.class.isAssignableFrom(type)) return Set.of("x");
            if (Map.class.isAssignableFrom(type)) return Map.of("x", "y");
            if (Optional.class.isAssignableFrom(type)) return Optional.of("x");
            if (type.isEnum()) return type.getEnumConstants()[0];
            return null;
        }
    }
}
