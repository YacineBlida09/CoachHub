package dz.appdist.coachhub.userservice.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String id) {
        super("Utilisateur introuvable: " + id);
    }
}
