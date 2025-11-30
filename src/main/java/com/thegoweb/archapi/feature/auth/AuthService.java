package com.thegoweb.archapi.feature.auth;

import com.thegoweb.archapi.db.entity.OtpLogEntity;
import com.thegoweb.archapi.db.entity.UserEntity;
import com.thegoweb.archapi.db.repo.OtpLogRepository;
import com.thegoweb.archapi.feature.auth.dto.*;
import com.thegoweb.archapi.feature.user.UserService;
import com.thegoweb.archapi.security.component.TokenProvider;
import com.thegoweb.archapi.security.dto.AccessToken;
import com.thegoweb.archapi.security.dto.RefreshToken;
import com.thegoweb.archapi.security.session.Session;
import com.thegoweb.archapi.shared.exception.ApiException;
import com.thegoweb.archapi.shared.utils.OtpUtil;
import com.thegoweb.archapi.shared.utils.StringUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Value("${app.is-prod}")
    private Boolean isProd;

    private final UserService userService;
    private final TokenProvider tokenProvider;
    private final OtpLogRepository otpLogRepository;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(Login body){

        UserEntity userEntity = userService.findUserByEmail(body.email(), true);

        Session session = doUsernamePasswordAuthentication(body.email(), body.password());

        // TODO: additional validation with otp

        return _generateAccessToken(userEntity, true);
    }

    public AuthResponse register(Register body) {

        UserEntity userEntity = userService.findUserByEmail(body.email(), false);

        if (userEntity != null) throw ApiException.badRequest("User with this email already exists!");

        OtpLogEntity log = new OtpLogEntity();

        log.setOlId(StringUtil.generateUUID());
        log.setOtp(String.valueOf(OtpUtil.generateOTP(isProd)));
        log.setExpiresAt(Instant.now().plusMillis(tokenProvider.getTransactionTokenExpirationMs()));

        // storing all required details to add to user table
        log.setFullName(body.fullName());
        log.setEmail(body.email());
        log.setPassword(body.password());

        otpLogRepository.save(log);

        // TODO: send otp to email

        TransactionToken transactionToken = new TransactionToken(log.getOlId());

        String token = tokenProvider.generateTransactionToken(transactionToken);
        return new AuthResponse("", "", token);
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtp body) {

        TransactionToken transactionToken = tokenProvider.extractTransactionToken(body.transactionToken());
        if (transactionToken == null) throw ApiException.badRequest("OTP expired please try again");

        OtpLogEntity otpLogEntity = otpLogRepository.findByOlId(transactionToken.tokenId());
        if (otpLogEntity == null) throw ApiException.badRequest("Invalid OTP!");
        if (otpLogEntity.getIsExpired() == OtpLogEntity.OTP_EXPIRED) throw ApiException.badRequest("OTP Expired!");
        if (Instant.now().isAfter(otpLogEntity.getExpiresAt())) throw ApiException.badRequest("OTP Expired!"); // TODO: mark otp expired in db?
        if (!otpLogEntity.getOtp().equals(body.otp())) throw ApiException.badRequest("Invalid OTP!");

        otpLogEntity.setIsExpired(OtpLogEntity.OTP_EXPIRED);
        otpLogEntity.setPassword(null);

        otpLogRepository.save(otpLogEntity);

        UserEntity userEntity;

        if (otpLogEntity.getUserRid() == 0) {
            userEntity = userService.create(otpLogEntity.toUser(), otpLogEntity.getPassword());
        } else {
            userEntity = userService.findUserByRid(otpLogEntity.getUserRid(), true);
        }

        return _generateAccessToken(userEntity, true);
    }

    public AuthResponse refreshAccessToken(RefreshAuth body, HttpServletRequest request) {

        RefreshToken refreshToken = tokenProvider.extractRefreshToken(body.refreshToken());

        if (refreshToken == null) {
            throw new BadCredentialsException("Bad credentials: You are not allowed to access this resource");
        }

        UserEntity userEntity = userService.findUserById(refreshToken.userId(), true);

        return _generateAccessToken(userEntity, true);
    }

    public AuthResponse _generateAccessToken(UserEntity userEntity, boolean genRefreshTkn) {

        if (userEntity.getUserStatus() != UserEntity.UserStatus.LOCKED) {
            throw new BadCredentialsException("Your account is disabled please contact support!");
        }

        AccessToken accessToken = new AccessToken(userEntity.getUserId(), userEntity.getFullName());
        RefreshToken refreshToken = new RefreshToken(userEntity.getUserId(), userEntity.getFullName());

        String accessTkn = tokenProvider.generateAccessToken(accessToken);
        String refreshTkn = "";

        if (genRefreshTkn) refreshTkn = tokenProvider.generateRefreshToken(refreshToken);

        return new AuthResponse(accessTkn, refreshTkn, "");
    }

    public Session doUsernamePasswordAuthentication(String username, String password) {
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                username, password
        );

        Authentication authentication = authenticationManager.authenticate(authenticationToken);

        if (authentication.getPrincipal() == null) throw new RuntimeException("Something went wrong");

        return (Session) authentication.getPrincipal();
    }
}
