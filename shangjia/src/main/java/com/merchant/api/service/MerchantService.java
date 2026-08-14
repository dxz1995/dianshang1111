package com.merchant.api.service;

import com.merchant.api.dto.MerchantProfileResponse;
import com.merchant.api.dto.MerchantStatsResponse;

/**
 * 商家信息服务接口
 */
public interface MerchantService {

    /** 获取当前登录商家信息 */
    MerchantProfileResponse getProfile();

    /** 修改店铺名称 */
    void updateShopName(String shopName);

    /** 获取工作台统计数据 */
    MerchantStatsResponse getStats();
}
