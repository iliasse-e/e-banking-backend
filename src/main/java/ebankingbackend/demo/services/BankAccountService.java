package ebankingbackend.demo.services;

import ebankingbackend.demo.dtos.BankAccountCreateDTO;
import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.dtos.CurrentAccountDTO;
import ebankingbackend.demo.dtos.SavingAccountDTO;
import ebankingbackend.demo.exceptions.BalanceNotSufficientException;
import ebankingbackend.demo.exceptions.BalanceNotYetAvailableException;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BankAccountService {

    CurrentAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId) throws CustomerNotFoundException;

    SavingAccountDTO saveSavingBankAccount(double initialBalance, double interestRate, Long customerId) throws CustomerNotFoundException;

    BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException;

    void debit(String accountId, double amount, String description) throws BankAccountNotFoundException, BalanceNotSufficientException;

    void credit(String accountId, double amount, String description) throws BankAccountNotFoundException;

    void transfer(String accountIdSource, String accountIdDestination, double amount) throws BankAccountNotFoundException, BalanceNotSufficientException;

    Page<BankAccountDTO> bankAccountList(Pageable pageable);

    void deleteBankAccount(Long id);

    BankAccountDTO saveBankAccount(BankAccountCreateDTO dto) throws CustomerNotFoundException;

    BankAccountDTO updateBankAccount(BankAccountDTO dto) throws BankAccountNotFoundException;

    double getAccountBalance(String accountId) throws BankAccountNotFoundException, BalanceNotYetAvailableException;

    Page<BankAccountDTO> getActivatedAccounts(Pageable pageable);

    void testGetCustomersWithExcessiveReq();

}
