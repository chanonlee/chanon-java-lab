package domain.purchase;

import domain.abstractDomain.MaterialSpec;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PurchaseMaterial{

    private MaterialSpec materialSpec;

    private BigDecimal netContent;

    private String itemName;

    private String supplierName;

    /**
     * 原料成本
     */
    private BigDecimal cost;

    public PurchaseMaterial(MaterialSpec spec, BigDecimal netContent, BigDecimal cost, String itemName, String supplierName){
        this.materialSpec = spec;
        this.netContent = netContent;
        this.cost = cost;
        this.itemName = itemName;
        this.supplierName = supplierName;
    }

    @Override
    public String toString() {
        return "PurchaseMaterial{" +
                "materialSpec=" + materialSpec +
                ", netContent=" + netContent +
                ", itemName='" + itemName + '\'' +
                ", supplierName='" + supplierName + '\'' +
                ", cost=" + cost +
                '}';
    }
}
