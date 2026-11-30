package ebankingbackend.demo;

import ebankingbackend.demo.dtos.BankAccountDTO;
import ebankingbackend.demo.dtos.CustomerDTO;
import ebankingbackend.demo.exceptions.BalanceNotSufficientException;
import ebankingbackend.demo.exceptions.BankAccountNotFoundException;
import ebankingbackend.demo.exceptions.CustomerNotFoundException;
import ebankingbackend.demo.services.AccountOperationService;
import ebankingbackend.demo.services.BankAccountService;
import ebankingbackend.demo.services.CustomerService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;

import java.util.Locale;
import java.util.stream.Stream;

@SpringBootApplication
public class EBankingBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(EBankingBackendApplication.class, args);
	}

	@Bean
	// @Profile("test")
	CommandLineRunner commandLineRunner(BankAccountService bankAccountService, CustomerService customerService, AccountOperationService accountOperationService) {
		return args -> {
			Stream.of("Hassan", "Yassine", "Aicha", "Nawal").forEach(name -> {
				CustomerDTO customer = new CustomerDTO();
				customer.setName(name);
				customer.setEmail(name.toLowerCase(Locale.ROOT) + "@gmail.com");
				customerService.saveCustomer(customer);
			});

			Pageable sortedPageable = PageRequest.of(0, 10, Sort.by("name").ascending());

			customerService.listCustomer(sortedPageable).getContent().forEach(customer -> {
                try {
                    bankAccountService.saveCurrentBankAccount(Math.floor(Math.random() * 10000), 5000, customer.getId());
					bankAccountService.saveSavingBankAccount(Math.floor(Math.random() * 1000), 5.5, customer.getId());

					Page<BankAccountDTO> bankAccounts = bankAccountService.bankAccountList(PageRequest.of(0, 10));

					bankAccounts
							.forEach(bankAccount -> {
								for (int i = 0; i < 5; i++) {
									try {
										bankAccountService.credit(bankAccount.getId(), Math.floor(Math.random() * 1000), "Credit");
										bankAccountService.debit(bankAccount.getId(), Math.floor(Math.random() * 100), "Debit");

									} catch (BankAccountNotFoundException | BalanceNotSufficientException e) {
										throw new RuntimeException(e);
									}
								}
							});

                } catch (CustomerNotFoundException e) {
                    e.printStackTrace();
                }
            });

		};
	}

}
