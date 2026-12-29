package in.bankqa.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Customers")
public class Customer extends TimedEntity {
    public Long userId;
    public String fullName;
}
