package com.merchant.api.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.merchant.api.common.BizException;
import com.merchant.api.context.MerchantContext;
import com.merchant.api.dto.PageResult;
import com.merchant.api.dto.ProductRequest;
import com.merchant.api.dto.ProductResponse;
import com.merchant.api.entity.Category;
import com.merchant.api.entity.Product;
import com.merchant.api.entity.ProductAudit;
import com.merchant.api.entity.Tag;
import com.merchant.api.repository.*;
import com.merchant.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品管理服务实现 —— 核心业务逻辑
 * <p>
 * 关键设计说明：
 * <p>
 * 1. 【多租户隔离】所有查询/修改都必须校验 merchant_id，
 *    通过 MerchantContext.getMerchantId() 获取当前商家身份。
 * <p>
 * 2. 【状态流转】
 *    待审核(0) → 在售(1) → 已下架(2)
 *    待审核(0) → 已驳回(3)
 *    已驳回(3) → 商家编辑 → 待审核(0)
 *    在售(1) → 商家编辑关键属性(price/categoryId) → 待审核(0)
 * <p>
 * 3. 【事务】商品创建涉及 products + tags + product_audits 三表，
 *    使用 @Transactional 确保原子性。标签更新使用乐观的自增 SQL 避免并发覆盖。
 * <p>
 * 4. 【标签去重】先查 tags 表，存在则 use_count+1，不存在则新建。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ProductAuditRepository auditRepository;
    private final ObjectMapper objectMapper;

    // ---- 关键属性：修改后需要重新审核 ----
    private static boolean isKeyAttributeChanged(Product existing, ProductRequest request) {
        boolean priceChanged = request.getPrice() != null
                && request.getPrice().compareTo(existing.getPrice()) != 0;
        boolean categoryChanged = request.getCategoryId() != null
                && !request.getCategoryId().equals(existing.getCategoryId());
        return priceChanged || categoryChanged;
    }

    @Override
    @Transactional
    public Long createProduct(ProductRequest request) {
        Long merchantId = getCurrentMerchantId();

        // 校验分类存在且启用
        Category category = categoryRepository.findByIdAndStatus(request.getCategoryId(), 1)
                .orElseThrow(() -> BizException.badRequest("商品类型不存在或已禁用"));

        // 处理标签：去重 + 自增 use_count
        String tagsJson = processTags(request.getTags());

        // 处理图片：List → JSON 字符串
        String imagesJson = listToJson(request.getImages());

        // 创建商品，默认状态为"待审核"
        Product product = Product.builder()
                .merchantId(merchantId)
                .name(request.getName())
                .categoryId(request.getCategoryId())
                .price(request.getPrice())
                .images(imagesJson)
                .tags(tagsJson)
                .description(request.getDescription())
                .status(Product.STATUS_PENDING)
                .build();
        product = productRepository.save(product);

        // 生成审核记录（提交审核）
        ProductAudit audit = ProductAudit.builder()
                .productId(product.getId())
                .adminId(0L)
                .action(ProductAudit.ACTION_SUBMIT)
                .reason("商家提交商品上架审核")
                .build();
        auditRepository.save(audit);

        log.info("商家[{}]上架商品: id={}, name={}, category={}",
                merchantId, product.getId(), product.getName(), category.getName());
        return product.getId();
    }

    @Override
    @Transactional
    public void updateProduct(Long productId, ProductRequest request) {
        Long merchantId = getCurrentMerchantId();

        // 校验商品存在且归属当前商家（多租户隔离）
        Product product = productRepository.findByIdAndMerchantId(productId, merchantId)
                .orElseThrow(() -> BizException.notFound("商品不存在或无权操作"));

        // 判断是否修改了关键属性（price / categoryId）
        boolean keyChanged = isKeyAttributeChanged(product, request);
        // 如果当前状态是"已驳回"，任何编辑都重新变为"待审核"
        boolean isRejected = product.getStatus() == Product.STATUS_REJECTED;

        // 更新字段
        if (request.getName() != null) product.setName(request.getName());
        if (request.getCategoryId() != null) {
            // 校验新分类
            categoryRepository.findByIdAndStatus(request.getCategoryId(), 1)
                    .orElseThrow(() -> BizException.badRequest("商品类型不存在或已禁用"));
            product.setCategoryId(request.getCategoryId());
        }
        if (request.getPrice() != null) product.setPrice(request.getPrice());
        if (request.getImages() != null) product.setImages(listToJson(request.getImages()));
        if (request.getTags() != null) product.setTags(processTags(request.getTags()));
        if (request.getDescription() != null) product.setDescription(request.getDescription());

        // 状态流转：关键属性变更 或 当前已驳回 → 重新待审核
        if (keyChanged || isRejected) {
            product.setStatus(Product.STATUS_PENDING);
            // 生成新的审核记录
            ProductAudit audit = ProductAudit.builder()
                    .productId(product.getId())
                    .adminId(0L)
                    .action(ProductAudit.ACTION_SUBMIT)
                    .reason(isRejected ? "商家修改后重新提交审核" : "商品关键属性变更，重新提交审核")
                    .build();
            auditRepository.save(audit);
        }

        productRepository.save(product);
        log.info("商家[{}]编辑商品: id={}, 状态变为={}", merchantId, productId, product.getStatus());
    }

    @Override
    @Transactional
    public void offlineProduct(Long productId) {
        Long merchantId = getCurrentMerchantId();

        Product product = productRepository.findByIdAndMerchantId(productId, merchantId)
                .orElseThrow(() -> BizException.notFound("商品不存在或无权操作"));

        // 只允许在售商品下架
        if (product.getStatus() != Product.STATUS_ON_SALE) {
            throw BizException.badRequest("只有[在售]状态的商品才能下架，当前状态：" + ProductResponse.statusToText(product.getStatus()));
        }

        product.setStatus(Product.STATUS_OFFLINE);
        productRepository.save(product);

        log.info("商家[{}]下架商品: id={}", merchantId, productId);
    }

    @Override
    public PageResult<ProductResponse> listMerchantProducts(Integer status, String keyword, int page, int size) {
        Long merchantId = getCurrentMerchantId();

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Product> productPage = productRepository.findByMerchantWithFilters(merchantId, status, keyword, pageRequest);

        List<ProductResponse> records = productPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return PageResult.of(productPage, records);
    }

    @Override
    public ProductResponse getProductDetail(Long productId) {
        Long merchantId = getCurrentMerchantId();

        Product product = productRepository.findByIdAndMerchantId(productId, merchantId)
                .orElseThrow(() -> BizException.notFound("商品不存在或无权查看"));

        return toResponse(product);
    }

    // ==== 内部工具方法 ====

    /**
     * 标签去重处理
     * 事务内：先查后写 — 存在则自增 use_count，不存在则新建。
     * 自增使用 JPQL UPDATE 避免读-改-写竞态条件。
     */
    private String processTags(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return "[]";
        }
        for (String tagName : tagNames) {
            if (tagRepository.findByName(tagName).isPresent()) {
                // 已存在 → use_count +1（原子更新，避免并发覆盖）
                tagRepository.incrementUseCount(tagName);
            } else {
                // 不存在 → 新建
                tagRepository.save(Tag.builder().name(tagName).useCount(1).build());
            }
        }
        return listToJson(tagNames);
    }

    private String listToJson(List<?> list) {
        if (list == null || list.isEmpty()) return "[]";
        try {
            return objectMapper.writeValueAsString(list);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("JSON序列化失败", e);
        }
    }

    private ProductResponse toResponse(Product p) {
        return ProductResponse.builder()
                .id(p.getId())
                .merchantId(p.getMerchantId())
                .name(p.getName())
                .categoryId(p.getCategoryId())
                .price(p.getPrice())
                .images(p.getImages())
                .tags(p.getTags())
                .description(p.getDescription())
                .status(p.getStatus())
                .statusText(ProductResponse.statusToText(p.getStatus()))
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }

    private Long getCurrentMerchantId() {
        Long id = MerchantContext.getMerchantId();
        if (id == null) throw BizException.forbidden("未登录或令牌已失效");
        return id;
    }
}
