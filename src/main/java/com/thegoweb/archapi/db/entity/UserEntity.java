package com.thegoweb.archapi.db.entity;

import com.thegoweb.archapi.db.util.Auditable;
import com.thegoweb.archapi.shared.utils.StringUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Entity
@Table(name = "users")
@Getter
@Setter
public class UserEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_rid", unique = true, nullable = false)
    private long userRid;

    @Column(name = "user_id", unique = true, nullable = false)
    private String userId;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_status", nullable = false)
    private UserStatus userStatus;

    @Column(name = "user_roles", nullable = false)
    private String userRoles;

    public enum UserRoles {
        ADMIN,
        USER,
        PARTNER
    }

    public enum UserStatus {
        ENABLED,
        LOCKED
    }

    public List<UserRoles> getRolesList() {

        if (StringUtil.isEmpty(this.userRoles)) return Collections.emptyList();

        return Arrays.stream(this.userRoles.split(","))
                .map(String::trim) // Trim whitespace
                .map(name -> {
                    try {
                        return UserRoles.valueOf(name); // Attempt to convert
                    } catch (IllegalArgumentException e) {
                        return null; // Return null for invalid names
                    }
                })
                .filter(java.util.Objects::nonNull) // Filter out null values
                .collect(Collectors.toList());
    }

    public boolean isAdmin() {
        return getRolesList().contains(UserRoles.ADMIN);
    }
}