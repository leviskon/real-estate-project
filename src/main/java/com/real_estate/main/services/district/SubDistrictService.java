package com.real_estate.main.services.district;

import com.real_estate.main.models.dtos.SubDistrictDTO;
import com.real_estate.main.models.entities.SubDistrict;
import com.real_estate.main.models.requests.district.SubDistrictCreateUpdateRequest;

import java.util.List;

public interface SubDistrictService {
    SubDistrictDTO create(SubDistrictCreateUpdateRequest request);
    SubDistrictDTO updateById(Long id, SubDistrictCreateUpdateRequest request);
    String delete(Long id);
    SubDistrict getEntityById(Long id);
    SubDistrictDTO getDtoById(Long id);
    List<SubDistrictDTO> getAll();
    List<SubDistrictDTO> getAllByDistrict(Long districtId);
}
