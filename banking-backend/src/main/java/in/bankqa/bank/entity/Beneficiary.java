package in.bankqa.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Beneficiaries")
public class Beneficiary extends TimedEntity {
    public Long customerId;
    public Long accountId;
    public String nickname;
}
