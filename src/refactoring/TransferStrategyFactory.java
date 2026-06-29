import java.util.HashMap;
import java.util.Map;

public class TransferStrategyFactory {
    private final Map<String, TransferStrategy> strategies = new HashMap<>();

    public TransferStrategyFactory() {
        // Đăng ký các strategy có sẵn
        strategies.put("INTERNAL", new InternalTransferStrategy());
        strategies.put("DOMESTIC_BANK", new DomesticTransferStrategy());
        strategies.put("INTERNATIONAL", new InternationalTransferStrategy());
    }

    public TransferStrategy getStrategy(String transferType) {
        TransferStrategy strategy = strategies.get(transferType);
        if (strategy == null) {
            throw new RuntimeException("Transfer type not supported");
        }
        return strategy;
    }
    
    // Method này đảm bảo khi thêm ngân hàng mới, chỉ cần gọi register, không sửa core logic
    public void registerStrategy(String type, TransferStrategy strategy) {
        strategies.put(type, strategy);
    }
}