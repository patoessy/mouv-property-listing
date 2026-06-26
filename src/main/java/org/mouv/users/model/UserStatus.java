package org.mouv.users.model;

import java.util.Arrays;

public enum UserStatus {
    UN_APPROVED,
    APPROVED,
    DELETED,
    ARCHIVED;

    public static UserStatus fromValue(String value){
        return Arrays.stream(org.mouv.users.model.UserStatus.values())
                .filter(userStatus -> userStatus.name().equals(value))
                .findAny()
                .orElse(null);
    }
}
