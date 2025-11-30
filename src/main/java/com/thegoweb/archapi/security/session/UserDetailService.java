package com.thegoweb.archapi.security.session;

import com.thegoweb.archapi.db.entity.UserEntity;
import com.thegoweb.archapi.feature.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class UserDetailService implements UserDetailsService {

    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        try {

            UserEntity userEntity = userService.findUserByEmail(username, true);

            return new Session(userEntity);

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load user with id: " + username);
        }
    }
}
