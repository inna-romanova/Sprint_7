import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.example.model.Courier;
import org.example.steps.CourierClient;
import net.datafaker.Faker;
import static org.hamcrest.Matchers.*;
import static org.apache.http.HttpStatus.*;


public class LoginCourierTest extends BaseApiTest {
    private CourierClient client;
    private final Faker faker = new Faker();
    private Courier courier;
    private Integer courierId;

    @Before
    @Override
    public void setUp() {
        super.setUp();
        client = new CourierClient(); // Инициализация здесь
        courier = new Courier(faker.name().username(), faker.internet().password(), faker.name().firstName());
        client.create(courier); // Предварительно регистрируем курьера для тестов входа
    }

    @After
    public void tearDown() {

        try {
            Response loginResponse = client.login(courier);
            courierId = loginResponse.then().extract().path("id");
            if (courierId != null) {
                client.delete(courierId);
            }
        } catch (Exception e) {

        }
    }

    @Test
    @DisplayName("Курьер может успешно авторизоваться (статус 200, возвращает id)")
    public void courierLoginSuccess() {
        client.login(courier)
                .then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Ошибка авторизации при неверном пароле (статус 404)")
    public void loginWithWrongPasswordFails() {
        Courier wrongPassCourier = new Courier(courier.getLogin(), "wrong_pass_secure_1", "");

        client.login(wrongPassCourier)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка авторизации при незаполненном пароле (статус 400)")
    public void loginWithoutPasswordFails() {
        Courier emptyPassCourier = new Courier(courier.getLogin(), "", "");

        client.login(emptyPassCourier)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
    @Test
    @DisplayName("Ошибка авторизации при неверном/несуществующем логине (статус 404)")
    public void loginWithWrongLoginFails() {
        // Ревью: Добавлен обязательный тест на неверный логин
        Courier wrongLoginCourier = new Courier("non_existent_courier_login_123", courier.getPassword(), "");

        client.login(wrongLoginCourier)
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка авторизации при незаполненном логине (статус 400)")
    public void loginWithoutLoginFails() {
        // Ревью: Добавлен обязательный тест на пустой логин
        Courier emptyLoginCourier = new Courier("", courier.getPassword(), "");

        client.login(emptyLoginCourier)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}

