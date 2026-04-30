package com.real_estate.main.services.district.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.SubDistrictDTO;
import com.real_estate.main.models.entities.SubDistrict;
import com.real_estate.main.models.mappers.SubDistrictMapper;
import com.real_estate.main.models.requests.district.SubDistrictCreateUpdateRequest;
import com.real_estate.main.repositories.SubDistrictRepository;
import com.real_estate.main.services.district.DistrictService;
import com.real_estate.main.services.district.SubDistrictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubDistrictServiceImpl implements SubDistrictService {
    private final SubDistrictRepository subDistrictRepository;
    private final DistrictService districtService;

    @Override
    public SubDistrictDTO create(SubDistrictCreateUpdateRequest request) {
        SubDistrict subDistrict = SubDistrict.builder()
                .name(request.getName())
                .district(districtService.getEntityById(request.getDistrictId()))
                .build();
        return SubDistrictMapper.INSTANCE.toDto(subDistrictRepository.save(subDistrict));
    }

    @Override
    public SubDistrictDTO updateById(Long id, SubDistrictCreateUpdateRequest request) {
        SubDistrict subDistrict = getEntityById(id);
        boolean isUpdated = false;

        if (request.getName() != null){
            if (!request.getName().isEmpty() && !request.getName().equals(subDistrict.getName())){
                subDistrict.setName(request.getName());
                isUpdated = true;
            }
        }
        if (request.getDistrictId() != null){
            if (request.getDistrictId() != 0 && !request.getDistrictId().equals(subDistrict.getDistrict().getId())){
                subDistrict.setDistrict(districtService.getEntityById(request.getDistrictId()));
                isUpdated = true;
            }
        }

        if (!isUpdated){
            return SubDistrictMapper.INSTANCE.toDto(subDistrict);
        }
        return SubDistrictMapper.INSTANCE.toDto(subDistrictRepository.save(subDistrict));
    }

    @Override
    public String delete(Long id) {
        SubDistrict subDistrict = getEntityById(id);
        subDistrict.setIsDeleted(true);
        subDistrict.setDeleteDateTime(LocalDateTime.now());
        subDistrictRepository.save(subDistrict);

        return "Суб-район удален";
    }

    @Override
    public SubDistrict getEntityById(Long id) {
        return subDistrictRepository.customFindById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Суб-район не найден"));
    }

    @Override
    public SubDistrictDTO getDtoById(Long id) {
        return SubDistrictMapper.INSTANCE.toDto(getEntityById(id));
    }

    @Override
    public List<SubDistrictDTO> getAll() {
        return SubDistrictMapper.INSTANCE.toDtoList(subDistrictRepository.customFindAll());
    }

    @Override
    public List<SubDistrictDTO> getAllByDistrict(Long districtId) {
        return SubDistrictMapper.INSTANCE.toDtoList(subDistrictRepository.findAllByDistrict(districtId));
    }
}
