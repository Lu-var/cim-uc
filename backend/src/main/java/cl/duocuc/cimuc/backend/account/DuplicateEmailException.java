package cl.duocuc.cimuc.backend.account;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("Ya existe una cuenta con ese correo.");
    }
}
