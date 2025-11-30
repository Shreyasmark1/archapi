package com.thegoweb.archapi.feature.user;

import com.thegoweb.archapi.feature.user.dto.User;
import com.thegoweb.archapi.security.session.UserSession;
import com.thegoweb.archapi.shared.model.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/me")
    public ApiResponse<Object> getProfileDetails(){
        User user = userService.getProfileDetails(UserSession.getUserRid());
        return ApiResponse.success(Map.of("profile", user));
    }
}
