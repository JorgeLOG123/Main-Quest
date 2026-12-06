package arg.jorge.mainquest.security.filters;

import arg.jorge.mainquest.services.JWTService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JWTAuthorizationFilter extends OncePerRequestFilter {
    @Autowired
    private JWTService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (existsJwtToken(request)) {
            String token = fetchToken(request);

            this.jwtService.buildAuthenticationContext(token);
        }

        filterChain.doFilter(request, response);
    }

    private boolean existsJwtToken(HttpServletRequest request) {
        String header = fetchHeader(request);
        return header != null && header.startsWith(JWTService.PREFIX_TOKEN);
    }

    private String fetchToken(HttpServletRequest request) {
        String header = fetchHeader(request);

        String[] segmentos = header.split(" ");

        return segmentos[1];
    }

    private String fetchHeader(HttpServletRequest request) {
        return request.getHeader(HttpHeaders.AUTHORIZATION);
    }
}