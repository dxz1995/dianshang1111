package com.merchant.api.repository;

import com.merchant.api.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MerchantRepository extends JpaRepository<Merchant, Long> {

    /** 根据手机号查找商家 */
    Optional<Merchant> findByPhone(String phone);

    /** 检查手机号是否已注册 */
    boolean existsByPhone(String phone);
}
