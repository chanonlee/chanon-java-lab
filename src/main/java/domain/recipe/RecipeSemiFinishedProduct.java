package domain.recipe;

import domain.abstractDomain.SemiProductSpec;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RecipeSemiFinishedProduct {

    private SemiProductSpec spec;

    private BigDecimal usage;

    public RecipeSemiFinishedProduct(SemiProductSpec spec, BigDecimal usage){
        this.spec = spec;
        this.usage = usage;
    }

}
