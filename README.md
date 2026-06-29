Họ và tên:Lê Xuân Ánh
Lớp:HN_KS24_CNTT1
Mã đề :010

PHẦN 1: TÁI CẤU TRÚC HỆ THỐNG ĐỂ DỄ MỞ RỘNG 
1.Mục tiêu kỹ thuật
Đoạn mã nguồn ban đầu vi phạm nghiêm trọng nguyên tắc Open/Closed Principle (OCP) của SOLID khi sử dụng chuỗi if-else để kiểm tra loại hình chuyển tiền và hardcode logic gửi SMS. Mục tiêu tái cấu trúc:

-Bóc tách hành vi chuyển tiền: Sử dụng Strategy Pattern tạo ra các Strategy riêng biệt cho từng loại hình (Internal, Domestic, International).
-Ánh xạ loại hình linh hoạt: Sử dụng Factory Pattern (TransferStrategyFactory) lưu trữ các Strategy trong HashMap. Khi thêm ngân hàng mới, chỉ cần tạo class mới và register vào Factory, hàm core không thay đổi.
-Bóc tách hành vi thông báo: Sử dụng Dependency Injection thông qua interface NotificationService để tách rời việc gửi SMS/Push Notification ra khỏi logic xử lý giao dịch cốt lõi. 
2.Lịch sử Prompt 
Prompt 1: "Tôi có đoạn code TransferService xử lý chuyển tiền bằng if-else. Hãy refactor nó theo Strategy Pattern để dễ thêm loại chuyển tiền mới. Lưu ý giữ nguyên tham số String transferType trong hàm processTransfer."
Kết quả AI lần 1: AI đã bóc tách được TransferStrategy nhưng lại giải quyết việc mapping chuỗi "INTERNAL" thành Object bằng cách tạo ra một class Service chứa khối switch-case để inject vào TransferService. Ngoài ra, AI vẫn hardcode System.out.println("Sending SMS...") thẳng vào hàm processTransfer.
Phân tích lỗi AI: AI chưa hiểu rõ bản chất OCP. Việc dùng switch-case để map Strategy vẫn khiến dev phải sửa code khi thêm loại chuyển tiền mới. AI cũng bỏ qua requirement về việc dễ dàng thay đổi hình thức thông báo.

Prompt 2: "Lần trước bạn vẫn dùng switch-case ở Service để map Strategy, điều đó vẫn vi phạm OCP vì mỗi lần thêm type lại phải sửa hàm switch. Hãy dùng Factory Pattern kết hợp HashMap để map các Strategy. Đồng thời, tách phần SMS ra thành một NotificationService interface riêng để sau này chuyển sang Push Notification thì không cần sửa TransferService."
Kết quả AI lần 2: Đã bóc tách hoàn hảo. Sử dụng TransferStrategyFactory với HashMap register Strategy động. Tách NotificationService và inject ngược lại vào TransferService qua constructor. Code hoàn toàn tuân thủ OCP.
3.Phân tích lỗi AI

Điểm AI làm sai/chưa tối ưu: Ở lần sinh code đầu tiên, AI chọn cách mapping Strategy bằng khối switch-case trong một class configuration. Điều này có nghĩa là khi thêm 1 ngân hàng, dev vẫn phải mở class configuration đó lên và thêm 1 dòng case "NEW_BANK". Thứ hai, AI hardcode logic gửi SMS vào hàm chính, khiến việc chuyển sang Push Notification sau này bắt buộc phải sửa hàm core.
Cách khắc phục: Yêu cầu AI chuyển sang dùng Factory Pattern lưu Map để register Strategy động (chỉ cần gọi hàm registerStrategy từ bên ngoài). Bắt buộc AI trừu tượng hóa phần gửi thông báo thành Interface riêng biệt (Dependency Inversion).

PHẦN 2: DEBUGGING BẢO MẬT VÀ XỬ LÝ LỖI HỆ THỐNG
1.Mục tiêu kỹ thuật
Nguyên nhân gốc rễ : Khi IllegalArgumentException bị throw ra từ Service, Spring DispatcherServlet không có sẵn handler mặc định cho exception này, dẫn đến nó được đẩy xuống Servlet Container và bị bao bọc thành lỗi 500 Internal Server Error.
Giải pháp: Sử dụng Aspect-Oriented Programming (AOP) thông qua @RestControllerAdvice và @ExceptionHandler để bắt lỗi tập trung ở tầng cao nhất (Global Level).
Chuẩn hóa output: Mọi lỗi do dữ liệu đầu vào sai đều trả về HTTP Status 400 kèm JSON đồng nhất: {"error": "INVALID_INPUT", "message": "..."}.
2.Lịch sử Prompt 

Prompt 1: "Code Spring Boot của tôi bị lỗi 500 khi throw IllegalArgumentException ở Service. Làm sao để bắt lỗi này và trả về status 400?"
Kết quả AI lần 1: AI gợi ý bọc try-catch trực tiếp trong hàm register() của UserController để bắt lỗi và trả về ResponseEntity.badRequest().
Phân tích lỗi AI: Cách làm này đi ngược lại nguyên lý AOP và Separation of Concerns. Nó sinh ra code lặp (boilerplate) rải rác ở mọi controller, khó bảo trì và không đảm bảo format JSON đồng nhất trên toàn bộ dự án.

Prompt 2: "Không dùng try-catch trong controller. Tôi muốn bắt lỗi tập trung bằng AOP. Hãy dùng @RestControllerAdvice và @ExceptionHandler để bắt IllegalArgumentException, trả về JSON có format {"error": "INVALID_INPUT", "message": "chi tiết lỗi"}."
Kết quả AI lần 2: AI đã tạo class GlobalExceptionHandler chuẩn với annotation @RestControllerAdvice, tách biệt hoàn toàn logic xử lý lỗi khỏi Controller.

