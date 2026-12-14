package cl.duocuc.cimuc.backend.contact;

import cl.duocuc.cimuc.backend.account.AccountEntity;
import cl.duocuc.cimuc.backend.catalog.ProjectEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "contact_request")
public class ContactRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private AccountEntity owner;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private ProjectEntity project;

    @Column(nullable = false, length = 100)
    private String contactName;

    @Column(nullable = false, length = 254)
    private String contactEmail;

    @Column(length = 120)
    private String organization;

    @Column(length = 80)
    private String reason;

    @Column(nullable = false, length = 2000)
    private String message;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ContactRequestEntity() {}

    public ContactRequestEntity(AccountEntity owner, ProjectEntity project, String contactName,
                                String contactEmail, String organization, String reason, String message) {
        this.owner = owner;
        this.project = project;
        update(contactName, contactEmail, organization, reason, message);
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public void update(String contactName, String contactEmail, String organization, String reason, String message) {
        this.contactName = contactName;
        this.contactEmail = contactEmail;
        this.organization = organization;
        this.reason = reason;
        this.message = message;
    }

    public void setProject(ProjectEntity project) { this.project = project; }
    public Long getId() { return id; }
    public AccountEntity getOwner() { return owner; }
    public ProjectEntity getProject() { return project; }
    public String getContactName() { return contactName; }
    public String getContactEmail() { return contactEmail; }
    public String getOrganization() { return organization; }
    public String getReason() { return reason; }
    public String getMessage() { return message; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
