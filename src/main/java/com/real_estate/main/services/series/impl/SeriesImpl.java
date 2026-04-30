package com.real_estate.main.services.series.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.SeriesDTO;
import com.real_estate.main.models.entities.Series;
import com.real_estate.main.models.mappers.SeriesMapper;
import com.real_estate.main.models.requests.series.SeriesCreateUpdateRequest;
import com.real_estate.main.repositories.SeriesRepository;
import com.real_estate.main.services.series.SeriesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SeriesImpl implements SeriesService {

    private final SeriesRepository seriesRepository;
    @Override
    public SeriesDTO create(SeriesCreateUpdateRequest request) {
        Series series = Series.builder()
                .name(request.getName()).build();
        return SeriesMapper.INSTANCE.toDto(seriesRepository.save(series));
    }

    @Override
    public SeriesDTO updateById(Long id, SeriesCreateUpdateRequest request) {
        Series series = getEntityById(id);
        boolean isUpdated = false;
        if(request.getName() != null){
            if(!request.getName().isEmpty() && !request.getName().equals(series.getName())){
                series.setName(request.getName());
                isUpdated = true;
            }
        }
        if (isUpdated){
            return SeriesMapper.INSTANCE.toDto(seriesRepository.save(series));
        }else {
            return SeriesMapper.INSTANCE.toDto(series);
        }
    }

    @Override
    public String delete(Long id) {
        Series series = getEntityById(id);
        series.setIsDeleted(true);
        series.setDeleteDateTime(LocalDateTime.now());
        seriesRepository.save(series);
        return String.format("Серия %s удален", series.getName());
    }

    @Override
    public Series getEntityById(Long id) {
        return seriesRepository.customFindById(id).orElseThrow(()-> new ResourceNotFoundException("Серия не найдена!"));
    }

    @Override
    public SeriesDTO getDtoById(Long id) {
        return SeriesMapper.INSTANCE.toDto(getEntityById(id));
    }

    @Override
    public List<SeriesDTO> getAll() {
        return SeriesMapper.INSTANCE.toDtoList(seriesRepository.customFindAll());
    }
}
