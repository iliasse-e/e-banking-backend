package ebankingbackend.demo.repositories;

import ebankingbackend.demo.entities.BankAccount;
import ebankingbackend.demo.enums.AccountStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {
    Page<BankAccount> findByStatus(AccountStatus status, Pageable pageable);
}
