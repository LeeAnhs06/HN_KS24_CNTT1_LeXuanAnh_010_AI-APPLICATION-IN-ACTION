public class PushNotificationService implements NotificationService {
    @Override
    public void sendNotification(String phone, String message) {
        System.out.println("Sending Push Notification to device of " + phone + " about transaction...");
    }
}