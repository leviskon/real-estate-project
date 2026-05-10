package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.RealEstate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RealEstateRepository extends JpaRepository<RealEstate, Long> {
    @Query(
            nativeQuery = true,
            value = "select * from real_estates where id = :rsId and (not is_deleted)"
    )
    Optional<RealEstate> customFindById(@Param("rsId") Long rsId);


    // TODO: 11.08.2023 add Agent to Filter
    @Query(
            nativeQuery = true,
            value = "select re.* from real_estates as re " +
                    "left join series s on re.series_id = s.id " +
                    "left join apartment_complexes ac on re.apartment_complex_id = ac.id " +
                    "left join sub_districts sd on re.sub_district_id = sd.id " +
                    "left join districts d on sd.district_id = d.id " +
                    "where (:reType is null or re.type = :reType) " +
                    "and (:dealType is null or re.deal_type = :dealType) " +
                    "and (0 in (:subDistricts) or re.sub_district_id in (:subDistricts)) " +
                    "and (:minPrice is null or :minPrice <= re.price) " +
                    "and (:maxPrice is null or re.price <= :maxPrice) " +
                    "and (0 in (:rSeries) or re.series_id in (:rSeries)) " +
                    "and (0 in (:apartmentComplexes) or re.apartment_complex_id in (:apartmentComplexes)) " +
                    "and (:minPlotArea is null or :minPlotArea <= re.plot_area) " +
                    "and (:maxPlotArea is null or re.plot_area <= :maxPlotArea) " +
                    "and (0 in (:roomsAmount) or re.rooms_amount in (:roomsAmount)) " +
                    "and ('' in (:commercialTypes) or re.commercial_real_estate_type in (:commercialTypes)) " +
                    "and (:minArea is null or :minArea <= re.area) " +
                    "and (:maxArea is null or re.area <= :maxArea) " +
                    "and ('' in (:states) or re.state in (:states)) " +
                    "and (:searchText is null or " +
                    "     lower(re.description) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(re.address) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(s.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(ac.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(sd.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(d.name) like lower(concat('%', :searchText, '%'))) " +
                    "and (:isDeleted is null or re.is_deleted = :isDeleted) " +
                    "and (:realtorId is null or re.realtor_id = :realtorId) " +
                    "group by re.id " +
                    "order by case when :columnName = 'price' then re.price else re.id end desc"
    )
    Page<RealEstate> findAllByFilteringDesc(
            @Param("reType") String reType,
            @Param("dealType") String dealType,
            @Param("subDistricts")List<Long> subDistricts,
            @Param("minPrice") Float minPrice,
            @Param("maxPrice") Float maxPrice,
            @Param("rSeries") List<Long> series,
            @Param("apartmentComplexes") List<Long> apartmentComplexes,
            @Param("commercialTypes") List<String> commercialTypes,
            @Param("roomsAmount") List<Integer> roomsAmount,
            @Param("states") List<String> states,
            @Param("minArea") Float minArea,
            @Param("maxArea") Float maxArea,
            @Param("minPlotArea") Float minPlotArea,
            @Param("maxPlotArea") Float maxPlotArea,
            @Param("searchText") String searchText,
            @Param("isDeleted") Boolean isDeleted,
            @Param("columnName") String columnName,
            @Param("realtorId") Long realtorId,
            Pageable pageable
    );

    @Query(
            nativeQuery = true,
            value = "select re.* from real_estates as re " +
                    "left join series s on re.series_id = s.id " +
                    "left join apartment_complexes ac on re.apartment_complex_id = ac.id " +
                    "left join sub_districts sd on re.sub_district_id = sd.id " +
                    "left join districts d on sd.district_id = d.id " +
                    "where (:reType is null or re.type = :reType) " +
                    "and (:dealType is null or re.deal_type = :dealType) " +
                    "and (0 in (:subDistricts) or re.sub_district_id in (:subDistricts)) " +
                    "and (:minPrice is null or :minPrice <= re.price) " +
                    "and (:maxPrice is null or re.price <= :maxPrice) " +
                    "and (0 in (:rSeries) or re.series_id in (:rSeries)) " +
                    "and (0 in (:apartmentComplexes) or re.apartment_complex_id in (:apartmentComplexes)) " +
                    "and (:minPlotArea is null or :minPlotArea <= re.plot_area) " +
                    "and (:maxPlotArea is null or re.plot_area <= :maxPlotArea) " +
                    "and (0 in (:roomsAmount) or re.rooms_amount in (:roomsAmount)) " +
                    "and ('' in (:commercialTypes) or re.commercial_real_estate_type in (:commercialTypes)) " +
                    "and (:minArea is null or :minArea <= re.area) " +
                    "and (:maxArea is null or re.area <= :maxArea) " +
                    "and ('' in (:states) or re.state in (:states)) " +
                    "and (:searchText is null or " +
                    "     lower(re.description) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(re.address) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(s.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(ac.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(sd.name) like lower(concat('%', :searchText, '%')) or " +
                    "     lower(d.name) like lower(concat('%', :searchText, '%'))) " +
                    "and (:isDeleted is null or re.is_deleted = :isDeleted) " +
                    "and (:realtorId is null or re.realtor_id = :realtorId) " +
                    "group by re.id " +
                    "order by case when :columnName = 'price' then re.price else re.id end asc"
    )
    Page<RealEstate> findAllByFilteringAsc(
            @Param("reType") String reType,
            @Param("dealType") String dealType,
            @Param("subDistricts")List<Long> subDistricts,
            @Param("minPrice") Float minPrice,
            @Param("maxPrice") Float maxPrice,
            @Param("rSeries") List<Long> series,
            @Param("apartmentComplexes") List<Long> apartmentComplexes,
            @Param("commercialTypes") List<String> commercialTypes,
            @Param("roomsAmount") List<Integer> roomsAmount,
            @Param("states") List<String> states,
            @Param("minArea") Float minArea,
            @Param("maxArea") Float maxArea,
            @Param("minPlotArea") Float minPlotArea,
            @Param("maxPlotArea") Float maxPlotArea,
            @Param("searchText") String searchText,
            @Param("isDeleted") Boolean isDeleted,
            @Param("columnName") String columnName,
            @Param("realtorId") Long realtorId,
            Pageable pageable
    );

    @Query(
            nativeQuery = true,
            value = "SELECT CASE WHEN COUNT(re) > 0 THEN true ELSE false END " +
                    "FROM real_estates re " +
                    "WHERE (re.sub_district_id = :subDistrict AND re.owner_full_name = :ownerFullName AND re.owner_phone = :ownerPhone AND " +
                    "re.type = :reType) AND " +
                    "(:roomsAmount IS NULL OR re.rooms_amount = :roomsAmount) AND (:floor IS NULL OR re.floor = :floor) AND " +
                    "(:rSeries IS NULL OR re.series_id = :rSeries) AND " +
                    "(:area IS NULL OR re.area = :area) AND " +
                    "(:plotArea IS NULL OR re.plot_area = :plotArea)"
    )
    boolean isRealEstateAlreadyExisted(
            @Param("subDistrict") Long subDistrict,
            @Param("ownerFullName") String ownerFullName,
            @Param("ownerPhone") String ownerPhone,
            @Param("roomsAmount") Integer roomsAmount,
            @Param("floor") Integer floor,
            @Param("reType") String reType,
            @Param("rSeries") Long rSeries,
            @Param("area") Float area,
            @Param("plotArea") Float plotArea
    );
}
