# Hướng dẫn Bàn giao & Kiểm thử - Order Processing Unit (PU3)

Tài liệu này hướng dẫn cách kiểm thử độc lập dịch vụ **Order Service (Port 8083)** và các thông tin cần thiết để bàn giao cho Frontend (FE).

## 1. Thông tin chung
- **Service Name:** `order-service`
- **Port:** `8083`
- **Technology:** Spring Boot, Redis (Data Grid), Eureka Client.
- **Data Grid Keys:** 
    - Giỏ hàng: `cart:{userId}` (List)
    - Tồn kho: `stock:{productId}` (Value)
    - Đơn hàng: `order:{orderId}` (Value)

## 2. Quy trình Kiểm thử (Demo)

Vì hệ thống chạy theo kiến trúc Space-Based, dữ liệu nằm trên Redis. Bạn có thể dùng các API Mock đi kèm để test luồng:

### Bước 1: Khởi tạo tồn kho (Giả lập Inventory PU4)
Thiết lập số lượng sản phẩm ban đầu trên Redis.
- **URL:** `POST http://localhost:8083/api/test/init-stock`
- **Params:** 
    - `productId`: iphone15
    - `amount`: 100
- **Mục đích:** Tạo sẵn 100 cái iPhone 15 trong kho RAM.

### Bước 2: Thêm vào giỏ hàng (Giả lập Cart PU2)
Bỏ sản phẩm vào giỏ hàng của người dùng.
- **URL:** `POST http://localhost:8083/api/test/add-to-cart`
- **Params:** 
    - `userId`: tan123
    - `productId`: iphone15
    - `name`: iPhone 15
    - `price`: 20000000
    - `quantity`: 2
- **Mục đích:** Giả lập dữ liệu giỏ hàng mà FE và PU2 đã tạo ra trước đó.

### Bước 3: Đặt hàng (API Chính - PU3)
Đây là API quan trọng nhất cần bàn giao.
- **URL:** `POST http://localhost:8083/api/orders/checkout`
- **Params:** 
    - `userId`: tan123
- **Kết quả mong đợi:** 
    - HTTP 200 OK.
    - Trả về JSON thông tin đơn hàng vừa tạo.
    - Tồn kho của `iphone15` trên Redis tự động giảm xuống còn 98.

### Bước 4: Kiểm tra tồn kho sau khi mua
Xác nhận kho đã được trừ real-time.
- **URL:** `GET http://localhost:8083/api/test/view-stock/iphone15`
- **Kết quả:** `{"productId": "iphone15", "stock": 98}`

## 3. Tài liệu dành cho Frontend (FE)

### API Checkout
- **Endpoint:** `/api/orders/checkout`
- **Method:** `POST`
- **Request Type:** Query Parameter
- **Parameters:**
    - `userId`: ID của người dùng đang đăng nhập (String).
- **Response mẫu (Success):**
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "tan123",
    "items": [
        {
            "productId": "iphone15",
            "productName": "iPhone 15",
            "quantity": 2,
            "price": 20000000.0
        }
    ],
    "totalAmount": 40000000.0,
    "createdAt": "2026-04-23T13:30:00"
}
```

### Lưu ý khi gọi qua Gateway
Nếu gọi qua API Gateway, URL sẽ là:
`http://<GATEWAY_IP>:<PORT>/order-service/api/orders/checkout?userId=...`

### Response mẫu (Thất bại - Hết hàng / Lỗi giỏ hàng):
Khi tồn kho không đủ hoặc giỏ hàng trống, hệ thống sẽ trả về mã lỗi `400 Bad Request`.
Frontend cần bắt lỗi (catch) và hiển thị `message` cho người dùng.

**HTTP Status:** `400 Bad Request`
**Body:**
{
    "status": 400,
    "error": "Bad Request",
    "message": "Sản phẩm iPhone 15 đã hết hàng hoặc không đủ số lượng yêu cầu!",
    "timestamp": "2026-04-23T13:35:00"
}