3.Phân tích lỗi AI & Giải thích thực tế
Vì sao không nên dùng try-catch lồng ghép trong Controller?
-Trong thực tế, một dự án có hàng trăm API. Nếu dùng try-catch rải rác ở từng Controller, code sẽ bị phình to, lộn xộn (vì Controller phải lo cả logic bắt lỗi thay vì chỉ định tuyến request).
-Rủi ro bỏ sót exception rất cao, dẫn đến các lỗi 500 bất ngờ.
-Format thông báo lỗi khó đồng nhất (API A trả JSON thế này, API B trả thế khác), làm Frontend rất khó xử lý.

Lợi ích của @RestControllerAdvice: Đóng vai trò như một "màng lọc" (Aspect) bao bọc toàn bộ các Controller. Bất cứ khi nào Service ném ra Exception, luồng xử lý sẽ tự động bị cắt ngắn và chuyển hướng đến Handler tập trung. Code Controller vô cùng sạch sẽ, đảm bảo tính nhất quán 100% cho mọi response báo lỗi.

PHẦN 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG VỚI AI

Nhiệm vụ 1: Đề xuất Giải pháp Công nghệ 
Prompt gửi AI: "Tôi cần xây dựng một ứng dụng Web nguyên khối (Monolithic) quản lý triển lãm nghệ thuật. Yêu cầu: có 3 role, upload ảnh, phân trang/tìm kiếm động, và xử lý transaction đồng thời cho mua vé. Hãy đề xuất Tech Stack và lý do."
Giải pháp AI đề xuất:
-Backend: Java Spring Boot (Hỗ trợ ORM phân trang, Spring Security cho Role, Spring Data JPA Specification cho tìm kiếm động, @Transactional cho mua vé).
-Database: PostgreSQL (Hỗ trợ tốt transaction, lưu trữ quan hệ phức tạp).
-Storage: Cloudinary / AWS S3 (Lưu trữ ảnh upload).
-Frontend: ReactJS / VueJS.
Nhận xét phản biện: Tôi đồng ý với đề xuất này.
-Thứ nhất, do dự án là Web nguyên khối và yêu cầu tính nhất quán dữ liệu (Transaction) cao khi mua vé, RDBMS như PostgreSQL là bắt buộc thay vì NoSQL.
-Thứ hai, Spring Data JPA cung cấp sẵn Pageable và Specification giải quyết cực kỳ gọn gàng bài toán phân trang và tìm kiếm động (tìm theo tên, thể loại, khoảng giá) mà không cần viết chuỗi SQL thuần dài dòng.
-Thứ ba, việc lưu trữ ảnh tác phẩm (upload) không nên lưu dạng BLOB vào CSDL vì làm phình database và chậm truy vấn, đưa lên Cloud Storage/S3 là best practice.

Nhiệm vụ 2: Phân tích Thực thể 
Prompt gửi AI: "Từ nghiệp vụ quản lý ArtExhibition (User có 3 role, Artwork có upload ảnh và tìm kiếm động, Ticket bán vé có hạn và VIP ưu tiên 24h). Hãy bóc tách các thực thể CSDL và các thuộc tính quan trọng, không dùng mảng."

Danh sách Entities:
User: id, username, password, phone, role (Khách, Họa sĩ, Admin)
Exhibition: id, name, startTime, endTime, maxTickets
Artwork: id, title, imageUrl, genre, price, artistId (FK User), exhibitionId (FK Exhibition)
Ticket: id, type (NORMAL, VIP), price, exhibitionId (FK Exhibition), orderId (FK TicketOrder)
TicketOrder: id, totalAmount, orderDate, userId (FK User)
Giải thích thiết kế: Tách TicketOrder (Giỏ hàng/Đơn hàng) ra khỏi Ticket (Vé) để đảm bảo khi nhiều người mua vé cùng lúc, ta chỉ cần lock (Transaction) ở cấp độ row của từng Ticket được gán vào Order, tránh lock toàn bộ bảng Exhibition.

Nhiệm vụ 3: Thiết kế sơ đồ quan hệ thực thể (ERD)
Prompt gửi AI: "Từ các thực thể trên, hãy sinh ra mã Mermaid vẽ sơ đồ ERD hoàn chỉnh có chỉ định khóa chính (PK) và khóa ngoại (FK)."
Hình ảnh ERD: Xem tại docs/erd_diagram.png
-Mã Mermaid:
erDiagram
    USER ||--o{ ARTWORK : creates
    USER ||--o{ TICKET_ORDER : purchases
    ARTWORK }o--|| EXHIBITION : belongs_to
    TICKET }o--|| EXHIBITION : is_for
    TICKET_ORDER ||--|{ TICKET : contains

    USER {
        Long id PK
        String username
        String password
        String phone
        String role "Khách tham quan, Họa sĩ, Quản trị viên"
    }

    ARTWORK {
        Long id PK
        String title
        String image_url
        String genre
        Double price
        Long artist_id FK
        Long exhibition_id FK
    }

    EXHIBITION {
        Long id PK
        String name
        DateTime start_time
        DateTime end_time
        Integer max_tickets
    }

    TICKET {
        Long id PK
        String type "NORMAL, VIP"
        Double price
        Long exhibition_id FK
        Long order_id FK
    }

    TICKET_ORDER {
        Long id PK
        Double total_amount
        DateTime order_date
        Long user_id FK
    }