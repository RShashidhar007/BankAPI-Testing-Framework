package in.bankqa.bank.entity;

import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "Users")
public class User extends TimedEntity {
    public String email;
    public String passwordHash;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "UserRoles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    public Set<Role> roles = new HashSet<>();
}
