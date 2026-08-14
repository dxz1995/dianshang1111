package com.merchant.api.context;

/**
 * 商家上下文 —— 基于 ThreadLocal 的多租户上下文传递
 * <p>
 * 由 JwtAuthenticationFilter 在请求进入时设置 merchant_id，
 * 业务层可通过 {@link #getMerchantId()} 获取当前商家身份，
 * 无需在每个 Service 方法中显式传递 merchant_id。
 * <p>
 * 注意：必须在请求结束时清理（由过滤器 finally 块保证），防止内存泄漏。
 */
public class MerchantContext {

    private static final ThreadLocal<Long> MERCHANT_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE_HOLDER = new ThreadLocal<>();

    public static void setMerchantId(Long merchantId) {
        MERCHANT_HOLDER.set(merchantId);
    }

    public static Long getMerchantId() {
        return MERCHANT_HOLDER.get();
    }

    public static void setRole(String role) {
        ROLE_HOLDER.set(role);
    }

    public static String getRole() {
        return ROLE_HOLDER.get();
    }

    /** 清理 ThreadLocal，防止内存泄漏 */
    public static void clear() {
        MERCHANT_HOLDER.remove();
        ROLE_HOLDER.remove();
    }
}
