package ebankingbackend.demo.controllers;

import ebankingbackend.demo.dtos.AccountHistoryDTO;
import ebankingbackend.demo.dtos.AccountOperationDTO;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.exceptions.OperationNotFoundException;
import ebankingbackend.demo.services.AccountOperationService;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/operations")
@AllArgsConstructor
public class OperationController {
    private AccountOperationService accountOperationService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<AccountOperationDTO> operations() {
        return accountOperationService.listOperation();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{id}")
    public AccountOperationDTO getOperation(@PathVariable(name = "id") Long id) throws OperationNotFoundException {
        return accountOperationService.getOperation(id);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping
    public AccountOperationDTO saveOperation(@RequestBody AccountOperationDTO dto) {
        return accountOperationService.saveOperation(dto);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PatchMapping("/{id}")
    public AccountOperationDTO updateOperation(@PathVariable(name = "id") Long id, @RequestBody AccountOperationDTO dto) throws OperationNotFoundException {
        dto.setId(id);
        return accountOperationService.updateOperation(dto);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteOperation(@PathVariable(name = "id") Long id) {
        accountOperationService.deleteOperation(id);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{accountId}/history")
    public List<AccountOperationDTO> getHistory(@PathVariable(name = "accountId") String accountId) {
        return accountOperationService.accountHistory(accountId);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{accountId}/pageOperation")
    public AccountHistoryDTO getAccountHistory(
            @PathVariable(name = "accountId") String accountId,
            @RequestParam(name="page", defaultValue = "0") int page,
            @RequestParam(name="size", defaultValue = "5") int size
            ) throws BankAccountNotFoundException {
        return accountOperationService.accountAccountHistory(accountId, page, size);
    }
}
