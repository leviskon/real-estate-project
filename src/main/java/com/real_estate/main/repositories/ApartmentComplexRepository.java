package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.ApartmentComplex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApartmentComplexRepository extends JpaRepository<ApartmentComplex, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from apartment_complexes where id = :apComId and (not is_deleted)"
    )
    Optional<ApartmentComplex> customFindById(@Param("apComId") Long apComId);

    @Query(
            nativeQuery = true,
            value = "select * from apartment_complexes where not is_deleted order by name asc"
    )
    List<ApartmentComplex> customFindAll();
}
