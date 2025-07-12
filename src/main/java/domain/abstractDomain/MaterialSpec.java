package domain.abstractDomain;

import lombok.Data;

/**
 * 物料抽象类
 */
@Data
public class MaterialSpec{
    private final String id;          // 唯一标识（如"T001"）
    private final String name;        // 名称（如"捷荣T001红茶"）
    private final String unit;

    public MaterialSpec(String id, String name, String unit){
        this.id = id;
        this.name = name;
        this.unit = unit;
    }

    @Override
    public String toString() {
        return "MaterialSpec{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", unit='" + unit + '\'' +
                '}';
    }
}
