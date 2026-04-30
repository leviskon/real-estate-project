package com.real_estate.main.services.user.impl;

import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.UserDetailDTO;
import com.real_estate.main.models.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserFinderByEmailService userFinderByEmailService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userFinderByEmailService.findByEmail(username);
        if (user == null){
            throw new ResourceNotFoundException("Пользователь " + username + " не найден");
        }
        return new UserDetailDTO(userFinderByEmailService.findByEmail(username));
    }
}
