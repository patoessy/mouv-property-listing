package org.mouv.users.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class UserEntity {
    public UUID id;
    @NotNull
    @NotBlank
    public String fullnames;
    @NotNull
    @NotBlank
    public String email;
    @NotNull
    @NotBlank
    public String phoneNumber;
    @NotNull
    @NotBlank
    public String gender;

    public UserStatus status = UserStatus.UN_APPROVED;

    @NotNull
    @NotBlank
    @Size(min = 6, max = 20)
    public String password;

    
}
