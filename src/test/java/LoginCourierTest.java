import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.example.model.Courier;
import org.example.steps.CourierClient;
import net.datafaker.Faker;
import static org.hamcrest.Matchers.*;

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
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Ошибка авторизации при неверном пароле (статус 404)")
    public void loginWithWrongPasswordFails() {
        Courier wrongPassCourier = new Courier(courier.getLogin(), "wrong_pass_secure_1", "");

        client.login(wrongPassCourier)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Ошибка авторизации при незаполненном пароле (статус 400)")
    public void loginWithoutPasswordFails() {
        Courier emptyPassCourier = new Courier(courier.getLogin(), "", "");

        client.login(emptyPassCourier)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}

