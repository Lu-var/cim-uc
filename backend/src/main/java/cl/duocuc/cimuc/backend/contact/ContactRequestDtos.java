package cl.duocuc.cimuc.backend.contact;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class ContactRequestDtos {
    private ContactRequestDtos() {}

    public record SaveContactRequest(
            @NotNull Long projectId,
            @NotBlank @Size(max = 100) String contactName,
            @NotBlank @Email @Size(max = 254) String contactEmail,
            @Size(max = 120) String organization,
            @Size(max = 80) String reason,
            @NotBlank @Size(max = 2000) String message
    ) {}

    public record ContactRequestResponse(
            Long id, Long projectId, String projectTitle, String contactName,
            String contactEmail, String organization, String reason, String message,
            Instant createdAt, Instant updatedAt
    ) {
        static ContactRequestResponse from(ContactRequestEntity request) {
            return new ContactRequestResponse(request.getId(), request.getProject().getId(),
                    request.getProject().getTitle(), request.getContactName(), request.getContactEmail(),
                    request.getOrganization(), request.getReason(), request.getMessage(),
                    request.getCreatedAt(), request.getUpdatedAt());
        }
    }
}
