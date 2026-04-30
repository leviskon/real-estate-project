package com.real_estate.main.models.entities;

import lombok.*;
import lombok.experimental.FieldDefaults;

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
@Table(name = "communications")
public class Communication extends BaseEntity{
    @Column
    String name;

    @OneToMany(mappedBy = "communication", cascade = CascadeType.ALL)
    List<RealEstateCommunication> realEstateCommunications;
}
