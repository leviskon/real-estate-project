package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.RealEstateImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RealEstateImageRepository extends JpaRepository<RealEstateImage, Long> {
    @Query(
            nativeQuery = true,
            value = "select case when count(rei) > 0 then true else false end " +
                    "from real_estate_images as rei " +
                    "where rei.src in (:imagesSrc)"
    )
    boolean hasRealEstateImages(@Param("imagesSrc")List<String> imagesSrc);
}