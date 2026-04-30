package com.real_estate.main.services.realEstate;

import com.real_estate.main.models.entities.RealEstateCommunication;

public interface RealEstateCommunicationService {
    String delete(Long id);

    RealEstateCommunication getEntityById(Long id);
}
