package com.real_estate.main.services.user.impl;

import com.real_estate.main.models.entities.User;
import com.real_estate.main.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserFinderByEmailService {
    private final UserRepository userRepository;

    public User findByEmail(String email){
        return userRepository.findByEmail(email).orElse(null);
    }
}
