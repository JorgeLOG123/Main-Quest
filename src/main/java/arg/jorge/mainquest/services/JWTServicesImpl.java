package arg.jorge.mainquest.services;

import arg.jorge.mainquest.domain.Jugador;
import arg.jorge.mainquest.exceptions.JugadorNotFoundException;
import arg.jorge.mainquest.security.InfoUserAuthenticationToken;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import groovy.lang.GString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.Annotation;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JWTServicesImpl implements JWTService {
    private final String KEY_ID = "id";
    private final String KEY_EMAIL = "email";
    private final String KEY_AUTHO = "authorization";

    @Autowired
    private JugadorServices jugadorServices;

    @Value("${jwt.token.ttl.seconds}")
    private Long tiempoVidaToken;

    @Value("${jwt.secret.password}")
    private String secretPassword;

    @Override
    @Transactional
    public String login(String email) {
        String token = null;
        Jugador jugador = this.jugadorServices.obtenerPorEmail(email, null);

        if (jugador != null) {
            token = buildToken(jugador);
        } else throw new JugadorNotFoundException(email);

        return token;
    }

    @Override
    public void buildAuthenticationContext(String token) {
        DecodedJWT decoredToken = JWT.decode(token);

        Long id = decoredToken.getClaim(KEY_ID).asLong();
        String email = decoredToken.getClaim(KEY_EMAIL).asString();
        List<String> permisos = decoredToken.getClaim(KEY_AUTHO).asList(String.class);

        InfoUserAuthenticationToken authorization = new InfoUserAuthenticationToken(id, email, prepararPermisos(permisos));

        SecurityContext context = SecurityContextHolder.getContext();

        context.setAuthentication(authorization);
    }

    private String buildToken(Jugador jugador) {
        return JWT.create()
                .withKeyId("my-app-" + jugador.getId() + "-" + System.currentTimeMillis())
                .withExpiresAt(Instant.now().plusSeconds(this.tiempoVidaToken))
                .withClaim(KEY_ID, jugador.getId())
                .withClaim(KEY_EMAIL, jugador.getEmail())
                .withClaim(KEY_AUTHO, prepararPermisos(jugador))
                .sign(Algorithm.HMAC512(this.secretPassword));
    }

    private List<String> prepararPermisos(Jugador jugador) {

        return jugador.collectAuthorities()
                .stream()
                .map(p -> p.toString())
                .collect(Collectors.toList());
    }

    private Collection<GrantedAuthority> prepararPermisos(List<String> permisos) {

        return permisos
                .stream()
                .map(p -> new SimpleGrantedAuthority(p))
                .collect(Collectors.toList());
    }


    @Override
    public boolean isValidToken(String token) {
        DecodedJWT decodedToken = JWT.decode(token);

        Instant instant = decodedToken.getExpiresAtAsInstant();

        return Instant.now().isBefore(instant);
    }
}