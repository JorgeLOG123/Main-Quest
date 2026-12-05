package arg.jorge.mainquest.security.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (existsJwtToken(request)) {
            String token = fetchToken(request);
        }

        filterChain.doFilter(request, response);
    }

    private boolean existsJwtToken(HttpServletRequest request) {
        return true;
    }

    private String fetchToken(HttpServletRequest request) {
        return null;
    }
}
