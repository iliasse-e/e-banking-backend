package ebankingbackend.demo.controllers;

import ebankingbackend.demo.dtos.CustomerDTO;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import ebankingbackend.demo.services.CustomerService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
@AllArgsConstructor
@Slf4j
public class CustomerController {
    private CustomerService customerService;

    @PreAuthorize("hasRole('USER')")
    @GetMapping
    public Page<CustomerDTO> customers(Pageable pageable) {
        log.info("GET /customers - Listing all customers");
        return customerService.listCustomer(pageable);
    }

    @PreAuthorize("hasAnyRole('CLIENT', 'USER', 'ADMIN')")
    @GetMapping("/{id}")
    public CustomerDTO getCustomer(@PathVariable(name = "id") Long id) throws CustomerNotFoundException {
        log.info("GET /customers/{} - Fetching customer", id);
        return customerService.getCustomer(id);
    }

    @PreAuthorize("hasAnyRole('CLIENT', 'USER', 'ADMIN')")
    @PostMapping
    public CustomerDTO saveCustomer(@Valid @RequestBody CustomerDTO dto) {
        log.info("POST /customers - Creating customer with email: {}", dto.getEmail());
        return customerService.saveCustomer(dto);
    }

    @PreAuthorize("hasAnyRole('CLIENT', 'USER', 'ADMIN')")
    @PatchMapping("/{id}")
    public CustomerDTO updateCustomer(@PathVariable(name = "id") Long id, @Valid @RequestBody CustomerDTO dto) throws CustomerNotFoundException {
        log.info("PATCH /customers/{} - Updating customer", id);
        dto.setId(id);
        return customerService.updateCustomer(dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteCustomer(@PathVariable(name = "id") Long id) {
        log.info("DELETE /customers/{} - Deleting customer", id);
        customerService.deleteCustomer(id);
    }
}
