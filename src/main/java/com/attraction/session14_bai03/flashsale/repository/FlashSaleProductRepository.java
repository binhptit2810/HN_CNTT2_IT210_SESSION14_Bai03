package com.attraction.session14_bai03.flashsale.repository;

import com.attraction.session14_bai03.flashsale.entity.FlashSaleProduct;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashSaleProductRepository extends JpaRepository<FlashSaleProduct, Long> {

    Optional<FlashSaleProduct> findByName(String name);
}

