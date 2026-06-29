import org.springframework.stereotype.Service;

@Service
public class UserRegistrationService {
    public User registerUser(UserRequest request) {
        if (request.getAge() < 18) {
            throw new IllegalArgumentException("Tuổi của người dùng phải từ 18 trở lên");
        }
        
        if (request.getUsername() == null || request.getUsername().isEmpty()) {
            throw new IllegalArgumentException("Tên đăng nhập không được để trống");
        }

        // Logic lưu user vào Database
        return new User(request.getUsername(), request.getAge());
    }
}