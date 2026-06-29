public interface TransferStrategy {
    double calculateFee(double amount);
    void processTransferLogic();
}