# Flash Sale - Chốt đơn chống bán lố

## Mục tiêu
Triển khai nghiệp vụ chốt đơn flash sale cho `iPhone 15` với tồn kho giới hạn `5` sản phẩm, xử lý an toàn khi nhiều người mua đồng thời.

## Giải pháp kỹ thuật
- Dùng `Spring Data JPA (Hibernate)`.
- Dùng `@Version` trên entity sản phẩm để bật **Optimistic Lock**.
- Dùng `@Transactional(isolation = READ_COMMITTED)` ở service mua hàng.
- Bắt lỗi tranh chấp đồng thời và trả về thông báo thân thiện.

## API mua hàng
- Endpoint: `POST /api/flash-sale/purchase`
- JSON request:
```json
{
  "productId": 1,
  "customerName": "Nguyen Van A",
  "quantity": 1
}
```

## Response mẫu (thành công)
```json
{
  "message": "Đặt hàng thành công",
  "orderId": 10,
  "productId": 1,
  "quantity": 1,
  "remainingStock": 4
}
```

## Chạy nhanh
```powershell
.\gradlew.bat bootRun
```

## Chạy test đồng thời
```powershell
.\gradlew.bat test
```

Test chính: `src/test/java/com/attraction/session14_bai03/flashsale/FlashSaleConcurrencyTest.java`


