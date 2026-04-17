package com.recruit.project.system.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.recruit.project.system.domain.dto.LoginDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 认证控制器集成测试
 * 
 * 测试覆盖：
 * 1. 登录接口
 * 2. 获取验证码
 * 3. 获取用户信息
 * 4. 登出接口
 * 
 * @author recruit-system
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("认证控制器集成测试")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("获取验证码 - 成功")
    void getCaptcha_ShouldReturnCaptchaImage() throws Exception {
        mockMvc.perform(get("/auth/captcha"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.uuid").exists())
                .andExpect(jsonPath("$.data.img").exists());
    }

    @Test
    @DisplayName("登录 - 缺少必填参数")
    void login_WithoutRequiredParams_ShouldFail() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        // 缺少 password

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("登录 - 用户名或密码错误")
    void login_WithInvalidCredentials_ShouldFail() throws Exception {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("wrongpassword");
        loginDTO.setCode("1234");
        loginDTO.setUuid("test-uuid");

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    @DisplayName("获取用户信息 - 未认证")
    void getInfo_WithoutAuth_ShouldReturn401() throws Exception {
        mockMvc.perform(get("/auth/getInfo"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("登出 - 未认证")
    void logout_WithoutAuth_ShouldReturn401() throws Exception {
        mockMvc.perform(post("/auth/logout"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("注册 - 参数校验")
    void register_WithInvalidParams_ShouldFail() throws Exception {
        String invalidRegisterJson = """
            {
                "username": "ab",
                "password": "123",
                "confirmPassword": "1234",
                "userType": "2"
            }
            """;

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRegisterJson))
                .andExpect(status().isBadRequest());
    }
}
