package cl.duocuc.cimuc.backend.account;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

import static cl.duocuc.cimuc.backend.account.AccountDtos.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AccountService accounts;

    public AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return accounts.register(request);
    }

    @GetMapping("/me")
    public UserResponse currentUser(Principal principal) {
        return accounts.getByEmail(principal.getName());
    }

    @PatchMapping("/me")
    public UserResponse updateProfile(Principal principal, @Valid @RequestBody UpdateProfileRequest request) {
        return accounts.updateProfile(principal.getName(), request);
    }

    @PatchMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(Principal principal, @Valid @RequestBody UpdatePasswordRequest request) {
        accounts.updatePassword(principal.getName(), request);
    }
}
