package com.attraction.session14_bai03.flashsale;

/**
 * PHẦN 1 - BÁO CÁO PHÂN TÍCH & THIẾT KẾ GIẢI PHÁP (viết trong 1 file Java)
 *
 * 1) PHÂN TÍCH BÀI TOÁN (Input / Output)
 * - Input:
 *   + productId: mã sản phẩm đang flash sale (ví dụ: iPhone 15).
 *   + customerName: tên khách đặt mua.
 *   + quantity: số lượng muốn mua (thường = 1, nhưng vẫn hỗ trợ >1).
 * - Output:
 *   + Thành công: tạo được đơn hàng, trừ kho thành công, trả về thông tin đơn + tồn kho còn lại.
 *   + Thất bại:
 *       * Hết hàng: tồn kho không đủ.
 *       * Tranh chấp đồng thời: xung đột cập nhật do nhiều người mua cùng lúc.
 *       * Lỗi hệ thống: trả thông báo thân thiện, không để crash.
 *
 * 2) NỖI ĐAU OVERSELL
 * - Tình huống kinh điển:
 *   + Thread A đọc stock = 1.
 *   + Thread B cũng đọc stock = 1.
 *   + Cả hai cùng ra quyết định "đủ hàng" và cùng trừ kho.
 * - Kết quả nếu không kiểm soát transaction/locking:
 *   + Có thể bán 2 đơn trong khi kho chỉ còn 1 (overselling).
 *
 * 3) GIẢI PHÁP CHỌN
 * - Sử dụng Optimistic Lock với trường @Version trong bảng Product.
 * - Mỗi lần update stock, Hibernate thêm điều kiện version vào câu SQL UPDATE.
 * - Nếu 2 transaction cùng cập nhật cùng 1 dòng:
 *   + Transaction đầu tiên thành công, version tăng lên.
 *   + Transaction sau bị lỗi OptimisticLock (không update được dòng nào).
 * - Ưu điểm:
 *   + Không khóa cứng (không giữ lock lâu), phù hợp tải cao với workload đọc nhiều.
 * - Kết hợp @Transactional(isolation = READ_COMMITTED)
 *   + Đảm bảo đọc dữ liệu đã commit, giảm dirty read.
 *
 * 4) LUỒNG XỬ LÝ NGHIỆP VỤ (từ đầu đến cuối transaction)
 * - Bước 1: Bắt đầu transaction.
 * - Bước 2: Đọc Product theo id.
 * - Bước 3: Kiểm tra stock >= quantity?
 *   + Không đủ -> ném OutOfStockException, rollback.
 * - Bước 4: Trừ stock trong bộ nhớ entity.
 * - Bước 5: saveAndFlush(Product) để kích hoạt check @Version ngay tại service.
 *   + Nếu có xung đột -> bắt OptimisticLockException/ObjectOptimisticLockingFailureException.
 * - Bước 6: Tạo và lưu Order.
 * - Bước 7: Commit transaction và trả kết quả thành công.
 *
 * 5) EXCEPTION HANDLING THÂN THIỆN
 * - OutOfStockException -> "Hết hàng".
 * - ConcurrencyConflictException -> "Hệ thống đang bận, vui lòng thử lại sau".
 * - Exception khác -> thông báo generic, tránh lộ thông tin kỹ thuật.
 */
public final class FlashSalePart1Report {

    private FlashSalePart1Report() {
        // Utility class only for assignment documentation.
    }
}


