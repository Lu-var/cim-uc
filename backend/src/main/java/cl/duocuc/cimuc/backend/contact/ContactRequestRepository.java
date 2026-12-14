package cl.duocuc.cimuc.backend.contact;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContactRequestRepository extends JpaRepository<ContactRequestEntity, Long> {
    List<ContactRequestEntity> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);
    Optional<ContactRequestEntity> findByIdAndOwnerId(Long id, Long ownerId);
}
