package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.Communication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommunicationRepository extends JpaRepository<Communication, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from communications where id = :comId and (not is_deleted)"
    )
    Optional<Communication> customFindById(@Param("comId") Long comId);

    @Query(
            nativeQuery = true,
            value = "select * from communications where not is_deleted"
    )
    List<Communication> customFindAll();
}
