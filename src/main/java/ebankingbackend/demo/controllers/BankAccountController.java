package ebankingbackend.demo.controllers;

import ebankingbackend.demo.dtos.BankAccountCreateDTO;
import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.exceptions.BalanceNotYetAvailableException;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import ebankingbackend.demo.services.BankAccountService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bankaccount")
@AllArgsConstructor
public class BankAccountController {
    private BankAccountService bankAccountService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Page<BankAccountDTO> bankAccounts(Pageable pageable) {
        return bankAccountService.bankAccountList(pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/activated")
    public Page<BankAccountDTO> activatedBankAccounts(Pageable pageable) {
        return bankAccountService.getActivatedAccounts(pageable);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public BankAccountDTO getBankAccount(@PathVariable(name = "id") String id) throws BankAccountNotFoundException {
        return bankAccountService.getBankAccount(id.toString());
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}/balance")
    public double getBankAccountBalance(@PathVariable(name = "id") String id) throws BankAccountNotFoundException, BalanceNotYetAvailableException {
        return bankAccountService.getAccountBalance(id);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping
    public BankAccountDTO saveAccount(@RequestBody BankAccountCreateDTO dto) throws CustomerNotFoundException {
        return bankAccountService.saveBankAccount(dto);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PatchMapping("/{id}")
    public BankAccountDTO updateBankAccount(@PathVariable(name = "id") Long id, @RequestBody BankAccountDTO dto) throws BankAccountNotFoundException {
        dto.setId(id.toString());
        return bankAccountService.updateBankAccount(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable(name = "id") Long id) {
        bankAccountService.deleteBankAccount(id);
    }

    @GetMapping("/sql+1")
    public void testPlusOne() {
        bankAccountService.testGetCustomersWithExcessiveReq();
    }

}
