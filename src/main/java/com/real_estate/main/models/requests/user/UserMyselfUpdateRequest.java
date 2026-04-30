package com.real_estate.main.models.requests.user;

import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserMyselfUpdateRequest {
    String fullName;
    String phoneNumber;
    String newPassword;
    String newPasswordRepeat;
}
