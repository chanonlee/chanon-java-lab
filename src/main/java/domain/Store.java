package domain;

import lombok.Data;
import recipe.Menu;
import domain.abstractDomain.SemiProductSpec;
import domain.purchase.PurchaseMaterial;
import domain.stock.StockMaterial;
import domain.stock.StockSemiProduct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class Store {

    private Menu menu;

    private String storeName;

    private Map<String, StockMaterial> stockMaterialMap;

    private Map<String, StockSemiProduct> stockSemiProductMap;

    private BigDecimal savings;

    public Store(Menu menu, String storeName, BigDecimal savings){
        this.menu = menu;
        this.storeName = storeName;
        this.stockMaterialMap = new HashMap<>();
        this.stockSemiProductMap = new HashMap<>();
        this.savings = savings;
    }

    public void sale(String productName) {
        Product product = menu.getProduct(productName);
        if(product == null){
            throw new RuntimeException("没有这个产品 "+productName);
        }
        Map<String, BigDecimal> usedMaterial = product.getUsedMaterial();
        for(String specId : usedMaterial.keySet()){
            deductMaterialStock(specId, usedMaterial.get(specId));
        }
        Map<String, BigDecimal> usedSemi = product.getUsedSemiProduct();
        for(String specId : usedSemi.keySet()){
            deductSemiProductStock(specId, usedSemi.get(specId));
        }
        this.savings = savings.add(product.getPrice()).setScale(2, RoundingMode.HALF_UP);
    }

    public void purchase(String specId) {
        PurchaseMaterial purchaseMaterial = menu.getPurchaseMaterial(specId);
        if (purchaseMaterial != null) {
            // 构建日志输出
            StringBuilder log = new StringBuilder("\n[采购操作] ");
            log.append("物料名称: ").append(purchaseMaterial.getMaterialSpec().getName()).append("\n");
            log.append(String.format("  - 规格ID    : %s\n", specId));
            log.append(String.format("  - 采购量    : %s %s\n",
                    purchaseMaterial.getNetContent().setScale(2, RoundingMode.HALF_UP),
                    purchaseMaterial.getMaterialSpec().getUnit()));
            log.append(String.format("  - 成本      : ¥%s\n",
                    purchaseMaterial.getCost().setScale(2, RoundingMode.HALF_UP)));

            // 扣款操作
            savings = savings.subtract(purchaseMaterial.getCost()).setScale(2, RoundingMode.HALF_UP);

            StockMaterial stock = stockMaterialMap.get(purchaseMaterial.getMaterialSpec().getId());
            if (stock == null) {
                // 新增库存项
                stock = new StockMaterial(
                        purchaseMaterial.getMaterialSpec(),
                        purchaseMaterial.getNetContent()
                );
                stockMaterialMap.put(purchaseMaterial.getMaterialSpec().getId(), stock);
                log.append("  - 库存状态  : 新物料入库 ✅\n");
            } else {
                // 更新库存
                BigDecimal oldQty = stock.getCurrentQty();
                stock.setCurrentQty(oldQty.add(purchaseMaterial.getNetContent()));
                log.append(String.format("  - 库存变更  : %s → %s %s (+%s)\n",
                        oldQty.setScale(2, RoundingMode.HALF_UP),
                        stock.getCurrentQty().setScale(2, RoundingMode.HALF_UP),
                        stock.getSpec().getUnit(),
                        purchaseMaterial.getNetContent().setScale(2, RoundingMode.HALF_UP)));
            }

            // 补充店铺余额信息
            log.append(String.format("  - 店铺余额  : ¥%s\n", savings));
            log.append("----------------------------------------");
            System.out.println(log);
        }
    }

    private void deductMaterialStock(String specId, BigDecimal usage){
        StockMaterial material = stockMaterialMap.get(specId);
        if(material == null || material.getCurrentQty().compareTo(usage) < 0){
            purchase(specId);
        }
        material = stockMaterialMap.get(specId);
        material.setCurrentQty(material.getCurrentQty().subtract(usage).setScale(2, RoundingMode.HALF_UP));
    }

    private void addSemiProductStock(String specId, BigDecimal output){
        StockSemiProduct stockSemiProduct = stockSemiProductMap.get(specId);
        if(stockSemiProduct == null){
            SemiProductSpec semiProductSpec = this.menu.getSemiProductSpec(specId);
            stockSemiProductMap.put(specId, new StockSemiProduct(
                    semiProductSpec,
                    output
            ));
        }else{
            stockSemiProduct.increase(output);
        }
    }

    private void deductSemiProductStock(String specId, BigDecimal usage){
        StockSemiProduct stockSemiProduct = stockSemiProductMap.get(specId);
        if(stockSemiProduct == null || stockSemiProduct.getCurrentQty().compareTo(usage) < 0){
            makeSemiProduct(specId);
        }
        addSemiProductStock(specId, usage.negate());
    }

    public void makeSemiProduct(String specId){
        SemiProductSpec semiProductSpec = menu.getSemiProductSpec(specId);
        if(semiProductSpec == null){
            throw new RuntimeException("没有这个半成品 " + specId);
        }
        List<SemiProductSpec.MaterialComponent> componentList = semiProductSpec.getComponents();
        for(SemiProductSpec.MaterialComponent component : componentList){
            deductMaterialStock(component.getMaterial().getId(), component.getUsage());
        }
        addSemiProductStock(specId, semiProductSpec.getProductionOutput());

    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n==========  Store Details  ==========\n");
        sb.append(" Store Name      : ").append(storeName).append("\n");
        sb.append(" Savings         : ").append(savings).append("\n");

        sb.append(" Stock Materials :\n");
        if (stockMaterialMap.isEmpty()) {
            sb.append("   - No materials in stock\n");
        } else {
            stockMaterialMap.forEach((name, material) ->
                    sb.append(String.format("   - %-20s : %s %s\n",
                            material.getSpec().getName(),
                            material.getCurrentQty(),
                            material.getSpec().getUnit()))
            );
        }

        sb.append(" Semi-Finished   :\n");
        if (stockSemiProductMap.isEmpty()) {
            sb.append("   - No semi-finished products\n");
        } else {
            stockSemiProductMap.forEach((name, semi) ->
                    sb.append(String.format("   - %-20s : %s %s\n",
                            semi.getSpec().getName(),
                            semi.getCurrentQty(),
                            semi.getSpec().getUnit()))
            );
        }
        sb.append("=====================================");
        return sb.toString();
    }
}
