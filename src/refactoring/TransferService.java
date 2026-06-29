public class TransferService {
    private final TransferStrategyFactory strategyFactory;
    private final NotificationService notificationService;

    // Injection qua constructor
    public TransferService(TransferStrategyFactory strategyFactory, NotificationService notificationService) {
        this.strategyFactory = strategyFactory;
        this.notificationService = notificationService;
    }

    // Giữ nguyên signature của đề bài
    public Transaction processTransfer(Account sender, Account receiver, double amount, String transferType) {
        if (sender.getBalance() < amount) throw new RuntimeException("Insufficient balance");

        // Lấy chiến lược phù hợp từ Factory thay vì dùng if-else
        TransferStrategy strategy = strategyFactory.getStrategy(transferType);
        
        double fee = strategy.calculateFee(amount);
        strategy.processTransferLogic();

        // Logic trừ tiền (đã rút gọn)
        
        // Gửi thông báo
        notificationService.sendNotification(sender.getPhone(), "Transaction completed");

        return new Transaction(sender, receiver, amount, fee, "SUCCESS");
    }
}