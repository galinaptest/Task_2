package requests.body;

import java.util.ArrayList;

public class OrdersCreateRequest {
    private ArrayList<String> ingredients;

    public OrdersCreateRequest(ArrayList<String> ingredients) {
        this.ingredients = ingredients;
    }

    public OrdersCreateRequest() {
    }

    public ArrayList<String> getIngredients() {
        return ingredients;
    }

    public void setIngredients(ArrayList<String> ingredients) {
        this.ingredients = ingredients;
    }
}
