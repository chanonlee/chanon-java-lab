package domain.abstractDomain;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * 半成品抽象类
 */
@Data
public class SemiProductSpec {
    private final String id;                   // 半成品唯一标识（如"TB001"）
    private final String name;                 // 半成品名称（如"茶胆"）
    private final String unit;                 // 半成品单位（如"份"）
    private final List<MaterialComponent> components;  // 组成成分（原材料或下级半成品）
    private final BigDecimal productionOutput; // 总制备量（用这些成分能生产多少单位半成品）

    /**
     * 半成品组成成分（不可变）
     */
    @Data
    public static class MaterialComponent {
        private final MaterialSpec material;  // 关联的物料规格（可以是原材料或半成品）
        private final BigDecimal usage;       // 每单位半成品需要消耗的物料量

        public MaterialComponent(MaterialSpec material, BigDecimal usage) {
            this.material = material;
            this.usage = usage;
        }
    }

    /**
     * 构造方法（强制要求组件和产量）
     */
    public SemiProductSpec(String id, String name, String unit,
                           List<MaterialComponent> components,
                           BigDecimal productionOutput) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.components = Collections.unmodifiableList(components); // 不可变列表
        this.productionOutput = productionOutput;
    }
}