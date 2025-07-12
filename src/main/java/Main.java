import recipe.Menu;
import domain.Store;

import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) throws ClassNotFoundException {

        Class.forName("org.duckdb.DuckDBDriver");

        Menu menu = new Menu();
        Store store = new Store(
                menu,
                "白云间小店",
                new BigDecimal(100)
        );
        System.out.println(store);
        int max = 200;
        for(int i = 0; i < max; i++){
            store.sale("港式丝袜奶茶");
        }
        System.out.println(store);
    }
}

