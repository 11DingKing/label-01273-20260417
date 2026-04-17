package com.recruit.project.system.controller;

import cn.hutool.core.util.IdUtil;
import com.google.code.kaptcha.Producer;
import com.recruit.common.annotation.Anonymous;
import com.recruit.common.constant.Constants;
import com.recruit.common.constant.UserConstants;
import com.recruit.common.core.domain.AjaxResult;
import com.recruit.common.exception.ServiceException;
import com.recruit.framework.security.JwtTokenService;
import com.recruit.framework.security.LoginUser;
import com.recruit.project.system.domain.SysUser;
import com.recruit.project.system.domain.dto.LoginDTO;
import com.recruit.project.system.domain.dto.RegisterDTO;
import com.recruit.project.system.domain.vo.LoginVO;
import com.recruit.project.system.service.ISysMenuService;
import com.recruit.project.system.service.ISysRoleService;
import com.recruit.project.system.service.ISysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.util.Base64Utils;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 认证控制器
 *
 * @author Recruit
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService tokenService;
    private final ISysUserService userService;
    private final ISysRoleService roleService;
    private final ISysMenuService menuService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final Producer captchaProducer;
    private final Producer captchaProducerMath;

    public AuthController(AuthenticationManager authenticationManager, JwtTokenService tokenService,
                          ISysUserService userService, ISysRoleService roleService,
                          ISysMenuService menuService, RedisTemplate<String, Object> redisTemplate,
                          Producer captchaProducer, Producer captchaProducerMath) {
        this.authenticationManager = authenticationManager;
        this.tokenService = tokenService;
        this.userService = userService;
        this.roleService = roleService;
        this.menuService = menuService;
        this.redisTemplate = redisTemplate;
        this.captchaProducer = captchaProducer;
        this.captchaProducerMath = captchaProducerMath;
    }

    /**
     * 登录
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    @Anonymous
    public AjaxResult login(@Valid @RequestBody LoginDTO loginDTO) {
        // 验证码校验
        // validateCaptcha(loginDTO.getCode(), loginDTO.getUuid());

        // 用户验证
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));

        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        String token = tokenService.createToken(loginUser);

        // 构造响应
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserId(loginUser.getUserId());
        loginVO.setUserName(loginUser.getUsername());
        loginVO.setNickName(loginUser.getUser().getNickName());
        loginVO.setAvatar(loginUser.getUser().getAvatar());
        loginVO.setUserType(loginUser.getUser().getUserType());

        // 角色集合
        Set<String> roles = roleService.selectRolePermissionByUserId(loginUser.getUserId());
        loginVO.setRoles(roles.toArray(new String[0]));

        // 权限集合
        Set<String> permissions = loginUser.getPermissions();
        loginVO.setPermissions(permissions.toArray(new String[0]));

        return AjaxResult.success("登录成功", loginVO);
    }

    /**
     * 注册
     */
    @Operation(summary = "用户注册")
    @PostMapping("/register")
    @Anonymous
    public AjaxResult register(@Valid @RequestBody RegisterDTO registerDTO) {
        // 验证码校验
        // validateCaptcha(registerDTO.getCode(), registerDTO.getUuid());

        // 校验密码一致性
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            return AjaxResult.error("两次输入的密码不一致");
        }

        // 校验用户名唯一性
        if (!userService.checkUserNameUnique(registerDTO.getUsername())) {
            return AjaxResult.error("注册用户'" + registerDTO.getUsername() + "'失败，用户名已存在");
        }

        // 校验用户类型
        if (!UserConstants.USER_TYPE_HR.equals(registerDTO.getUserType()) 
                && !UserConstants.USER_TYPE_SEEKER.equals(registerDTO.getUserType())) {
            return AjaxResult.error("无效的用户类型");
        }

        // 创建用户
        SysUser user = new SysUser();
        user.setUserName(registerDTO.getUsername());
        user.setNickName(registerDTO.getUsername());
        user.setPassword(registerDTO.getPassword());
        user.setEmail(registerDTO.getEmail());
        user.setPhonenumber(registerDTO.getPhonenumber());

        boolean result = userService.registerUser(user, registerDTO.getUserType());
        return result ? AjaxResult.success("注册成功") : AjaxResult.error("注册失败，请联系管理员");
    }

    /**
     * 获取验证码
     */
    @Operation(summary = "获取验证码")
    @GetMapping("/captcha")
    @Anonymous
    public AjaxResult getCaptcha() {
        String uuid = IdUtil.simpleUUID();
        String verifyKey = Constants.CAPTCHA_EXPIRATION + ":" + uuid;

        String capStr, code;
        BufferedImage image;

        // 生成验证码（数学运算）
        String capText = captchaProducerMath.createText();
        capStr = capText.substring(0, capText.lastIndexOf("@"));
        code = capText.substring(capText.lastIndexOf("@") + 1);
        image = captchaProducerMath.createImage(capStr);

        redisTemplate.opsForValue().set(verifyKey, code, Constants.CAPTCHA_EXPIRATION, TimeUnit.MINUTES);

        // 转换流信息写出
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", stream);
            String base64 = Base64Utils.encodeToString(stream.toByteArray());

            AjaxResult ajax = AjaxResult.success();
            ajax.put("uuid", uuid);
            ajax.put("img", base64);
            return ajax;
        } catch (Exception e) {
            return AjaxResult.error("验证码生成失败");
        }
    }

    /**
     * 验证码校验
     */
    private void validateCaptcha(String code, String uuid) {
        String verifyKey = Constants.CAPTCHA_EXPIRATION + ":" + uuid;
        String captcha = (String) redisTemplate.opsForValue().get(verifyKey);
        redisTemplate.delete(verifyKey);
        if (captcha == null) {
            throw new ServiceException("验证码已过期");
        }
        if (!code.equalsIgnoreCase(captcha)) {
            throw new ServiceException("验证码错误");
        }
    }
}
