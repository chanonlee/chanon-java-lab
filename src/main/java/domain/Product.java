package domain;

import domain.recipe.RecipeMaterial;
import domain.recipe.RecipeSemiFinishedProduct;
import lombok.Data;
import org.apache.commons.collections.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;

@Data
public class Product {

    private String productName;

    private BigDecimal price;

    /**
     * 使用的原料清单
     */
    private List<RecipeMaterial> recipeMaterialList;

    /**
     * 使用的半成品清单
     */
    private List<RecipeSemiFinishedProduct> semiFinishedProducts;

    private Map<String, BigDecimal> usedMaterial;

    private Map<String, BigDecimal> usedSemiProduct;

    /**
     * 公共初始化方法
     */
    public Product(String productName, BigDecimal price, List<RecipeMaterial> recipeMaterialList, List<RecipeSemiFinishedProduct> semiFinishedProducts){
        this.productName = productName;
        this.price = price;
        this.recipeMaterialList = recipeMaterialList == null ? new ArrayList<>():recipeMaterialList;
        this.semiFinishedProducts = semiFinishedProducts == null ? new ArrayList<>():semiFinishedProducts;
        this.usedMaterial = this.calcMaterialUsage();
        this.usedSemiProduct = this.calcSemiProductUsage();
    }

    /**
     * 配置该成品所需的原料清单
     */
    public Map<String, BigDecimal> calcMaterialUsage(){
        Map<String, BigDecimal> usedMaterial = new HashMap<>(this.recipeMaterialList.size());
        if(CollectionUtils.isNotEmpty(this.recipeMaterialList)){
            for(RecipeMaterial material:recipeMaterialList){
                if(usedMaterial.containsKey(material.getSpec().getId())){
                    usedMaterial.put(material.getSpec().getId(), material.getUsage().add(usedMaterial.get(material.getSpec().getId())));
                }
                usedMaterial.put(material.getSpec().getId(), material.getUsage());
            }
        }
        return Collections.unmodifiableMap(usedMaterial);
    }

    /**
     * 配置该成品所需的半成品清单
     */
    public Map<String, BigDecimal> calcSemiProductUsage(){
        Map<String, BigDecimal> usedMaterial = new HashMap<>(this.semiFinishedProducts.size());
        if(CollectionUtils.isNotEmpty(this.semiFinishedProducts)){
            for(RecipeSemiFinishedProduct semiProduct:semiFinishedProducts){
                if(usedMaterial.containsKey(semiProduct.getSpec().getId())){
                    usedMaterial.put(semiProduct.getSpec().getId(), semiProduct.getUsage().add(usedMaterial.get(semiProduct.getSpec().getId())));
                }
                usedMaterial.put(semiProduct.getSpec().getId(), semiProduct.getUsage());
            }
        }
        return Collections.unmodifiableMap(usedMaterial);
    }

}
