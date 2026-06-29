public class InternalTransferStrategy implements TransferStrategy {
    @Override
    public double calculateFee(double amount) { return 0; }

    @Override
    public void processTransferLogic() {
        System.out.println("Processing internal system transfer...");
    }
}