package domain.recipe;

import domain.abstractDomain.MaterialSpec;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 配方项（用量动态关联采购成本）
 */
@Data
public class RecipeMaterial {
    private final MaterialSpec spec;  // 关联规格（含单价）
    private final BigDecimal usage;   // 用量（单位与MaterialSpec.unit一致）

    public RecipeMaterial(MaterialSpec spec, BigDecimal usage) {
        this.spec = spec;
        this.usage = usage;
    }
}