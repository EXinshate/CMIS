package com.cmis.system.service;

import com.cmis.common.api.Result;
import com.cmis.system.dto.ChangePasswordRequest;
import com.cmis.system.dto.LoginRequest;
import com.cmis.system.dto.LoginResponse;

public interface AuthService {
    Result<LoginResponse> login(LoginRequest req);

    Result<Void> changePassword(String username, ChangePasswordRequest req);
}