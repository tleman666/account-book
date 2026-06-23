package com.example.accountbook.service;

import com.example.accountbook.dto.LoginDTO;
import com.example.accountbook.dto.RegisterDTO;
import com.example.accountbook.vo.UserVO;

public interface UserService {

    UserVO register(RegisterDTO dto);

    UserVO login(LoginDTO dto);
}
