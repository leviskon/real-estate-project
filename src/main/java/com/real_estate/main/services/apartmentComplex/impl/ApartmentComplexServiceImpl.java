package com.real_estate.main.services.apartmentComplex.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.ApartmentComplexDTO;
import com.real_estate.main.models.entities.ApartmentComplex;
import com.real_estate.main.models.mappers.ApartmentComplexMapper;
import com.real_estate.main.models.requests.apartmentComplex.ApartmentComplexCreateUpdateRequest;
import com.real_estate.main.repositories.ApartmentComplexRepository;
import com.real_estate.main.services.apartmentComplex.ApartmentComplexService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ApartmentComplexServiceImpl implements ApartmentComplexService {

    private final ApartmentComplexRepository apartmentComplexRepository;

    @Override
    public ApartmentComplexDTO create(ApartmentComplexCreateUpdateRequest request) {
        ApartmentComplex apartmentComplex = ApartmentComplex.builder()
                .name(request.getName()).build();
        return ApartmentComplexMapper.INSTANCE.toDto(apartmentComplexRepository.save(apartmentComplex));
    }

    @Override
    public ApartmentComplexDTO updateById(Long id, ApartmentComplexCreateUpdateRequest request) {
        ApartmentComplex apartmentComplex = getEntityById(id);
        boolean isUpdated = false;
        if(request.getName() != null){
            if(!request.getName().isEmpty() && !request.getName().equals(apartmentComplex.getName())){
                apartmentComplex.setName(request.getName());
                isUpdated = true;
            }
        }
        if (isUpdated){
            return ApartmentComplexMapper.INSTANCE.toDto(apartmentComplexRepository.save(apartmentComplex));
        }else {
            return ApartmentComplexMapper.INSTANCE.toDto(apartmentComplex);
        }
    }

    @Override
    public String delete(Long id) {
        ApartmentComplex apartmentComplex = getEntityById(id);
        apartmentComplex.setIsDeleted(true);
        apartmentComplex.setDeleteDateTime(LocalDateTime.now());
        apartmentComplexRepository.save(apartmentComplex);
        return String.format("Жилой комплекс %s удален", apartmentComplex.getName());
    }

    @Override
    public ApartmentComplex getEntityById(Long id) {
        return apartmentComplexRepository.customFindById(id).orElseThrow(()-> new ResourceNotFoundException("Жилой комплекс не найден!"));

    }

    @Override
    public ApartmentComplexDTO getDtoById(Long id) {
        return ApartmentComplexMapper.INSTANCE.toDto(getEntityById(id));
    }

    @Override
    public List<ApartmentComplexDTO> getAll() {
        return ApartmentComplexMapper.INSTANCE.toDtoList(apartmentComplexRepository.customFindAll());
    }
}
