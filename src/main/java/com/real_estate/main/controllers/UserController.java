package com.real_estate.main.controllers;

import com.real_estate.main.models.requests.user.UserAuthRequest;
import com.real_estate.main.models.requests.user.UserCreateRequest;
import com.real_estate.main.models.requests.user.UserMyselfUpdateRequest;
import com.real_estate.main.models.requests.user.UserUpdateRequest;
import com.real_estate.main.services.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
public class UserController {
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserAuthRequest request){
        return new ResponseEntity<>(userService.login(request), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody UserCreateRequest request){
        return new ResponseEntity<>(userService.createUser(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserUpdateRequest request){
        return new ResponseEntity<>(userService.updateUser(id, request), HttpStatus.OK);
    }

    @PutMapping("/profile/update")
    public ResponseEntity<?> updateProfile(@RequestBody UserMyselfUpdateRequest request){
        return new ResponseEntity<>(userService.updateMyProfile(request), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id){
        return new ResponseEntity<>(userService.getDTOById(id), HttpStatus.OK);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(){
        return new ResponseEntity<>(userService.myProfile(), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUserById(@PathVariable Long id){
        return new ResponseEntity<>(userService.delete(id), HttpStatus.OK);
    }

    @GetMapping("/for-admin")
    public ResponseEntity<?> getAllUsersForAdmin(@RequestParam(defaultValue = "0", required = false) Integer page){
        return new ResponseEntity<>(userService.getAllForAdmin(page), HttpStatus.OK);
    }

    @GetMapping("/realtors")
    public ResponseEntity<?> getAllRealtors(@RequestParam(defaultValue = "0", required = false) Integer page){
        return new ResponseEntity<>(userService.getRealtors(page), HttpStatus.OK);
    }

    @GetMapping("/realtors-list")
    public ResponseEntity<?> getAllRealtors(){
        return new ResponseEntity<>(userService.getRealtors(), HttpStatus.OK);
    }
}
