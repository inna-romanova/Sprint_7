import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.example.model.Courier;
import org.example.steps.CourierClient;
import net.datafaker.Faker;
import static org.hamcrest.Matchers.*;

// Импортируем  константы статус-кодов
import static org.apache.http.HttpStatus.*;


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
        // Ревью: Вынесли логин в метод tearDown
        try {
            Response loginResponse = client.login(courier);
            courierId = loginResponse.then().extract().path("id");
            if (courierId != null) {
                client.delete(courierId);
            }
        } catch (Exception e) {
            // Игнорируем, если курьер не был создан
        }
    }

    @Test
    @DisplayName("Успешное создание курьера (статус 201, ok: true)")
    public void createCourierSuccess() {
        client.create(courier)
                .then()
                .statusCode(SC_CREATED) // Ревью: Использована константа SC_CREATED вместо 201
                .body("ok", is(true));

    }

    @Test
    @DisplayName("Нельзя создать курьера с дублирующимся логином (статус 409)")
    public void createDuplicateCourierFails() {
        client.create(courier);


        client.create(courier)
                .then()
                .statusCode(SC_CONFLICT)
                .body("message", containsString("Этот логин уже используется"));
    }

    @Test
    @DisplayName("Нельзя создать курьера без логина (статус 400)")
    public void createCourierWithoutLoginFails() {
        Courier courierWithoutLogin = new Courier("", faker.internet().password(), faker.name().firstName());

        client.create(courierWithoutLogin)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", containsString("Недостаточно данных"));

    }

    //Ревью:  создание курьера без пароля
    @Test
    @DisplayName("Нельзя создать курьера без пароля (статус 400)")
    public void createCourierWithoutPasswordFails() {
        Courier courierWithoutPassword = new Courier(faker.name().username(), "", faker.name().firstName());

        client.create(courierWithoutPassword)
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", containsString("Недостаточно данных"));
    }
}
