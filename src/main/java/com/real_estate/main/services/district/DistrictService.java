package com.real_estate.main.services.district;

import com.real_estate.main.models.dtos.DistrictDTO;
import com.real_estate.main.models.entities.District;
import com.real_estate.main.models.requests.district.DistrictCreateUpdateRequest;

import java.util.List;

public interface DistrictService {

    DistrictDTO create(DistrictCreateUpdateRequest request);
    DistrictDTO updateById(Long id, DistrictCreateUpdateRequest request);
    String delete(Long id);
    District getEntityById(Long id);
    DistrictDTO getDtoById(Long id);
    List<DistrictDTO> getAll();
}
