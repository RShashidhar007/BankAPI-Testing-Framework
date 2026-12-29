package in.bankqa.bank.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "Roles")
public class Role extends TimedEntity {
    public String name;
}
