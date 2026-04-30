package com.real_estate.main.services.user;

import com.real_estate.main.models.dtos.UserAuthDTO;
import com.real_estate.main.models.dtos.UserDTO;
import com.real_estate.main.models.entities.User;
import com.real_estate.main.models.requests.user.UserAuthRequest;
import com.real_estate.main.models.requests.user.UserCreateRequest;
import com.real_estate.main.models.requests.user.UserMyselfUpdateRequest;
import com.real_estate.main.models.requests.user.UserUpdateRequest;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

public interface UserService {
    UserAuthDTO login(UserAuthRequest request);
    UserDTO createUser(UserCreateRequest request);
    UserDTO updateUser(Long id, UserUpdateRequest request);
    String delete(Long id);
    UserDTO getDTOById(Long id);
    User getEntityById(Long id);
    Map<String, Object> getAllForAdmin(Integer page);
    Map<String, Object> getRealtors(Integer page);
    List<UserDTO> getRealtors();
    User getMySelf();
    Authentication getAuthentication();
    UserDTO myProfile();
    UserDTO updateMyProfile(UserMyselfUpdateRequest request);
}
