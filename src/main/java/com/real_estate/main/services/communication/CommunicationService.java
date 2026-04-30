package com.real_estate.main.services.communication;

import com.real_estate.main.models.dtos.CommunicationDTO;
import com.real_estate.main.models.entities.Communication;
import com.real_estate.main.models.requests.communication.CommunicationCreateUpdateRequest;

import java.util.List;

public interface CommunicationService {
    CommunicationDTO create(CommunicationCreateUpdateRequest request);
    CommunicationDTO updateById(Long id, CommunicationCreateUpdateRequest request);
    String delete(Long id);
    Communication getEntityById(Long id);
    CommunicationDTO getDtoById(Long id);
    List<CommunicationDTO> getAll();
}
