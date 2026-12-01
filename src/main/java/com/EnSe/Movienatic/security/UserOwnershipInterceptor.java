package com.EnSe.Movienatic.security;

import com.EnSe.Movienatic.model.User;
import com.EnSe.Movienatic.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import java.util.Map;

/**
 * Comprueba que el usuario autenticado solo pueda modificar sus propios
 * recursos.
 *
 * Los endpoints de escritura llevan el id del usuario en la URL
 * (/users/{userId}/...), pero hasta ahora nadie comparaba ese id con el del
 * token: cualquier usuario autenticado podía actuar como otro cambiando la URL.
 *
 * Este interceptor se ejecuta después de que Spring MVC haya resuelto las
 * variables de ruta, así que compara exactamente el {userId} que va a usar el
 * controlador. Las lecturas (GET/HEAD/OPTIONS) se dejan pasar porque son
 * públicas por diseño.
 */
@Component
public class UserOwnershipInterceptor implements HandlerInterceptor {

    private final UserRepository userRepository;

    public UserOwnershipInterceptor(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Solo protegemos operaciones de escritura.
        if (HttpMethod.GET.matches(request.getMethod())
                || HttpMethod.HEAD.matches(request.getMethod())
                || HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        Object attribute = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (!(attribute instanceof Map<?, ?> pathVariables)) {
            return true;
        }

        Object rawUserId = pathVariables.get("userId");
        if (rawUserId == null) {
            return true;
        }

        Long pathUserId;
        try {
            pathUserId = Long.valueOf(rawUserId.toString());
        } catch (NumberFormatException e) {
            // Spring MVC rechazará el id con un 400; aquí no hay nada que comparar.
            return true;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            // SecurityConfig ya habrá devuelto 401 para los endpoints protegidos.
            return true;
        }

        String authenticatedName = authentication.getName();
        Long authenticatedUserId = userRepository.findByEmail(authenticatedName)
                .or(() -> userRepository.findByUsername(authenticatedName))
                .map(User::getId)
                .orElse(null);

        if (authenticatedUserId == null || !authenticatedUserId.equals(pathUserId)) {
            throw new AccessDeniedException(
                    "No puedes modificar recursos de otro usuario");
        }

        return true;
    }
}
