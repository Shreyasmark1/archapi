package com.thegoweb.archapi.feature.user.dto;

import com.thegoweb.archapi.db.entity.UserEntity;
import com.thegoweb.archapi.shared.utils.JacksonUtil;

public record User(
        String userId,
        String fullName,
        String email,
        UserEntity.UserStatus userStatus,
        String createdAt
) {
    public UserEntity toEntity(){
        return JacksonUtil.mapToClass(this, UserEntity.class);
    }

    public static User toUser(UserEntity userEntity){
        return JacksonUtil.mapToClass(userEntity, User.class);
    }
}
