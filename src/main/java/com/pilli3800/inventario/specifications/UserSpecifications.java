package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.UserSearchRequest;
import com.pilli3800.inventario.data.models.user.User;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class UserSpecifications {

    private static final String CAMPO_NOMBRES = "nombres";
    private static final String CAMPO_APELLIDOS = "apellidos";
    private static final String CAMPO_EMAIL = "email";
    private static final String CAMPO_IDENT_USUARIO = "identUsuario";
    private static final String CAMPO_DNI = "dni";
    private static final String CAMPO_ENABLED = "enabled";
    private static final String CAMPO_ROLES = "roles";
    private static final String CAMPO_NOMBRE_ROL = "nombreRol";
    private static final String REPLACE = "replace";

    private UserSpecifications() {
    }

    public static Specification<User> search(UserSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            agregarFiltroTexto(request.nombres(), root.get(CAMPO_NOMBRES), cb, predicates);
            agregarFiltroTexto(request.apellidos(), root.get(CAMPO_APELLIDOS), cb, predicates);
            agregarFiltroIdentUsuario(request.identUsuario(), root.get(CAMPO_IDENT_USUARIO), cb, predicates);

            if (request.email() != null) {
                predicates.add(cb.equal(root.get(CAMPO_EMAIL), request.email()));
            }

            if (request.dni() != null) {
                predicates.add(cb.equal(root.get(CAMPO_DNI), request.dni()));
            }

            if (request.enabled() != null) {
                predicates.add(cb.equal(root.get(CAMPO_ENABLED), request.enabled()));
            }

            if (request.rol() != null && !request.rol().isBlank()) {
                predicates.add(cb.equal(root.join(CAMPO_ROLES).get(CAMPO_NOMBRE_ROL), request.rol()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void agregarFiltroTexto(
            String valor,
            Path<String> campo,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (valor == null || valor.isBlank()) {
            return;
        }

        String normalizado = valor.toLowerCase().replaceAll("\\s+", "");
        predicates.add(
                cb.like(
                        cb.function(
                                REPLACE,
                                String.class,
                                cb.lower(campo),
                                cb.literal(" "),
                                cb.literal("")
                        ),
                        "%" + normalizado + "%"
                )
        );
    }

    private static void agregarFiltroIdentUsuario(
            String valor,
            Path<String> campo,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (valor == null || valor.isBlank()) {
            return;
        }

        String normalizado = valor.toLowerCase();
        predicates.add(cb.like(cb.lower(campo), "%" + normalizado + "%"));
    }
}
