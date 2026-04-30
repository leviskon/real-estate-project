package com.real_estate.main.services.realEstate.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.entities.RealEstateCommunication;
import com.real_estate.main.repositories.RealEstateCommunicationRepository;
import com.real_estate.main.services.realEstate.RealEstateCommunicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class RealEstateCommunicationServiceImpl implements RealEstateCommunicationService {
    private final RealEstateCommunicationRepository realEstateCommunicationRepository;

    @Override
    public String delete(Long id) {
        RealEstateCommunication realEstateCommunication = getEntityById(id);
        realEstateCommunicationRepository.delete(realEstateCommunication);
        return "Запись удалена";
    }

    @Override
    public RealEstateCommunication getEntityById(Long id) {
        return realEstateCommunicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Запись не найдена"));
    }
}