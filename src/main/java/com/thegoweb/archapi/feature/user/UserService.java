package com.thegoweb.archapi.feature.user;

import com.thegoweb.archapi.db.entity.UserEntity;
import com.thegoweb.archapi.db.repo.UserRepository;
import com.thegoweb.archapi.feature.user.dto.User;
import com.thegoweb.archapi.shared.exception.ApiException;
import com.thegoweb.archapi.shared.utils.PasswordUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepo;

    public User getProfileDetails(long userRid){
        UserEntity userEntity = findUserByRid(userRid, true);
        return User.toUser(userEntity);
    }

    public UserEntity findUserByEmail(String email, boolean required) {
        UserEntity userEntity = userRepo.findByEmail(email);
        if (required && userEntity == null) throw ApiException.notFound("User not found with this mobile number!");
        return userEntity;
    }

    public UserEntity findUserById(String userId, boolean required){
        UserEntity userEntity = userRepo.findByUserId(userId);
        if (required && userEntity == null) throw ApiException.notFound("User not found with this id!");
        return userEntity;
    }

    public UserEntity findUserByRid(Long userRid, boolean required){
        UserEntity userEntity = userRepo.findByUserRid(userRid);
        if (required && userEntity == null) throw ApiException.notFound("User not found with this id!");
        return userEntity;
    }

    public UserEntity create(UserEntity userEntity, String password){
        userEntity.setPasswordHash(PasswordUtil.hash(password));
        return userRepo.save(userEntity);
    }
}
