import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.example.model.Courier;
import org.example.steps.CourierClient;
import net.datafaker.Faker;
import static org.hamcrest.Matchers.*;

public class CreateCourierTest extends BaseApiTest {
    private CourierClient client;
    private final Faker faker = new Faker();
    private Courier courier;
    private Integer courierId;

    @Before
    @Override
    public void setUp() {
        super.setUp();
        client = new CourierClient();
        courier = new Courier(faker.name().username(), faker.internet().password(), faker.name().firstName());
    }

    @After
    public void tearDown() {
        if (courierId != null) {
            client.delete(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера (статус 201, ok: true)")
    public void createCourierSuccess() {
        client.create(courier)
                .then()
                .statusCode(201)
                .body("ok", is(true));

        Response loginResponse = client.login(courier);
        courierId = loginResponse.then().extract().path("id");
    }

    @Test
    @DisplayName("Нельзя создать курьера с дублирующимся логином (статус 409)")
    public void createDuplicateCourierFails() {
        client.create(courier);


        client.create(courier)
                .then()
                .statusCode(409)
                .body("message", containsString("Этот логин уже используется"));

        try {
            courierId = client.login(courier).then().extract().path("id");
        } catch (Exception e) {
            courierId = null;
        }
    }

    @Test
    @DisplayName("Нельзя создать курьера без логина (статус 400)")
    public void createCourierWithoutLoginFails() {
        Courier courierWithoutLogin = new Courier("", faker.internet().password(), faker.name().firstName());

        client.create(courierWithoutLogin)
                .then()
                .statusCode(400)
                .body("message", containsString("Недостаточно данных"));
    }
}
