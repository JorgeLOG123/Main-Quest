package arg.jorge.mainquest.services;

import org.springframework.stereotype.Service;

public interface JWTService extends Service {

    public String login(String email);

}
