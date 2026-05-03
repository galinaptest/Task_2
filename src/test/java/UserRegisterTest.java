import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import requests.body.UserRegisterRequest;
import response.body.UserRegisterResponse;

import java.util.stream.Stream;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserRegisterTest extends BaseTest {

    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Check success response of /register")
    @Description("Check creation of unique user")
    public void postRegisterResponseBodyCheck (String email,String password, String name){
        Response response = postUserRegistration(email,password,name);
        response.then().assertThat().statusCode(200).and()
                .assertThat().
                body("success", equalTo(true));
        deleteUser(response.as(UserRegisterResponse.class).getAccessToken());
    }
    @ParameterizedTest
    @MethodSource("dataProvider")
    @DisplayName("Duplication check")
    @Description("Check disability of creation same users")
    public void postRegisterDuplicationCheck(String email,String password, String name) {
        Response response = postUserRegistration(email,password,name);
        postUserRegistration(email,password,name).then().assertThat().statusCode(403)
                .and().assertThat().body("message", equalTo("User already exists"));
        deleteUser(response.as(UserRegisterResponse.class).getAccessToken());
    }
    @ParameterizedTest
    @MethodSource("missingFieldDataProvider")
    @DisplayName("Check empty required parameters of /register")
    @Description("Check response with empty required parameters")
    public void postRegisterRequiredParametersEmptyCheck(String email,String password, String name) {
       postUserRegistration(email,password,name).then().assertThat().statusCode(403)
               .and().assertThat().body("message", equalTo("Email, password and name are required fields"));
    }

    //шаги
    @Step("Send POST request to /register")
    public Response postUserRegistration(String email,String password, String name) {
        UserRegisterRequest user = new UserRegisterRequest(email,password,name);
        Response response =  given()
                .header("Content-Type", "application/json")
                .and()
                .body(user)
                .post("/api/auth/register");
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
    private static Stream<Arguments> missingFieldDataProvider() {
        return Stream.of(
                Arguments.of("","qwerty","TestUser"),
                Arguments.of("test_user3602@yandex.ru","","TestUser"),
                Arguments.of("test_user3602@yandex.ru","qwerty","")
        );
    }
}
