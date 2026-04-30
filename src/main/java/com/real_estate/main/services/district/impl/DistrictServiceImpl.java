package com.real_estate.main.services.district.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.DistrictDTO;
import com.real_estate.main.models.entities.District;
import com.real_estate.main.models.entities.SubDistrict;
import com.real_estate.main.models.mappers.DistrictMapper;
import com.real_estate.main.models.mappers.SubDistrictMapper;
import com.real_estate.main.models.requests.district.DistrictCreateUpdateRequest;
import com.real_estate.main.repositories.DistrictRepository;
import com.real_estate.main.services.district.DistrictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DistrictServiceImpl implements DistrictService {

    private final DistrictRepository districtRepository;

    @Override
    public DistrictDTO create(DistrictCreateUpdateRequest request) {
        District district = District.builder()
                .name(request.getName()).build();
        return DistrictMapper.INSTANCE.toDto(districtRepository.save(district));
    }

    @Override
    public DistrictDTO updateById(Long id, DistrictCreateUpdateRequest request) {
        District district = getEntityById(id);
        boolean isUpdated = false;
        if(request.getName() != null){
            if(!request.getName().isEmpty() && !request.getName().equals(district.getName())){
                district.setName(request.getName());
                isUpdated = true;
            }
        }
        if (isUpdated){
            return DistrictMapper.INSTANCE.toDto(districtRepository.save(district));
        }else {
            return DistrictMapper.INSTANCE.toDto(district);
        }
    }

    @Override
    public String delete(Long id) {
        District district = getEntityById(id);
        district.setIsDeleted(true);
        district.setDeleteDateTime(LocalDateTime.now());

        for (SubDistrict subDistrict : district.getSubDistricts()){
            subDistrict.setIsDeleted(true);
            subDistrict.setDeleteDateTime(LocalDateTime.now());
        }
        districtRepository.save(district);
        return String.format("Район %s удален", district.getName());
    }

    @Override
    public District getEntityById(Long id) {
        return districtRepository.customFindById(id).orElseThrow(()-> new ResourceNotFoundException("Район не найден!"));
    }

    @Override
    public DistrictDTO getDtoById(Long id) {
        District district = getEntityById(id);
        DistrictDTO districtDTO = DistrictMapper.INSTANCE.toDto(district);
        List<SubDistrict> subDistricts = district.getSubDistricts();
        if (subDistricts != null && !subDistricts.isEmpty()){
            districtDTO.setSubDistrictDTOS(SubDistrictMapper.INSTANCE.toDtoList(
                    subDistricts.stream()
                            .filter(subDistrict -> !subDistrict.getIsDeleted())
                            .collect(Collectors.toList())
            ));
        }
        return districtDTO;
    }

    @Override
    public List<DistrictDTO> getAll() {
        List<District> districts = districtRepository.customFindAll();
        List<DistrictDTO> districtDTOS = DistrictMapper.INSTANCE.toDtoList(districts);

        for (int i = 0; i < districts.size(); i++){
            District district = districts.get(i);
            List<SubDistrict> subDistricts = district.getSubDistricts();
            if (subDistricts != null && !subDistricts.isEmpty()){
                districtDTOS.get(i).setSubDistrictDTOS(SubDistrictMapper.INSTANCE.toDtoList(
                        subDistricts.stream()
                                .filter(subDistrict -> !subDistrict.getIsDeleted())
                                .collect(Collectors.toList())
                ));
            }
        }
        return districtDTOS;
    }
}
