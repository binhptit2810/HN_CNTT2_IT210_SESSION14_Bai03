package com.attraction.session14_bai03.flashsale.service;

import com.attraction.session14_bai03.flashsale.dto.PurchaseResponse;
import com.attraction.session14_bai03.flashsale.entity.FlashSaleOrder;
import com.attraction.session14_bai03.flashsale.entity.FlashSaleProduct;
import com.attraction.session14_bai03.flashsale.exception.ConcurrencyConflictException;
import com.attraction.session14_bai03.flashsale.exception.OutOfStockException;
import com.attraction.session14_bai03.flashsale.repository.FlashSaleOrderRepository;
import com.attraction.session14_bai03.flashsale.repository.FlashSaleProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.OptimisticLockException;
import java.time.LocalDateTime;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashSaleService {

    private final FlashSaleProductRepository productRepository;
    private final FlashSaleOrderRepository orderRepository;

    public FlashSaleService(FlashSaleProductRepository productRepository, FlashSaleOrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PurchaseResponse purchase(Long productId, String customerName, int quantity) {
        FlashSaleProduct product = productRepository.findById(productId)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy sản phẩm flash sale"));

        if (product.getStock() < quantity) {
            throw new OutOfStockException("Hết hàng");
        }

        product.setStock(product.getStock() - quantity);

        try {
            // saveAndFlush để phát hiện xung đột version sớm ngay trong service.
            productRepository.saveAndFlush(product);
        } catch (ObjectOptimisticLockingFailureException | OptimisticLockException ex) {
            throw new ConcurrencyConflictException("Hệ thống đang bận, vui lòng thử lại sau", ex);
        }

        FlashSaleOrder order = new FlashSaleOrder();
        order.setProduct(product);
        order.setCustomerName(customerName);
        order.setQuantity(quantity);
        order.setCreatedAt(LocalDateTime.now());
        FlashSaleOrder savedOrder = orderRepository.save(order);

        return new PurchaseResponse(
                "Đặt hàng thành công",
                savedOrder.getId(),
                product.getId(),
                quantity,
                product.getStock()
        );
    }
}

