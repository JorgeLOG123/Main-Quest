package arg.jorge.mainquest.exceptions;

public class JugadorNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private static final String ERR_MSG = "No existe ningún jugador registrado con el email %s";

    public JugadorNotFoundException(String email) {
        super(String.format(ERR_MSG, email));
    }
}