package in.bankqa.bank.repository;

import in.bankqa.bank.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);

    @Query(value = "SELECT id FROM Users WITH (UPDLOCK, ROWLOCK) WHERE id = ?1", nativeQuery = true)
    Long lockSender(long id);
}
