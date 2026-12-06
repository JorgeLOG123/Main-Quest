package arg.jorge.mainquest.services;



public interface JWTService {
    public String PREFIX_TOKEN = "Bearer";

    public String login(String email);

    public void buildAuthenticationContext(String token);

    public boolean isValidToken(String token);
}