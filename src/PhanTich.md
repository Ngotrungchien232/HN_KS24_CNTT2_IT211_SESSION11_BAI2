# Phân tích logic: Lỗi cập nhật tồn kho trong ProductService

Dựa trên mã nguồn hiện tại và các quy tắc nghiệp vụ, chức năng cập nhật tồn kho (`updateStock`) đang gặp **2 lỗi logic chính** dẫn đến việc số lượng tồn kho bị sai lệch và vi phạm quy định.

## 1. Lỗi nghiêm trọng nhất: Không lưu thay đổi vào Cơ sở dữ liệu (Database)
* **Vị trí lỗi:** Dòng code `productRepository.save(product);` đang bị đóng comment (`//`).
* **Phân tích:** Mặc dù thuật toán đã tính toán đúng số lượng mới (`newStock`) và gán lại cho đối tượng thông qua `product.setStockQuantity(newStock)`, nhưng toàn bộ sự thay đổi này chỉ diễn ra trên bộ nhớ tạm (RAM). Vì thiếu lệnh gọi đến hàm `save()`, khi luồng xử lý (request) kết thúc, dữ liệu trong cơ sở dữ liệu gốc không hề được cập nhật. Kết quả là hệ thống vận hành luôn nhìn thấy số lượng tồn kho cũ, dẫn đến tình trạng bán thiếu hàng (overselling) hoặc không ghi nhận hàng mới nhập.

## 2. Lỗi thiết kế nghiệp vụ: Sử dụng sai loại Exception
* **Vị trí lỗi:** Đoạn kiểm tra tồn kho âm đang ném ra `throw new IllegalStateException("Resulting stock would be negative");`.
* **Phân tích:** Quy tắc nghiệp vụ quy định "Không cho phép số lượng tồn kho sản phẩm xuống dưới 0". Việc người dùng (hoặc hệ thống khác) truyền vào một số lượng trừ (`quantityChange`) quá lớn là một lỗi về tham số đầu vào vi phạm logic nghiệp vụ, chứ không phải là lỗi về trạng thái bất hợp pháp của hệ thống (máy chủ hỏng, mất kết nối mạng...).
* **Đề xuất:** Cần chuyển sang sử dụng `IllegalArgumentException` để đảm bảo tính đồng nhất với lỗi "Không tìm thấy ID sản phẩm" ở trên, đồng thời giúp các tầng bên ngoài (như Controller) dễ dàng bắt đúng loại lỗi và phản hồi mã HTTP 400 Bad Request cho Client.

---

## Giải pháp khắc phục (Đoạn code đã sửa đổi)
Để hệ thống hoạt động chính xác và vượt qua toàn bộ Test Cases, phương thức `updateStock` cần được sửa lại như sau:

```java
public int updateStock(String productId, int quantityChange) {
    Optional<Product> productOpt = productRepository.findById(productId);
    if (productOpt.isEmpty()) {
        throw new IllegalArgumentException("Product not found with ID: " + productId);
    }

    Product product = productOpt.get();
    int currentStock = product.getStockQuantity();
    int newStock = currentStock + quantityChange;

    if (newStock < 0) {
        // [ĐÃ SỬA]: Đổi thành IllegalArgumentException
        throw new IllegalArgumentException("Resulting stock would be negative"); 
    }

    product.setStockQuantity(newStock);
    
    // [ĐÃ SỬA]: Mở comment để thực hiện lưu thay đổi vào CSDL
    productRepository.save(product);

    return newStock;
}