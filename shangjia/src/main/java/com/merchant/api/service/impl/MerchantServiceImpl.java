package com.merchant.api.service.impl;

import com.merchant.api.common.BizException;
import com.merchant.api.context.MerchantContext;
import com.merchant.api.dto.MerchantProfileResponse;
import com.merchant.api.dto.MerchantStatsResponse;
import com.merchant.api.entity.Merchant;
import com.merchant.api.repository.MerchantRepository;
import com.merchant.api.repository.OrderRepository;
import com.merchant.api.repository.ProductRepository;
import com.merchant.api.service.MerchantService;
import com.merchant.api.util.SensitiveWordValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商家信息服务实现
 * <p>
 * 所有操作基于当前登录商家的 merchant_id（从 MerchantContext 获取），
 * 确保只能操作自己的数据。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantServiceImpl implements MerchantService {

    private final MerchantRepository merchantRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final SensitiveWordValidator sensitiveWordValidator;

    @Override
    public MerchantProfileResponse getProfile() {
        Long merchantId = getCurrentMerchantId();
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> BizException.notFound("商家不存在"));

        return MerchantProfileResponse.builder()
                .id(merchant.getId())
                .phone(merchant.getPhone())
                .shopName(merchant.getShopName())
                .status(merchant.getStatus())
                .createdAt(merchant.getCreatedAt())
                .build();
    }

    @Override
    @Transactional
    public void updateShopName(String shopName) {
        Long merchantId = getCurrentMerchantId();

        // 敏感词校验
        if (!sensitiveWordValidator.isValid(shopName)) {
            String word = sensitiveWordValidator.findFirstSensitive(shopName);
            throw BizException.badRequest("店铺名称包含禁用词: " + word);
        }

        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(() -> BizException.notFound("商家不存在"));
        merchant.setShopName(shopName);
        merchantRepository.save(merchant);

        log.info("商家[{}]修改店铺名称为: {}", merchantId, shopName);
    }

    @Override
    public MerchantStatsResponse getStats() {
        Long merchantId = getCurrentMerchantId();
        return MerchantStatsResponse.builder()
                .productTotal(productRepository.countByMerchantId(merchantId))
                .onlineTotal(productRepository.countByMerchantIdAndStatus(merchantId, 1))
                .pendingAudit(productRepository.countByMerchantIdAndStatus(merchantId, 0))
                .orderTotal(orderRepository.countByMerchantId(merchantId))
                .pendingShip(orderRepository.countByMerchantIdAndStatus(merchantId, 0))
                .shipped(orderRepository.countByMerchantIdAndStatus(merchantId, 1))
                .signed(orderRepository.countByMerchantIdAndStatus(merchantId, 2))
                .build();
    }

    /** 从 ThreadLocal 获取当前商家ID（多租户隔离的关键入口） */
    private Long getCurrentMerchantId() {
        Long id = MerchantContext.getMerchantId();
        if (id == null) {
            throw BizException.forbidden("未登录或令牌已失效");
        }
        return id;
    }
}
