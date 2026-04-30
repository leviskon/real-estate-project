package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.SubDistrict;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubDistrictRepository extends JpaRepository<SubDistrict, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from sub_districts where id = :subDisId and (not is_deleted) order by name"
    )
    Optional<SubDistrict> customFindById(@Param("subDisId") Long disId);

    @Query(
            nativeQuery = true,
            value = "select * from sub_districts where not is_deleted order by name"
    )
    List<SubDistrict> customFindAll();

    @Query(
            nativeQuery = true,
            value = """
                    select * from sub_districts as sub_dis 
                    inner join districts as dis on sub_dis.district_id = dis.id 
                    where dis.id = :disId and ((not dis.is_deleted) and (not sub_dis.is_deleted)) order by sub_dis.name
                    """
    )
    List<SubDistrict> findAllByDistrict(@Param("disId") Long disId);
}
