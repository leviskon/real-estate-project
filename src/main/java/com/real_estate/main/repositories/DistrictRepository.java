package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistrictRepository extends JpaRepository <District, Long>{

    @Query(
            nativeQuery = true,
            value = "select * from districts where id = :disId and (not is_deleted)"
    )
    Optional<District> customFindById(@Param("disId") Long disId);

    @Query(
            nativeQuery = true,
            value = "select * from districts where not is_deleted"
    )
    List<District> customFindAll();
}
