package com.thegoweb.archapi.db.entity;

import com.thegoweb.archapi.db.util.Auditable;
import com.thegoweb.archapi.shared.utils.JacksonUtil;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "otp_logs")
@Getter
@Setter
public class OtpLogEntity extends Auditable {

    public static final int OTP_EXPIRED = 1;
    public static final int OTP_NOT_EXPIRED = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ol_rid", unique = true, nullable = false)
    private long olRid;

    @Column(name = "ol_id", unique = true, nullable = false)
    private String olId;

    @Column(name = "otp", nullable = false)
    private String otp;

    @Column(name = "user_id")
    private long userRid;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "email")
    private String email;

    @Column(name = "password")
    private String password;

    @Column(name = "is_expired")
    private int isExpired = OTP_NOT_EXPIRED;

    @Column(name = "expires_at")
    private Instant expiresAt;

    public UserEntity toUser() {
        return JacksonUtil.mapToClass(this, UserEntity.class);
    }
}
