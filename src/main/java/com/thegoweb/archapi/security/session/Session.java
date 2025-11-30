package com.thegoweb.archapi.security.session;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.thegoweb.archapi.db.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
public class Session implements UserDetails {

    @Getter
    private long userRid;
    @Getter
    private String userId;
    @Getter
    private String email;
    @Getter
    private UserEntity.UserStatus userStatus;
    @JsonIgnore
    private List<GrantedAuthority> authorities;
    private String passwordHash;

    public Session(UserEntity userEntity) {
        this.userRid = userEntity.getUserRid();
        this.userId = userEntity.getUserId();
        this.userStatus = userEntity.getUserStatus();
        this.authorities = Arrays.stream(userEntity.getUserRoles().split(","))
                .map(String::trim)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        this.passwordHash = userEntity.getPasswordHash();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonLocked() {
        return userStatus != UserEntity.UserStatus.LOCKED;
    }

    @Override
    public boolean isEnabled() {
        return userStatus == UserEntity.UserStatus.ENABLED;
    }
}
