package com.attraction.session14_bai03.flashsale.config;

import com.attraction.session14_bai03.flashsale.entity.FlashSaleProduct;
import com.attraction.session14_bai03.flashsale.repository.FlashSaleProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class FlashSaleDataInitializer implements CommandLineRunner {

    private final FlashSaleProductRepository productRepository;

    public FlashSaleDataInitializer(FlashSaleProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        productRepository.findByName("iPhone 15").orElseGet(() -> {
            FlashSaleProduct product = new FlashSaleProduct();
            product.setName("iPhone 15");
            product.setStock(5);
            return productRepository.save(product);
        });
    }
}

