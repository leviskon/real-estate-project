package com.real_estate.main.models.entities;

import com.real_estate.main.models.enums.RealEstateChangeAction;
import lombok.*;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Builder
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "real_estate_changes_histories")
public class RealEstateChangesHistory{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "real_estate_id")
    RealEstate realEstate;

    @Column
    @Enumerated(EnumType.STRING)
    RealEstateChangeAction action;

    @Column(name = "datetime")
    LocalDateTime dateTime;

    @Column(length = 10000, name = "old_data")
    String oldData;

    @Column(length = 10000, name = "new_data")
    String newData;

    @PostPersist
    public void creating(){
        dateTime = LocalDateTime.now();
    }
}
