package com.merchant.api.service.impl;

import com.merchant.api.common.BizException;
import com.merchant.api.dto.AuthResponse;
import com.merchant.api.dto.LoginRequest;
import com.merchant.api.dto.RegisterRequest;
import com.merchant.api.entity.Merchant;
import com.merchant.api.repository.MerchantRepository;
import com.merchant.api.security.JwtTokenProvider;
import com.merchant.api.service.AuthService;
import com.merchant.api.util.SensitiveWordValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现
 * <p>
 * - 注册：校验手机唯一 + 店铺名敏感词 → BCrypt 加密 → 入库 → 签发 JWT
 * - 登录：校验凭证 → 签发 JWT
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final MerchantRepository merchantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final SensitiveWordValidator sensitiveWordValidator;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. 手机号唯一性校验
        if (merchantRepository.existsByPhone(request.getPhone())) {
            throw BizException.badRequest("该手机号已注册");
        }

        // 2. 店铺名敏感词校验
        if (!sensitiveWordValidator.isValid(request.getShopName())) {
            String word = sensitiveWordValidator.findFirstSensitive(request.getShopName());
            throw BizException.badRequest("店铺名称包含禁用词: " + word);
        }

        // 3. 创建商家记录
        Merchant merchant = Merchant.builder()
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .shopName(request.getShopName())
                .status(1)  // 默认正常
                .build();
        merchant = merchantRepository.save(merchant);

        log.info("新商家注册成功: id={}, phone={}", merchant.getId(), merchant.getPhone());

        // 4. 签发 JWT
        String token = jwtTokenProvider.generateToken(merchant.getId(), merchant.getPhone());
        return buildAuthResponse(token, merchant);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        // 1. 查找商家
        Merchant merchant = merchantRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> BizException.badRequest("手机号或密码错误"));

        // 2. 校验账号状态
        if (merchant.getStatus() != 1) {
            throw BizException.forbidden("账号已被禁用，请联系管理员");
        }

        // 3. 校验密码
        if (!passwordEncoder.matches(request.getPassword(), merchant.getPasswordHash())) {
            throw BizException.badRequest("手机号或密码错误");
        }

        log.info("商家登录成功: id={}, phone={}", merchant.getId(), merchant.getPhone());

        // 4. 签发 JWT
        String token = jwtTokenProvider.generateToken(merchant.getId(), merchant.getPhone());
        return buildAuthResponse(token, merchant);
    }

    private AuthResponse buildAuthResponse(String token, Merchant merchant) {
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .expiresIn(jwtTokenProvider.getExpiration())
                .merchantId(merchant.getId())
                .shopName(merchant.getShopName())
                .role("ROLE_MERCHANT")
                .build();
    }
}
