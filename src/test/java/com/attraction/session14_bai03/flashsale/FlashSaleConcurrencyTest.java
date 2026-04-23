package com.attraction.session14_bai03.flashsale;

import com.attraction.session14_bai03.flashsale.entity.FlashSaleProduct;
import com.attraction.session14_bai03.flashsale.exception.ConcurrencyConflictException;
import com.attraction.session14_bai03.flashsale.exception.OutOfStockException;
import com.attraction.session14_bai03.flashsale.repository.FlashSaleOrderRepository;
import com.attraction.session14_bai03.flashsale.repository.FlashSaleProductRepository;
import com.attraction.session14_bai03.flashsale.service.FlashSaleService;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FlashSaleConcurrencyTest {

    @Autowired
    private FlashSaleService flashSaleService;

    @Autowired
    private FlashSaleProductRepository productRepository;

    @Autowired
    private FlashSaleOrderRepository orderRepository;

    private Long productId;

    @BeforeEach
    void setup() {
        orderRepository.deleteAll();
        productRepository.deleteAll();

        FlashSaleProduct product = new FlashSaleProduct();
        product.setName("iPhone 15");
        product.setStock(5);
        productId = productRepository.save(product).getId();
    }

    @Test
    void shouldNotOversellWhenManyCustomersPurchaseAtSameTime() throws InterruptedException {
        int threadCount = 30;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger();
        List<Exception> unexpectedErrors = new ArrayList<>();

        for (int i = 0; i < threadCount; i++) {
            int customerNo = i;
            executor.submit(() -> {
                try {
                    startGate.await();
                    flashSaleService.purchase(productId, "customer-" + customerNo, 1);
                    successCount.incrementAndGet();
                } catch (OutOfStockException | ConcurrencyConflictException ignored) {
                    // Đây là kết quả mong đợi khi nhiều luồng tranh chấp.
                } catch (Exception ex) {
                    synchronized (unexpectedErrors) {
                        unexpectedErrors.add(ex);
                    }
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        boolean finished = doneGate.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        Assertions.assertTrue(finished, "Các luồng phải hoàn tất trong thời gian cho phép");
        Assertions.assertTrue(unexpectedErrors.isEmpty(), "Không được phát sinh lỗi ngoài dự kiến");
        Assertions.assertTrue(successCount.get() <= 5, "Số đơn thành công không được vượt quá tồn kho");

        FlashSaleProduct latestProduct = productRepository.findById(productId).orElseThrow();
        Assertions.assertEquals(5 - successCount.get(), latestProduct.getStock(), "Stock còn lại phải khớp với số đơn thành công");
        Assertions.assertTrue(latestProduct.getStock() >= 0, "Stock không được âm");
        Assertions.assertEquals(successCount.get(), orderRepository.countByProductId(productId), "Số order phải bằng số lần mua thành công");
    }
}

