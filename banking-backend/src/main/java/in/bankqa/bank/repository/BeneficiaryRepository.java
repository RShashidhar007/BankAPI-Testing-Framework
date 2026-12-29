package in.bankqa.bank.repository;

import in.bankqa.bank.entity.Beneficiary;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    Page<Beneficiary> findByCustomerId(long customer, Pageable page);
}
