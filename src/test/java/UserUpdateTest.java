import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.UserLoginRequest;
import requests.body.UserRegisterRequest;
import requests.body.UserUpdateRequest;
import response.body.UserRegisterResponse;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserUpdateTest extends BaseTest{
    @ParameterizedTest
    @MethodSource("dataProviderNew")
    @DisplayName("Check success response of /user with authorization")
    @Description("Success user update with authorization")
    public void patchUserUpdateWithAuthSuccess(String email,String password, String name, String newEmail, String newName) {
        postUserRegistration(email,password,name);
        Response response = postUserLogin(email,password);
        String token = response.as(UserRegisterResponse.class).getAccessToken();
patchUserUpdate(newEmail,name,token).then().assertThat().statusCode(200)
        .and().assertThat().body("user.email", equalTo(newEmail));
patchUserUpdate(newEmail,newName,token).then().assertThat().statusCode(200)
        .and().assertThat().body("user.name", equalTo(newName));
        deleteUser(token);
    }
    @ParameterizedTest
    @MethodSource("dataProviderNew")
    @DisplayName("Check error response of /user without authorization")
    @Description("User update error for update without authorization")
    public void patchUserUpdateWithoutAuthError(String email,String password, String name, String newEmail, String newName) {
        patchUserUpdateWithotAuth(newEmail,newName).then().assertThat().statusCode(401)
                .and().assertThat().body("message", equalTo("You should be authorised"));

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
    @Step("Send PATCH request to /user")
    public Response patchUserUpdate(String email, String name, String accessToken) {
        UserUpdateRequest user = new UserUpdateRequest(email,name);
        Response response =  given()
                .header("Content-Type", "application/json")
                .header("Authorization", accessToken)
                .and()
                .body(user)
                .patch("/api/auth/user");
        return response;
    }
    @Step("Send PATCH request to /user")
    public Response patchUserUpdateWithotAuth(String email, String name) {
        UserUpdateRequest user = new UserUpdateRequest(email,name);
        Response response =  given()
                .header("Content-Type", "application/json")
                .and()
                .body(user)
                .patch("/api/auth/user");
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
    private static Stream<Arguments> dataProviderNew() {
        return Stream.of(
                Arguments.of("test_user3602@yandex.ru","qwerty","TestUser","test_user3702@yandex.ru","TestUserNEW")
        );
    }
}
