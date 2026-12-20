package ebankingbackend.demo.dtos;

import ebankingbackend.demo.enums.AccountStatus;
import lombok.Data;

import java.util.Date;

@Data
public class BankAccountCreateDTO {
    private String type; // "CURRENT" ou "SAVING"
    private Long customerId;
    private double balance;
    private String currency;
    private double overDraft;    // utile si type = CURRENT
    private double interestRate; // utile si type = SAVING
}
