package in.bankqa.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "AuditLogs")
public class Audit extends TimedEntity {
    public Long actorId;
    public String action;
    public Long targetId;
}
