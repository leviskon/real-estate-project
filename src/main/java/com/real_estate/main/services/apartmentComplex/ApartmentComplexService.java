package com.real_estate.main.services.apartmentComplex;

import com.real_estate.main.models.dtos.ApartmentComplexDTO;
import com.real_estate.main.models.entities.ApartmentComplex;
import com.real_estate.main.models.requests.apartmentComplex.ApartmentComplexCreateUpdateRequest;

import java.util.List;

public interface ApartmentComplexService {
    ApartmentComplexDTO create(ApartmentComplexCreateUpdateRequest request);
    ApartmentComplexDTO updateById(Long id, ApartmentComplexCreateUpdateRequest request);
    String delete(Long id);
    ApartmentComplex getEntityById(Long id);
    ApartmentComplexDTO getDtoById(Long id);
    List<ApartmentComplexDTO> getAll();
}
