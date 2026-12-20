package ebankingbackend.demo.services;

import ebankingbackend.demo.dtos.BankAccountCreateDTO;
import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.dtos.CurrentAccountDTO;
import ebankingbackend.demo.dtos.SavingAccountDTO;
import ebankingbackend.demo.entities.*;
import ebankingbackend.demo.enums.AccountStatus;
import ebankingbackend.demo.enums.OperationType;
import ebankingbackend.demo.exceptions.BalanceNotSufficientException;
import ebankingbackend.demo.exceptions.BalanceNotYetAvailableException;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import ebankingbackend.demo.mappers.CurrentAccountMapperImpl;
import ebankingbackend.demo.mappers.SavingAccountMapperImpl;
import ebankingbackend.demo.repositories.AccountOperationRepository;
import ebankingbackend.demo.repositories.BankAccountRepository;
import ebankingbackend.demo.repositories.CustomerRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@AllArgsConstructor
@Slf4j
public class BankAccountServiceImpl implements BankAccountService {

    // Repositories
    private CustomerRepository customerRepository;
    private BankAccountRepository bankAccountRepository;
    private AccountOperationRepository accountOperationRepository;
    // Mappers
    private SavingAccountMapperImpl savingAccountMapper;
    private CurrentAccountMapperImpl currentAccountMapper;


    @Override
    public CurrentAccountDTO saveCurrentBankAccount(double initialBalance, double overDraft, Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        CurrentAccount bankAccount = new CurrentAccount();
        bankAccount.setId(UUID.randomUUID().toString());
        bankAccount.setOverDraft(200);
        bankAccount.setStatus(AccountStatus.CREATED);
        bankAccount.setCreatedAt(new Date());
        bankAccount.setCurrency("DH");
        bankAccount.setCustomer(customer);
        bankAccount.setBalance(initialBalance);

        CurrentAccount savedAccount = bankAccountRepository.save(bankAccount);

        return currentAccountMapper.toDto(savedAccount);
    }

    @Override
    public SavingAccountDTO saveSavingBankAccount(double initialBalance, double interestRate, Long customerId) throws CustomerNotFoundException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        SavingAccount bankAccount = new SavingAccount();
        bankAccount.setId(UUID.randomUUID().toString());
        bankAccount.setInterestRate(2.4);
        bankAccount.setStatus(AccountStatus.CREATED);
        bankAccount.setCurrency("DH");
        bankAccount.setCreatedAt(new Date());
        bankAccount.setCustomer(customer);
        bankAccount.setBalance(initialBalance);

        SavingAccount savedAccount = bankAccountRepository.save(bankAccount);

