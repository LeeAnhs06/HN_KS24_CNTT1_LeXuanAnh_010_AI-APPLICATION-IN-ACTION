public class InternationalTransferStrategy implements TransferStrategy {
    @Override
    public double calculateFee(double amount) { return amount * 0.03 + 50000; }

    @Override
    public void processTransferLogic() {
        System.out.println("Connecting to SWIFT API...");
    }
}