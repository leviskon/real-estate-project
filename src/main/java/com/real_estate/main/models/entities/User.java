package com.real_estate.main.models.entities;


import com.real_estate.main.models.enums.Role;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.GrantedAuthority;

import javax.persistence.*;
import java.util.List;

@Entity
@Builder
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "users")
public class User extends BaseEntity implements GrantedAuthority {
    @Column(name = "full_name")
    String fullName;

    @Column
    String email;

    @Column
    String password;

    @Column(name = "phone_number")
    String phoneNumber;

    @Column
    @Enumerated(EnumType.STRING)
    Role role;

    @OneToMany(mappedBy = "realtor", cascade = CascadeType.ALL)
    List<RealEstate> realEstates;

    @Override
    public String getAuthority() {
        return role.name();
    }
}
