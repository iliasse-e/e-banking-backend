package ebankingbackend.demo.services;

import ebankingbackend.demo.entities.BankAccount;
import ebankingbackend.demo.enums.AccountStatus;
import ebankingbackend.demo.exceptions.BalanceNotYetAvailableException;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.mappers.CurrentAccountMapperImpl;
import ebankingbackend.demo.repositories.BankAccountRepository;
import ebankingbackend.demo.repositories.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BankAccountServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private CurrentAccountMapperImpl currentAccountMapper;

    @InjectMocks
    private BankAccountServiceImpl bankAccountService;

    @Test
    void getAccountBalance_andShouldThrowException_whenAccountNotFound() throws BankAccountNotFoundException, BalanceNotYetAvailableException {

        when(bankAccountRepository.findById("1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> {
            bankAccountService.getAccountBalance("1");
        })
                .isInstanceOf(BankAccountNotFoundException.class)
                .hasMessageContaining("BankAccount not found");

        verify(bankAccountRepository).findById("1");
    }

    @Test
    void getAccountBalance_andShouldThrowException_whenAccountIsFroezn() throws BankAccountNotFoundException, BalanceNotYetAvailableException {

        BankAccount frozenBankAccount = BankAccount.builder()
                .balance(3400)
                .status(AccountStatus.SUSPENDED)
                .build();

        when(bankAccountRepository.findById("1")).thenReturn(Optional.of(frozenBankAccount));

        assertThatThrownBy(() -> {
            bankAccountService.getAccountBalance("1");
        })
                .isInstanceOf(BalanceNotYetAvailableException.class)
                .hasMessageContaining("Account currently frozen");
    }

    @Test
    void getAccountBalance_andShouldReturnDouble_whenAccountFoundAndNotFrozen() throws BankAccountNotFoundException, BalanceNotYetAvailableException {

        BankAccount frozenBankAccount = BankAccount.builder()
                .balance(3400)
                .build();

        when(bankAccountRepository.findById("1")).thenReturn(Optional.ofNullable(frozenBankAccount));

        double balance = bankAccountService.getAccountBalance("1");

        assertThat(balance).isEqualTo(3400);

        verify(bankAccountRepository).findById("1");
    }


}
