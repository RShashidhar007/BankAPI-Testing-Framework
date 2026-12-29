package in.bankqa.bank.repository;

import in.bankqa.bank.entity.TransferRequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferRequestRepository extends JpaRepository<TransferRequest, Long> {
    Optional<TransferRequest> findByUserIdAndRequestKey(long userId, String key);
}
