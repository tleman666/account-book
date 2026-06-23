package com.example.accountbook.controller;

import com.example.accountbook.common.Result;
import com.example.accountbook.common.SessionConstants;
import com.example.accountbook.dto.LoginDTO;
import com.example.accountbook.dto.RegisterDTO;
import com.example.accountbook.service.UserService;
import com.example.accountbook.vo.UserVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.success(userService.register(dto));
    }

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        UserVO userVO = userService.login(dto);
        HttpSession session = request.getSession(true);
        session.setAttribute(SessionConstants.USER_ID, userVO.getId());
        session.setAttribute(SessionConstants.ROLE, userVO.getRole());
        return Result.success(userVO);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.success();
    }
}
