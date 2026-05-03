import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.UserLoginRequest;
import requests.body.UserRegisterRequest;
import response.body.UserRegisterResponse;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserLoginTest extends BaseTest{
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check success response of /login")
    @Description("Success login with existent user")
    public void postLoginStatusCode(String email,String password, String name) {
        Response response = postUserRegistration(email,password,name);
        postUserLogin(email,password).then().assertThat().statusCode(200)
                .and().assertThat().
                body("success", equalTo(true));
        deleteUser(response.as(UserRegisterResponse.class).getAccessToken());
    }
    @ParameterizedTest
    @MethodSource("dataProviderWrong")
    @DisplayName("Check error for wrong credentials in /login")
    @Description("Check error for wrong login or password")
    public void postLoginWrongCredentials(String email,String password, String name, String wrongEmail, String wrongPassword) {
        Response response = postUserRegistration(email,password,name);
        postUserLogin(wrongEmail,password).then().assertThat().statusCode(401)
                .and()
                .assertThat()
        .body("message", equalTo("email or password are incorrect"));
        postUserLogin(email,wrongPassword).then().assertThat().statusCode(401)
                .and()
                .assertThat()
        .body("message", equalTo("email or password are incorrect"));
        deleteUser(response.as(UserRegisterResponse.class).getAccessToken());
    }

    //шаги
    @Step("Send POST request to /register")
    public Response postUserRegistration(String email, String password, String name) {
        UserRegisterRequest user = new UserRegisterRequest(email,password,name);
        Response response =  given()
                .header("Content-Type", "application/json")
                .and()
                .body(user)
                .post("/api/auth/register");
        return response;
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
    //тестовые данные
    private static Stream<Arguments> dataProvider() {
        return Stream.of(
                Arguments.of("test_user3602@yandex.ru","qwerty","TestUser")
        );
    }
    private static Stream<Arguments> dataProviderWrong() {
        return Stream.of(
                Arguments.of("test_user3602@yandex.ru","qwerty","TestUser","wrong_email","wrong_password")
        );
    }

}
