package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.RealEstateChangesHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RealEstateHistoryChangesRepository extends JpaRepository<RealEstateChangesHistory, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from real_estate_changes_histories order by id desc"
    )
    Page<RealEstateChangesHistory> customFindAll(Pageable pageable);
}