package in.bankqa.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "TransferRequests")
public class TransferRequest extends TimedEntity {
    public Long userId;
    public String requestKey;
    public Long transactionId;
}
