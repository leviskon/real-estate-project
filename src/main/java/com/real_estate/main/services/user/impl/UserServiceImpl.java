package com.real_estate.main.services.user.impl;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.real_estate.main.exceptions.impl.AdminCantBeReachedException;
import com.real_estate.main.exceptions.impl.PasswordNotMatchingException;
import com.real_estate.main.exceptions.impl.ResourceDuplicateException;
import com.real_estate.main.exceptions.impl.ResourceNotFoundException;
import com.real_estate.main.models.dtos.UserAuthDTO;
import com.real_estate.main.models.dtos.UserDTO;
import com.real_estate.main.models.dtos.UserDetailDTO;
import com.real_estate.main.models.entities.RealEstate;
import com.real_estate.main.models.entities.User;
import com.real_estate.main.models.enums.Role;
import com.real_estate.main.models.mappers.UserMapper;
import com.real_estate.main.models.requests.user.UserAuthRequest;
import com.real_estate.main.models.requests.user.UserCreateRequest;
import com.real_estate.main.models.requests.user.UserMyselfUpdateRequest;
import com.real_estate.main.models.requests.user.UserUpdateRequest;
import com.real_estate.main.repositories.RealEstateRepository;
import com.real_estate.main.repositories.UserRepository;
import com.real_estate.main.services.user.UserService;
import com.real_estate.main.utils.KyrgyzPhoneValidator;
import com.real_estate.main.utils.PasswordValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserFinderByEmailService userFinderByEmailService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final RealEstateRepository realEstateRepository;
    private static final Algorithm algorithm = Algorithm.HMAC256("secret".getBytes());


    @Override
    public UserAuthDTO login(UserAuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserDetailDTO userDetailDTO = (UserDetailDTO) authentication.getPrincipal();
        Collection<GrantedAuthority> claim = (Collection<GrantedAuthority>) userDetailDTO.getAuthorities();
        List<String> grantedAuthorities = claim.stream().map(GrantedAuthority::getAuthority).collect(Collectors.toList());

        String accessToken = JWT.create()
                .withSubject(userDetailDTO.getUsername())
                .withExpiresAt(new Date(System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1)))
                .withIssuer("http:localhost:8080/sign-in")
                .withClaim("roles", grantedAuthorities)
                .sign(algorithm);

        User user = userDetailDTO.getUser();
        return new UserAuthDTO(accessToken, user.getEmail(), user.getFullName(), user.getPhoneNumber(), user.getRole().name());
    }

    @Override
    public UserDTO createUser(UserCreateRequest request) {
        User user = userFinderByEmailService.findByEmail(request.getEmail());
        if (user != null){
            throw new ResourceDuplicateException("Пользователь " + request.getEmail() + " уже существует");
        }

        if (!request.getPassword().equals(request.getRepeatPassword())){
            throw new PasswordNotMatchingException("Пароли не совпадают");
        }

        PasswordValidator.checkPassword(request.getPassword());
        KyrgyzPhoneValidator.checkPhoneNumber(request.getPhoneNumber());

        User me = getMySelf();
        Role role;
        if (me.getRole() == Role.ADMIN){
            role = request.getRole();
        }
        else {
            role = Role.AGENT;
        }

        user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .phoneNumber(request.getPhoneNumber())
                .role(role == null ? Role.AGENT : role)
                .build();
        return UserMapper.INSTANCE.toDto(userRepository.save(user));
    }

    @Override
    public UserDTO updateUser(Long id, UserUpdateRequest request) {
        User user = getEntityById(id);
        boolean isUpdated = false;
        if (request.getRole() != null){
            if (user.getRole() != request.getRole()){
                if (request.getRole() != Role.ADMIN){
                    //TODO need to add validation to check if only one head user
                    user.setRole(request.getRole());
                    isUpdated = true;
                }
            }
        }
        if (!isUpdated) {
            return UserMapper.INSTANCE.toDto(user);
        }
        return UserMapper.INSTANCE.toDto(userRepository.save(user));
    }

    @Transactional
    @Override
    public String delete(Long id) {
        User me = getMySelf();
        User user = getEntityById(id);

        if (me.getRole() == Role.ADMIN){
            user.setIsDeleted(true);
            user.setDeleteDateTime(LocalDateTime.now());
            userRepository.save(user);
        }
        else {
            if (user.getRole() != Role.HEAD){
                user.setIsDeleted(true);
                user.setDeleteDateTime(LocalDateTime.now());
                userRepository.save(user);

                List<RealEstate> realEstates = user.getRealEstates();
                if (realEstates != null && !realEstates.isEmpty()){
                    for (RealEstate realEstate : realEstates){
                        realEstate.setRealtor(me);
                        realEstateRepository.save(realEstate);
                    }
                }
            }
        }

        return "Пользователь " + user.getFullName() + " удален";
    }

    @Override
    public UserDTO getDTOById(Long id) {
        return UserMapper.INSTANCE.toDto(getEntityById(id));
    }

    @Override
    public User getEntityById(Long id) {
        User user = userRepository.customFindById(id).orElseThrow(() -> new ResourceNotFoundException("Пользователь " + id + " не найден"));

        if (user.getRole() == Role.ADMIN){
            throw new AdminCantBeReachedException("Нельзя выбрать админа");
        }
        return user;
    }

    @Override
    public Map<String, Object> getAllForAdmin(Integer page) {
        Page<User> usersPage = userRepository.customFindAllForAdmin(PageRequest.of(page, 20));

        Map<String, Object> response = new HashMap<>();
        response.put("users", UserMapper.INSTANCE.toDtoList(usersPage.getContent()));
        response.put("currentPage", usersPage.getNumber());
        response.put("totalItems", usersPage.getTotalElements());
        response.put("totalPages", usersPage.getTotalPages());

        return response;
    }

    @Override
    public Map<String, Object> getRealtors(Integer page) {
        Page<User> usersPage = userRepository.customFindAllRealtors(PageRequest.of(page, 20));

        Map<String, Object> response = new HashMap<>();
        response.put("users", UserMapper.INSTANCE.toDtoList(usersPage.getContent()));
        response.put("currentPage", usersPage.getNumber());
        response.put("totalItems", usersPage.getTotalElements());
        response.put("totalPages", usersPage.getTotalPages());

        return response;
    }

    @Override
    public List<UserDTO> getRealtors() {
        return UserMapper.INSTANCE.toDtoList(userRepository.customFindAllRealtors());
    }

    @Override
    public User getMySelf() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println((String) authentication.getPrincipal());
        return ((UserDetailDTO) userDetailsService.loadUserByUsername((String) authentication.getPrincipal())).getUser();
    }

    @Override
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    @Override
    public UserDTO myProfile() {
        return UserMapper.INSTANCE.toDto(getMySelf());
    }

    @Override
    public UserDTO updateMyProfile(UserMyselfUpdateRequest request) {
        User me = getMySelf();
        boolean isUpdated = false;
        if (request.getFullName() != null){
            if (!request.getFullName().isEmpty() && !request.getFullName().equals(me.getFullName())){
                me.setFullName(request.getFullName());
                isUpdated = true;
            }
        }
        if (request.getPhoneNumber() != null){
            if (!request.getPhoneNumber().isEmpty() && !request.getPhoneNumber().equals(me.getPhoneNumber())){
                me.setPhoneNumber(request.getPhoneNumber());
                isUpdated = true;
            }
        }
        if (request.getNewPassword() != null && request.getNewPasswordRepeat() != null){
            if (!request.getNewPassword().equals(request.getNewPasswordRepeat())){
                throw new PasswordNotMatchingException("Пароль не совпадает");
            }

            PasswordValidator.checkPassword(request.getNewPassword());
            me.setPassword(passwordEncoder.encode(request.getNewPassword()));
            isUpdated = true;
        }

        if (!isUpdated){
            return UserMapper.INSTANCE.toDto(me);
        }
        else return UserMapper.INSTANCE.toDto(userRepository.save(me));
    }
}
