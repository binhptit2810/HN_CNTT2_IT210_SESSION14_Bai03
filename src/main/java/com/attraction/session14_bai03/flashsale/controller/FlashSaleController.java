package com.attraction.session14_bai03.flashsale.controller;

import com.attraction.session14_bai03.flashsale.dto.PurchaseRequest;
import com.attraction.session14_bai03.flashsale.dto.PurchaseResponse;
import com.attraction.session14_bai03.flashsale.service.FlashSaleService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flash-sale")
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    public FlashSaleController(FlashSaleService flashSaleService) {
        this.flashSaleService = flashSaleService;
    }

    @PostMapping("/purchase")
    public ResponseEntity<PurchaseResponse> purchase(@Valid @RequestBody PurchaseRequest request) {
        PurchaseResponse response = flashSaleService.purchase(
                request.getProductId(),
                request.getCustomerName(),
                request.getQuantity()
        );
        return ResponseEntity.ok(response);
    }
}

