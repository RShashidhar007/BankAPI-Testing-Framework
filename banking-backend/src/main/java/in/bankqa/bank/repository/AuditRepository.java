package in.bankqa.bank.repository;

import in.bankqa.bank.entity.Audit;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<Audit, Long> {}
