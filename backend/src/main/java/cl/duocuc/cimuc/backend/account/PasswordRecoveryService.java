package cl.duocuc.cimuc.backend.account;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

import static cl.duocuc.cimuc.backend.account.AccountDtos.*;

@Service
public class PasswordRecoveryService {

    private static final long CODE_LIFETIME_SECONDS = 600;
    private final AccountRepository accounts;
    private final AccountService accountService;
    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, RecoveryCode> codes = new ConcurrentHashMap<>();

    public PasswordRecoveryService(AccountRepository accounts, AccountService accountService) {
        this.accounts = accounts;
        this.accountService = accountService;
    }

    public PasswordRecoveryResponse request(String rawEmail) {
        String email = rawEmail.trim().toLowerCase(Locale.ROOT);
        if (!accounts.existsByEmail(email)) {
            return new PasswordRecoveryResponse(
                    "Si la cuenta existe, se generó un código de recuperación de prueba.", null);
        }
        String code = "%06d".formatted(random.nextInt(1_000_000));
        codes.put(email, new RecoveryCode(code, Instant.now().plusSeconds(CODE_LIFETIME_SECONDS)));
        return new PasswordRecoveryResponse(
                "Código de prueba generado. En un sistema real se enviaría por un canal verificado.", code);
    }

    public void confirm(PasswordRecoveryConfirmRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        RecoveryCode recovery = codes.get(email);
        if (recovery == null || recovery.expiresAt().isBefore(Instant.now())
                || !recovery.value().equals(request.code())) {
            throw new IllegalArgumentException("El código no es válido o expiró.");
        }
        accountService.resetPassword(email, request.newPassword());
        codes.remove(email, recovery);
    }

    private record RecoveryCode(String value, Instant expiresAt) {}
}
