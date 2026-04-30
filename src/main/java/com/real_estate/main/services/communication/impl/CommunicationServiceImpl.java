package com.real_estate.main.services.communication.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.CommunicationDTO;
import com.real_estate.main.models.entities.Communication;
import com.real_estate.main.models.mappers.CommunicationMapper;
import com.real_estate.main.models.requests.communication.CommunicationCreateUpdateRequest;
import com.real_estate.main.repositories.CommunicationRepository;
import com.real_estate.main.services.communication.CommunicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CommunicationServiceImpl implements CommunicationService {
    private final CommunicationRepository communicationRepository;

    @Override
    public CommunicationDTO create(CommunicationCreateUpdateRequest request) {
        Communication communication = Communication.builder()
                .name(request.getName()).build();
        return CommunicationMapper.INSTANCE.toDto(communicationRepository.save(communication));
    }

    @Override
    public CommunicationDTO updateById(Long id, CommunicationCreateUpdateRequest request) {
        Communication communication = getEntityById(id);
        boolean isUpdated = false;
        if(request.getName() != null){
            if(!request.getName().isEmpty() && !request.getName().equals(communication.getName())){
                communication.setName(request.getName());
                isUpdated = true;
            }
        }
        if (isUpdated){
            return CommunicationMapper.INSTANCE.toDto(communicationRepository.save(communication));
        }else {
            return CommunicationMapper.INSTANCE.toDto(communication);
        }
    }

    @Override
    public String delete(Long id) {
        Communication communication = getEntityById(id);
        communication.setIsDeleted(true);
        communication.setDeleteDateTime(LocalDateTime.now());
        communicationRepository.save(communication);
        return String.format("Коммуникация %s удалена", communication.getName());
    }

    @Override
    public Communication getEntityById(Long id) {
        return communicationRepository.customFindById(id).orElseThrow(()-> new ResourceNotFoundException("Коммуникация не найдена!"));
    }

    @Override
    public CommunicationDTO getDtoById(Long id) {
        return CommunicationMapper.INSTANCE.toDto(getEntityById(id));
    }

    @Override
    public List<CommunicationDTO> getAll() {
        return CommunicationMapper.INSTANCE.toDtoList(communicationRepository.customFindAll());
    }
}
