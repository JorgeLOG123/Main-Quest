package arg.jorge.mainquest.services;

import arg.jorge.mainquest.domain.Jugador;
import arg.jorge.mainquest.exceptions.JugadorNotFoundException;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import groovy.lang.GString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.annotation.Annotation;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JWTServicesImpl implements JWTService{
    private final String KEY_EMAIL = "email";
    private final String KEY_AUTHO = "authorization";

    @Autowired
    private JugadorServices jugadorServices;


    @Override
    public String login(String email){
        String token = null;
        Jugador jugador = this.jugadorServices.obtenerPorEmail(email, null);

        if (jugador != null) {
            token = buildToken(jugador);
        } else throw new JugadorNotFoundException(email);

        return token;
    }

    private  String buildToken(Jugador jugador){
        return JWT.create()
                .withKeyId("my-app-"+jugador.getId()+System.currentTimeMillis())
                .withExpiresAt(Instant.now().plusSeconds(300))
                .withClaim(KEY_EMAIL, jugador.getEmail())
                .withClaim(KEY_AUTHO, prepararPermisos(jugador))
                .sign(Algorithm.HMAC512("my-password-secreta"));
    }



    @Override
    public String value() {
        return "";
    }

    @Override
    public Class<? extends Annotation> annotationType() {
        return null;
    }

    private List<String> prepararPermisos(Jugador jugador) {

        return jugador.collectAuthorities()
                .stream()
                .map(p -> p.toString())
                .collect(Collectors.toList());
    }

}
