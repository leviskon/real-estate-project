package com.real_estate.main.services.realEstate;

import com.real_estate.main.models.dtos.RealEstateDTO;
import com.real_estate.main.models.entities.RealEstate;
import com.real_estate.main.models.requests.realEstate.RealEstateCreateRequest;
import com.real_estate.main.models.requests.realEstate.RealEstateUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

public interface RealEstateService {
    RealEstateDTO create(RealEstateCreateRequest request, MultipartFile[] images);

    RealEstateDTO updateById(Long id, RealEstateUpdateRequest request, MultipartFile[] images);
    String deleteRealEstateImage(Long realEstateId, Long imageId);
    String deleteFromDb(Long id);
    InputStream getImage(Long realEstateId, String filename);

    String delete(Long id);

    String resume(Long id);

    RealEstate getEntityById(Long id);

    RealEstate findEntityById(Long id);

    RealEstateDTO getDtoById(Long id);
    RealEstateDTO getDtoByIdForEmployee(Long id);

    Long countRecords(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            String search,
            Integer page,
            Boolean isDeleted,
            String columnName,
            String orderType,
            Long realtorId,
            Boolean isMy
    );

    Map<String, Object> getAll(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            String search,
            Integer page,
            Boolean isDeleted,
            String columnName,
            String orderType,
            Long realtorId
    );

    Map<String, Object> getMyRealEstate(
            String type,
            String dealType,
            List<Long> subDistricts,
            Float minPrice,
            Float maxPrice,
            List<Long> series,
            List<Long> apartmentComplexes,
            List<Integer> roomsAmount,
            List<String> commercialRealEstateTypes,
            List<String> realEstateStates,
            Float minArea, Float maxArea,
            Float minPlotArea,
            Float maxPlotArea,
            String search,
            Integer page,
            Boolean isDeleted,
            String columnName,
            String orderType
    );

    Map<String, Object> getHistoryChanges(Integer page);
}