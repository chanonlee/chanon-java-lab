package domain.stock;

import domain.abstractDomain.MaterialSpec;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class StockMaterial{
    private final MaterialSpec spec;  // 关联规格（含单价和单位）
    private BigDecimal currentQty;    // 当前库存量

    public StockMaterial(MaterialSpec spec, BigDecimal initialQty) {
        this.spec = spec;
        this.currentQty = initialQty;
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
