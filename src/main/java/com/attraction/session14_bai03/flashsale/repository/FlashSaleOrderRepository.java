package com.attraction.session14_bai03.flashsale.repository;

import com.attraction.session14_bai03.flashsale.entity.FlashSaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FlashSaleOrderRepository extends JpaRepository<FlashSaleOrder, Long> {

	long countByProductId(Long productId);
}


