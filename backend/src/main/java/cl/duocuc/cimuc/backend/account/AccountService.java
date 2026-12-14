package cl.duocuc.cimuc.backend.account;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.NoSuchElementException;

import static cl.duocuc.cimuc.backend.account.AccountDtos.*;

@Service
public class AccountService {

    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public AccountService(AccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (accounts.existsByEmail(email)) throw new DuplicateEmailException();
        AccountEntity saved = accounts.save(new AccountEntity(
                request.name().trim(), email, passwordEncoder.encode(request.password())));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public UserResponse getByEmail(String email) {
        return toResponse(findByEmail(email));
    }

    @Transactional
    public UserResponse updateProfile(String currentEmail, UpdateProfileRequest request) {
        AccountEntity account = findByEmail(currentEmail);
        String email = normalizeEmail(request.email());
        if (accounts.existsByEmailAndIdNot(email, account.getId())) throw new DuplicateEmailException();
        account.updateProfile(request.name().trim(), email);
        return toResponse(accounts.save(account));
    }

    @Transactional
    public void updatePassword(String currentEmail, UpdatePasswordRequest request) {
        AccountEntity account = findByEmail(currentEmail);
        if (!passwordEncoder.matches(request.currentPassword(), account.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        account.updatePassword(passwordEncoder.encode(request.newPassword()));
        accounts.save(account);
    }

    @Transactional
    public void resetPassword(String email, String newPassword) {
        AccountEntity account = findByEmail(email);
        account.updatePassword(passwordEncoder.encode(newPassword));
        accounts.save(account);
    }

    @Transactional(readOnly = true)
    public AccountEntity findByEmail(String email) {
        return accounts.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new NoSuchElementException("No se encontró la cuenta."));
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static UserResponse toResponse(AccountEntity account) {
        return new UserResponse(account.getId(), account.getName(), account.getEmail(), account.getCreatedAt());
    }
}
