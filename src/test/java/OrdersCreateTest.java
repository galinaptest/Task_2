import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.OrdersCreateRequest;
import requests.body.UserLoginRequest;
import requests.body.UserRegisterRequest;
import response.body.IngredientsResponse;
import response.body.UserRegisterResponse;

import java.util.ArrayList;
import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class OrdersCreateTest extends BaseTest{
    @Test
    @DisplayName("Check success response of /orders without authorization")
    @Description("Success order create without authorization")
    public void postOrderWithoutAuthSuccess() {
        ArrayList<String> ingredients = new ArrayList<>();
      String ingredientOne = getIngredients().as(IngredientsResponse.class).getData().get(0).get_id();
        String ingredientTwo = getIngredients().as(IngredientsResponse.class).getData().get(1).get_id();
        ingredients.add(ingredientOne);
        ingredients.add(ingredientTwo);
postOrdersWithoutAuth(ingredients).then().assertThat().statusCode(200);
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check success response of /orders with authorization")
    @Description("Success order create with authorization")
    public void postOrderWithAuthSuccess(String email,String password, String name) {
        postUserRegistration(email,password,name);
        Response response = postUserLogin(email,password);
        String token = response.as(UserRegisterResponse.class).getAccessToken();
        ArrayList<String> ingredients = new ArrayList<>();
        String ingredientOne = getIngredients().as(IngredientsResponse.class).getData().get(0).get_id();
        String ingredientTwo = getIngredients().as(IngredientsResponse.class).getData().get(1).get_id();
        ingredients.add(ingredientOne);
        ingredients.add(ingredientTwo);
        postOrdersWithAuth(ingredients,token).then().assertThat().statusCode(200)
                .and().assertThat().body("order._id",notNullValue())
                .and().assertThat().body("order.owner.email", equalTo(email));
        deleteUser(token);
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check error response of /orders without ingredients")
    @Description("Error in order create without ingredients")
    public void postOrderWithoutIngredientsError(String email,String password, String name) {
        postUserRegistration(email,password,name);
        Response response = postUserLogin(email,password);
        String token = response.as(UserRegisterResponse.class).getAccessToken();
        ArrayList<String> ingredients = new ArrayList<>();
        postOrdersWithAuth(ingredients,token).then().assertThat().statusCode(400)
                .and().assertThat().body("message", equalTo("Ingredient ids must be provided"));
        deleteUser(token);
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check error response of /orders with wrong ingredients hash")
    @Description("Error in order create with wrong ingredients hash")
    public void postOrderWithWrongHashIngredientsError(String email,String password, String name) {
        postUserRegistration(email,password,name);
        Response response = postUserLogin(email,password);
        String token = response.as(UserRegisterResponse.class).getAccessToken();
        ArrayList<String> ingredients = new ArrayList<>();
        String ingredient = getIngredients().as(IngredientsResponse.class).getData().get(0).get_id();
        char newChar = '7';
        String wrongHash = ingredient.substring(0, ingredient.length() - 1) + newChar;
        ingredients.add(wrongHash);
        postOrdersWithAuth(ingredients,token).then().assertThat().statusCode(400)
                .and().assertThat().body("message", equalTo("One or more ids provided are incorrect"));
        deleteUser(token);
    }
    //шаги
    @Step("Send POST request to /register")
    public void postUserRegistration(String email, String password, String name) {
        UserRegisterRequest user = new UserRegisterRequest(email,password,name);
        given()
                .header("Content-Type", "application/json")
                .and()
                .body(user)
                .post("/api/auth/register");

    }
    @Step("Send POST request to /login")
    public Response postUserLogin(String email, String password) {
        UserLoginRequest user = new UserLoginRequest(email,password);
        Response response =  given()
                .header("Content-Type", "application/json")
                .and()
                .body(user)
                .post("/api/auth/login");
        return response;
    }

    @Step("Send DELETE request to /user")
    public void deleteUser(String accessToken){
        given()
                .header("Content-Type", "application/json")
                .header("Authorization", accessToken)
                .delete("/api/auth/user");
    }
    @Step("Send GET request to /ingredients")
    public Response getIngredients(){
       Response response = given()
                .header("Content-Type", "application/json")
                .get("/api/ingredients");
        return response;
    }
    @Step("Send POST request to /orders without auth")
    public Response postOrdersWithoutAuth(ArrayList<String> ingredients) {
        OrdersCreateRequest order = new OrdersCreateRequest(ingredients);
        Response response =  given()
                .header("Content-Type", "application/json")
                .and()
                .body(order)
                .post("/api/orders");
        return response;
    }
    @Step("Send POST request to /orders with auth")
    public Response postOrdersWithAuth(ArrayList<String> ingredients,String accessToken) {
        OrdersCreateRequest order = new OrdersCreateRequest(ingredients);
        Response response =  given()
                .header("Content-Type", "application/json")
                .header("Authorization", accessToken)
                .and()
                .body(order)
                .post("/api/orders");
        return response;
    }

    //тестовые данные
    private static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("test_user3602@yandex.ru","qwerty","TestUser")
        );
    }

}
