package in.bankqa.bank.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Accounts")
public class Account extends TimedEntity {
    public Long customerId;
    public String accountNumber;
    public BigDecimal balance = new BigDecimal("0.00");
    public String status = "ACTIVE";
}
