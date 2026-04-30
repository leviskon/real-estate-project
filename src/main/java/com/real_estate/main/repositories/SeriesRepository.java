package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.Series;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeriesRepository extends JpaRepository<Series, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from series where id = :serId and (not is_deleted)"
    )
    Optional<Series> customFindById(@Param("serId") Long serId);

    @Query(
            nativeQuery = true,
            value = "select * from series where not is_deleted"
    )
    List<Series> customFindAll();
}
