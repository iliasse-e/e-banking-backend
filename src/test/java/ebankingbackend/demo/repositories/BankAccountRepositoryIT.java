package ebankingbackend.demo.repositories;

import ebankingbackend.demo.AbstractIntegrationTest;
import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.entities.CurrentAccount;
import ebankingbackend.demo.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BankAccountRepositoryIT extends AbstractIntegrationTest {

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Test
    void findByStatus_shouldReturnOnlyActivatedAccounts() {
        CurrentAccount active = new CurrentAccount();
        active.setId(UUID.randomUUID().toString());
        active.setBalance(1500.0);
        active.setCurrency("DH");
        active.setCreatedAt(new Date());
        active.setStatus(AccountStatus.ACTIVATED);
        active.setOverDraft(200.0);

        CurrentAccount created = new CurrentAccount();
        created.setId(UUID.randomUUID().toString());
        created.setBalance(500.0);
        created.setCurrency("DH");
        created.setCreatedAt(new Date());
        created.setStatus(AccountStatus.CREATED);
        created.setOverDraft(200.0);

        bankAccountRepository.save(active);
        bankAccountRepository.save(created);

        Page<BankAccountDTO> ignored; // juste rappel : repository renvoie BankAccount
        var page = bankAccountRepository.findByStatus(AccountStatus.ACTIVATED, PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).getId()).isEqualTo(active.getId());
    }
}