        return savingAccountMapper.toDto(savedAccount);
    }


    @Override
    public BankAccountDTO getBankAccount(String accountId) throws BankAccountNotFoundException {
        BankAccount bankAccount = getBankAccountEntity(accountId);
        if (bankAccount instanceof SavingAccount) {
            return savingAccountMapper.toDto((SavingAccount) bankAccount);
        } else {
            return currentAccountMapper.toDto((CurrentAccount) bankAccount);
        }
    }

    private BankAccount getBankAccountEntity(String accountId) throws BankAccountNotFoundException {
        return bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found"));
    }

    @Override
    public void debit(String accountId, double amount, String description) throws BankAccountNotFoundException, BalanceNotSufficientException {
        BankAccount bankAccount = getBankAccountEntity(accountId);
        if (bankAccount.getBalance() < amount) {
            throw new BalanceNotSufficientException("Balance not sufficient");
        }
        AccountOperation accountOperation = new AccountOperation();
        accountOperation.setOperationType(OperationType.DEBIT);
        accountOperation.setOperationDate(new Date());
        accountOperation.setDescription(description);
        accountOperation.setAmount(amount);
        accountOperation.setBankAccount(bankAccount);
        accountOperationRepository.save(accountOperation);

        bankAccount.setBalance(bankAccount.getBalance() - amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void credit(String accountId, double amount, String description) throws BankAccountNotFoundException {
        BankAccount bankAccount = getBankAccountEntity(accountId);

        AccountOperation accountOperation = new AccountOperation();
        accountOperation.setOperationType(OperationType.DEBIT);
        accountOperation.setOperationDate(new Date());
        accountOperation.setDescription(description);
        accountOperation.setAmount(amount);
        accountOperation.setBankAccount(bankAccount);
        accountOperationRepository.save(accountOperation);

        bankAccount.setBalance(bankAccount.getBalance() + amount);
        bankAccountRepository.save(bankAccount);
    }

    @Override
    public void transfer(String accountIdSource, String accountIdDestination, double amount) throws BankAccountNotFoundException, BalanceNotSufficientException {
        debit(accountIdSource, amount, "Transfer to " + accountIdDestination);
        credit(accountIdDestination, amount, "Transfer from " + accountIdSource);
    }

    @Override
    public Page<BankAccountDTO> bankAccountList(Pageable pageable) {
        return bankAccountRepository
                .findAll(pageable)
                .map(bankAccount -> {
                    if (bankAccount instanceof SavingAccount) {
                        return savingAccountMapper.toDto((SavingAccount) bankAccount);
                    } else {
                        return currentAccountMapper.toDto((CurrentAccount) bankAccount);
                    }
                });
    }

    @Override
    public BankAccountDTO saveBankAccount(BankAccountCreateDTO dto) throws CustomerNotFoundException {
        if (dto == null || dto.getType() == null) {
            throw new IllegalArgumentException("New account's type not specified");
        }

        if ("SAVING".equalsIgnoreCase(dto.getType())) {
            return saveSavingBankAccount(dto.getBalance(), dto.getInterestRate(), dto.getCustomerId());
        } else if ("CURRENT".equalsIgnoreCase(dto.getType())) {
            return saveCurrentBankAccount(dto.getBalance(), dto.getOverDraft(), dto.getCustomerId());
        } else {
            throw new IllegalArgumentException("Unsupported account type: " + dto.getType());
        }
    }

    @Override
    public BankAccountDTO updateBankAccount(BankAccountDTO dto) throws BankAccountNotFoundException {
        BankAccount account = bankAccountRepository.findById(dto.getId())
                .orElseThrow(() -> new BankAccountNotFoundException("Account not found"));

        BeanUtils.copyProperties(dto, account);

        BankAccount updatedCustomer = bankAccountRepository.save(account);

        if (account instanceof SavingAccount) {
            return savingAccountMapper.toDto((SavingAccount) updatedCustomer);
        } else {
            return currentAccountMapper.toDto((CurrentAccount) updatedCustomer);
        }
    }

    @Override
    public void deleteBankAccount(Long id) {
        bankAccountRepository.deleteById(id.toString());
    }

    @Override
    public double getAccountBalance(String accountId) throws BankAccountNotFoundException, BalanceNotYetAvailableException {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new BankAccountNotFoundException("BankAccount not found"));

        if (account.isFrozen()) {
            throw new BalanceNotYetAvailableException("Account currently frozen");
        }

        return account.getBalance();
    }

    @Override
    public Page<BankAccountDTO> getActivatedAccounts(Pageable pageable) {
        return bankAccountRepository.findByStatus(AccountStatus.ACTIVATED, pageable)
                .map(bankAccount -> {
                    if (bankAccount instanceof SavingAccount) {
                        return savingAccountMapper.toDto((SavingAccount) bankAccount);
                    } else {
                        return currentAccountMapper.toDto((CurrentAccount) bankAccount);
                    }
                });
    }

    @Override
    public void testGetCustomersWithExcessiveReq() {
        List<Customer> customers = customerRepository.findAll(); // Récupère tous les clients

        for (Customer customer : customers) {
            // Tu accèdes à la liste des comptes (chargée en LAZY par défaut)
            System.out.println("Client : " + customer.getName() + " a " + customer.getBankAccounts().size() + " comptes.");
        }

    }

}