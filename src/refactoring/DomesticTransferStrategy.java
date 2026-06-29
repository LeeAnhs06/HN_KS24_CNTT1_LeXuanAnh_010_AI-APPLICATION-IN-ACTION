public class DomesticTransferStrategy implements TransferStrategy {
    @Override
    public double calculateFee(double amount) { return amount * 0.01; }

    @Override
    public void processTransferLogic() {
        System.out.println("Connecting to Napas API...");
    }
}