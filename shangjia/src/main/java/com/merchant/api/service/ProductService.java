package com.merchant.api.service;

import com.merchant.api.dto.PageResult;
import com.merchant.api.dto.ProductRequest;
import com.merchant.api.dto.ProductResponse;

/**
 * 商品管理服务接口
 */
public interface ProductService {

    /** 上架商品，返回商品ID */
    Long createProduct(ProductRequest request);

    /** 编辑商品 */
    void updateProduct(Long productId, ProductRequest request);

    /** 下架商品 */
    void offlineProduct(Long productId);

    /** 商家端商品列表（分页+筛选） */
    PageResult<ProductResponse> listMerchantProducts(Integer status, String keyword, int page, int size);

    /** 商品详情 */
    ProductResponse getProductDetail(Long productId);
}
