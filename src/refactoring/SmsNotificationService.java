public class SmsNotificationService implements NotificationService {
    @Override
    public void sendNotification(String phone, String message) {
        System.out.println("Sending SMS to " + phone + ": " + message);
    }
}