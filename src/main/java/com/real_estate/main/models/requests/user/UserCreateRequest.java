package com.real_estate.main.models.requests.user;

import com.real_estate.main.models.enums.Role;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserCreateRequest {
    String fullName;
    String email;
    String password;
    String repeatPassword;
    String phoneNumber;
    Role role;
}
