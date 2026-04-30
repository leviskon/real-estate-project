package com.real_estate.main.repositories;

import com.real_estate.main.models.entities.RealEstateCommunication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RealEstateCommunicationRepository extends JpaRepository<RealEstateCommunication, Long> {
}
