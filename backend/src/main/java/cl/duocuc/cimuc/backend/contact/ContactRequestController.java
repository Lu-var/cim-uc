package cl.duocuc.cimuc.backend.contact;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

import static cl.duocuc.cimuc.backend.contact.ContactRequestDtos.*;

@RestController
@RequestMapping("/api/contact-requests")
public class ContactRequestController {

    private final ContactRequestService service;

    public ContactRequestController(ContactRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContactRequestResponse create(Principal principal, @Valid @RequestBody SaveContactRequest request) {
        return service.create(principal.getName(), request);
    }

    @GetMapping
    public List<ContactRequestResponse> list(Principal principal) {
        return service.list(principal.getName());
    }

    @GetMapping("/{id}")
    public ContactRequestResponse get(Principal principal, @PathVariable Long id) {
        return service.get(principal.getName(), id);
    }

    @PutMapping("/{id}")
    public ContactRequestResponse update(Principal principal, @PathVariable Long id,
                                         @Valid @RequestBody SaveContactRequest request) {
        return service.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Principal principal, @PathVariable Long id) {
        service.delete(principal.getName(), id);
    }
}
