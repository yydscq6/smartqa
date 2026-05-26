package com.smartqa.service;

import com.smartqa.dto.LoginDTO;
import com.smartqa.dto.RegisterDTO;
import com.smartqa.vo.LoginVO;
import com.smartqa.vo.UserVO;

public interface UserService {

    LoginVO register(RegisterDTO dto);

    LoginVO login(LoginDTO dto);

    UserVO getCurrentUser();
}
