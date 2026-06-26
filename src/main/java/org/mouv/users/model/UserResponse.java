package org.mouv.users.model;

import java.util.List;

public record UserResponse(String userId, String email, String phoneNumber, String status) {

    public static List<UserResponse> fromModels(List<UserEntity> userEntities){
        return userEntities.stream()
                .map(user-> fromModel(user))
                .toList();
    }

    public static UserResponse fromModel(UserEntity userEntity){
        return new UserResponse(userEntity.id.toString(), userEntity.email, userEntity.phoneNumber , userEntity.status.name());
    }
}
