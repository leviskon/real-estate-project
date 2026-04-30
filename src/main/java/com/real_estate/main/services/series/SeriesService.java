package com.real_estate.main.services.series;

import com.real_estate.main.models.dtos.SeriesDTO;
import com.real_estate.main.models.entities.Series;
import com.real_estate.main.models.requests.series.SeriesCreateUpdateRequest;

import java.util.List;

public interface SeriesService {
    SeriesDTO create(SeriesCreateUpdateRequest request);
    SeriesDTO updateById(Long id, SeriesCreateUpdateRequest request);
    String delete(Long id);
    Series getEntityById(Long id);
    SeriesDTO getDtoById(Long id);
    List<SeriesDTO> getAll();
}
