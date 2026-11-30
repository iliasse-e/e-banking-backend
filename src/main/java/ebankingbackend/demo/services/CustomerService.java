package ebankingbackend.demo.services;

import ebankingbackend.demo.dtos.CustomerDTO;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CustomerService {
    CustomerDTO saveCustomer(CustomerDTO customer);

    Page<CustomerDTO> listCustomer(Pageable pageable);

    CustomerDTO updateCustomer(CustomerDTO dto) throws CustomerNotFoundException;

    void deleteCustomer(Long id) ;

    CustomerDTO getCustomer(Long id) throws CustomerNotFoundException;
}
