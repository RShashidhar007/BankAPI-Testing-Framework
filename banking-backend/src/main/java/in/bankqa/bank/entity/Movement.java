package in.bankqa.bank.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "Transactions")
public class Movement extends TimedEntity {
    public Long sourceId;
    public Long destinationId;
    public String kind;
    public BigDecimal amount;
    public String status = "POSTED";
}
