package recipe;

import domain.Product;
import domain.abstractDomain.MaterialSpec;
import domain.abstractDomain.SemiProductSpec;
import domain.purchase.PurchaseMaterial;
import domain.recipe.RecipeMaterial;
import domain.recipe.RecipeSemiFinishedProduct;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Menu {

    public static Map<String, MaterialSpec> materialSpecMap;

    public static Map<String, SemiProductSpec> semiProductSpecMap;

    /**
     * 可采购清单
     */
    public static Map<String, PurchaseMaterial> purchaseMaterialMap;

    public static Map<String, Product> productMap;

    public static BigDecimal cost;

    public Menu(){
        initMaterialSpec();
    }

    public void purchase(String materialSpecId){
        PurchaseMaterial material = purchaseMaterialMap.get(materialSpecId);
        if(material == null){
            throw new RuntimeException("没有这个物料, id="+materialSpecId);
        }
        cost = cost.subtract(material.getCost());

    }

    private void initMaterialSpecWithDuckDb() throws SQLException {
        // 1. 建立连接
        Connection conn = DriverManager.getConnection("jdbc:duckdb:");

        // 2. 创建表并导入 CSV
        try (Statement stmt = conn.createStatement()) {
            // 创建表结构匹配 CSV
            stmt.execute("CREATE TABLE material_specs (id VARCHAR, name VARCHAR, unit VARCHAR)");

            // 导入 CSV 数据
            String importSQL = String.format(
                    "INSERT INTO material_specs SELECT * FROM read_csv_auto('%s')",
                    "/spec/material_spec.csv"
            );
            stmt.execute(importSQL);
        }

        // 3. 查询数据并构建对象
        String querySQL = "SELECT id, name, unit FROM material_specs";
        try (PreparedStatement pstmt = conn.prepareStatement(querySQL);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                MaterialSpec spec = new MaterialSpec(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("unit")
                );
                materialSpecMap.put(spec.getId(), spec);
            }
        }

        // 4. 关闭连接
        conn.close();
    }


    private void initMaterialSpec(){
        MaterialSpec materialSpec1 = new MaterialSpec(
                "MA001",
                "淡奶",
                "G"
        );
        MaterialSpec materialSpec2 = new MaterialSpec(
                "MA002",
                "红茶",
                "G"
        );
        MaterialSpec materialSpec3 = new MaterialSpec(
                "MA003",
                "水",
                "G"
        );
        MaterialSpec materialSpec4 = new MaterialSpec(
                "MA004",
                "白糖",
                "G"
        );
        Map<String, MaterialSpec> map = new HashMap<>();
        map.put(materialSpec1.getId(), materialSpec1);
        map.put(materialSpec2.getId(), materialSpec2);
        map.put(materialSpec3.getId(), materialSpec3);
        map.put(materialSpec4.getId(), materialSpec4);
        this.materialSpecMap = map;
        try{
            initMaterialSpecWithDuckDb();
        }catch (Exception e){
            e.printStackTrace();
            throw new RuntimeException("初始化失败MaterialSpec失败");
        }

        SemiProductSpec.MaterialComponent component1 = new SemiProductSpec.MaterialComponent(
                materialSpec2,
                new BigDecimal(100)
        );
        SemiProductSpec.MaterialComponent component2 = new SemiProductSpec.MaterialComponent(
                materialSpec3,
                new BigDecimal(2500)
        );

        SemiProductSpec spec1 = new SemiProductSpec(
                "SEMI001",
                "丝袜奶茶茶胆",
                "G",
                Arrays.asList(component1, component2),
                new BigDecimal(2000)
        );
        this.semiProductSpecMap = new HashMap<>(Collections.singletonMap(spec1.getId(), spec1));

        RecipeMaterial recipeMaterial1 = new RecipeMaterial(
                materialSpec1,
                new BigDecimal(60)
        );
        RecipeMaterial recipeMaterial2 = new RecipeMaterial(
                materialSpec4,
                new BigDecimal(10)
        );
        RecipeSemiFinishedProduct recipeSemiFinishedProduct = new RecipeSemiFinishedProduct(
                spec1,
                new BigDecimal(130)
        );
        Product product1 = new Product(
                "港式丝袜奶茶",
                new BigDecimal(17),
                Arrays.asList(recipeMaterial1, recipeMaterial2),
                Arrays.asList(recipeSemiFinishedProduct));

        this.productMap = Collections.singletonMap(product1.getProductName(), product1);

        PurchaseMaterial purchaseMaterial1 = new PurchaseMaterial(
                materialSpec1,
                new BigDecimal(410),
                new BigDecimal(12.35),
                "雀巢三花全脂淡奶",
                "达米亚烘焙"

        );
        PurchaseMaterial purchaseMaterial2 = new PurchaseMaterial(
                materialSpec2,
                new BigDecimal(170),
                new BigDecimal(17.7),
                "捷荣T001拼配茶锡兰红茶",
                "创食食品专营"
                );
        PurchaseMaterial purchaseMaterial3 = new PurchaseMaterial(
                materialSpec3,
                new BigDecimal(1000000000),
                new BigDecimal(0),
                "自来水",
                "自来水公司"
                );
        PurchaseMaterial purchaseMaterial4 = new PurchaseMaterial(
                materialSpec4,
                new BigDecimal(2500),
                new BigDecimal(29.99),
                "甘蔗白砂糖",
                "茗阁号旗舰店"
                );
        Map<String, PurchaseMaterial> purchaseMaterialMap = new HashMap<>();
        purchaseMaterialMap.put(purchaseMaterial1.getMaterialSpec().getId(), purchaseMaterial1);
        purchaseMaterialMap.put(purchaseMaterial2.getMaterialSpec().getId(), purchaseMaterial2);
        purchaseMaterialMap.put(purchaseMaterial3.getMaterialSpec().getId(), purchaseMaterial3);
        purchaseMaterialMap.put(purchaseMaterial4.getMaterialSpec().getId(), purchaseMaterial4);
        this.purchaseMaterialMap = purchaseMaterialMap;
    }

    public PurchaseMaterial getPurchaseMaterial(String itemId){
        return purchaseMaterialMap.get(itemId);
    }

    public SemiProductSpec getSemiProductSpec(String itemId){
        return semiProductSpecMap.get(itemId);
    }

    public Product getProduct(String productName){
        return productMap.get(productName);
    }

}
