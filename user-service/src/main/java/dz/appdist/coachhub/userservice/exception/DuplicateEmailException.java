package dz.appdist.coachhub.userservice.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("Cette adresse e-mail est deja utilisee: " + email);
    }
}
