package cl.duocuc.cimuc.backend.contact;

import cl.duocuc.cimuc.backend.account.AccountEntity;
import cl.duocuc.cimuc.backend.account.AccountService;
import cl.duocuc.cimuc.backend.catalog.ProjectEntity;
import cl.duocuc.cimuc.backend.catalog.ProjectRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

import static cl.duocuc.cimuc.backend.contact.ContactRequestDtos.*;

@Service
public class ContactRequestService {

    private final ContactRequestRepository requests;
    private final AccountService accounts;
    private final ProjectRepository projects;

    public ContactRequestService(ContactRequestRepository requests, AccountService accounts,
                                 ProjectRepository projects) {
        this.requests = requests;
        this.accounts = accounts;
        this.projects = projects;
    }

    @Transactional
    public ContactRequestResponse create(String ownerEmail, SaveContactRequest input) {
        AccountEntity owner = accounts.findByEmail(ownerEmail);
        ProjectEntity project = findProject(input.projectId());
        ContactRequestEntity saved = requests.save(new ContactRequestEntity(owner, project,
                trim(input.contactName()), trim(input.contactEmail()), trim(input.organization()),
                trim(input.reason()), trim(input.message())));
        return ContactRequestResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ContactRequestResponse> list(String ownerEmail) {
        AccountEntity owner = accounts.findByEmail(ownerEmail);
        return requests.findAllByOwnerIdOrderByCreatedAtDesc(owner.getId()).stream()
                .map(ContactRequestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ContactRequestResponse get(String ownerEmail, Long id) {
        return ContactRequestResponse.from(findOwned(ownerEmail, id));
    }

    @Transactional
    public ContactRequestResponse update(String ownerEmail, Long id, SaveContactRequest input) {
        ContactRequestEntity request = findOwned(ownerEmail, id);
        request.setProject(findProject(input.projectId()));
        request.update(trim(input.contactName()), trim(input.contactEmail()), trim(input.organization()),
                trim(input.reason()), trim(input.message()));
        return ContactRequestResponse.from(requests.save(request));
    }

    @Transactional
    public void delete(String ownerEmail, Long id) {
        requests.delete(findOwned(ownerEmail, id));
    }

    private ContactRequestEntity findOwned(String ownerEmail, Long id) {
        AccountEntity owner = accounts.findByEmail(ownerEmail);
        return requests.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new NoSuchElementException("No se encontró la solicitud."));
    }

    private ProjectEntity findProject(Long id) {
        return projects.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No se encontró el proyecto asociado."));
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
