package cl.duocuc.cimuc.backend.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class AccountDtos {
    private AccountDtos() {}

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password
    ) {}

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 254) String email
    ) {}

    public record UpdatePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 8, max = 72) String newPassword
    ) {}

    public record PasswordRecoveryRequest(@NotBlank @Email @Size(max = 254) String email) {}

    public record PasswordRecoveryConfirmRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 6, max = 6) String code,
            @NotBlank @Size(min = 8, max = 72) String newPassword
    ) {}

    public record PasswordRecoveryResponse(String message, String demoCode) {}

    public record UserResponse(Long id, String name, String email, Instant createdAt) {}
}
