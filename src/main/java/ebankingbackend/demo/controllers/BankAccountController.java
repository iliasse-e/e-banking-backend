package ebankingbackend.demo.controllers;

import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.services.BankAccountService;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bankaccount")
@AllArgsConstructor
public class BankAccountController {
    private BankAccountService bankAccountService;

    @GetMapping
    public Page<BankAccountDTO> bankAccounts(Pageable pageable) {
        return bankAccountService.bankAccountList(pageable);
    }

    @GetMapping("/activated")
    public Page<BankAccountDTO> activatedBankAccounts(Pageable pageable) {
        return bankAccountService.getActivatedAccounts(pageable);
    }

    @GetMapping("/{id}")
    public BankAccountDTO getBankAccount(@PathVariable(name = "id") Long id) throws BankAccountNotFoundException {
        return bankAccountService.getBankAccount(id.toString());
    }

    @PostMapping
    public BankAccountDTO saveAccount(@RequestBody BankAccountDTO dto) {
        return bankAccountService.saveBankAccount(dto);
    }

    @PatchMapping("/{id}")
    public BankAccountDTO updateBankAccount(@PathVariable(name = "id") Long id, @RequestBody BankAccountDTO dto) throws BankAccountNotFoundException {
        dto.setId(id.toString());
        return bankAccountService.updateBankAccount(dto);
    }

    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable(name = "id") Long id) {
        bankAccountService.deleteBankAccount(id);
    }

    @GetMapping("/sql+1")
    public void testPlusOne() {
        bankAccountService.testGetCustomersWithExcessiveReq();
    }

}
