package in.bankqa.bank.repository;

import in.bankqa.bank.entity.Movement;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovementRepository extends JpaRepository<Movement, Long> {
    Page<Movement> findBySourceIdOrDestinationId(long source, long destination, Pageable page);
}
