package domain.stock;

import domain.abstractDomain.SemiProductSpec;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockSemiProduct{
    private final SemiProductSpec spec;
    private BigDecimal currentQty;

    public StockSemiProduct(SemiProductSpec spec){
        this.spec = spec;
        currentQty = BigDecimal.ZERO;
    }

    public StockSemiProduct(SemiProductSpec spec, BigDecimal output){
        this.spec = spec;
        currentQty = output;
    }

    // 增加库存（采购入库）
    public void increase(BigDecimal amount) {
        currentQty = currentQty.add(amount);
    }

    // 减少库存（生产消耗）
    public void decrease(BigDecimal amount) {
        if (currentQty.compareTo(amount) < 0) {
            throw new RuntimeException("库存不足: " + spec.getName());
        }
        currentQty = currentQty.subtract(amount);
    }
}