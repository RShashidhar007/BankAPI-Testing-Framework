package in.bankqa.bank.repository;

import in.bankqa.bank.entity.Account;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Page<Account> findByCustomerId(long id, Pageable page);

    @Query(
            value = "SELECT * FROM Accounts WITH (UPDLOCK, ROWLOCK) WHERE id = ?1",
            nativeQuery = true)
    Optional<Account> lock(long id);
}
