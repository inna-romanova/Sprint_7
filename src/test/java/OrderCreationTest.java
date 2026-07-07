import io.qameta.allure.junit4.DisplayName;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.example.model.Order;
import org.example.steps.OrderClient;
import net.datafaker.Faker;
import java.util.Arrays;
import java.util.List;
import static org.hamcrest.Matchers.notNullValue;
import static org.apache.http.HttpStatus.SC_CREATED;

@RunWith(Parameterized.class)
public class OrderCreationTest extends BaseApiTest {
    private final List<String> colors;
    private OrderClient orderClient;
    private final Faker faker = new Faker();
    private Integer orderTrack;

    public OrderCreationTest(List<String> colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Тестируемый цвет: {0}")
    public static Object[][] getColorData() {
        return new Object[][]{
                {Arrays.asList("BLACK")},
                {Arrays.asList("GREY")},
                {Arrays.asList("BLACK", "GREY")},
                {Arrays.asList()}
        };
    }

    @Before
    @Override
    public void setUp() {
        super.setUp();
        orderClient = new OrderClient();
    }

    @After
    public void tearDown() {
        // Ревью: Гарантированная зачистка (отмена) заказа после каждого теста
        if (orderTrack != null) {
            try {
                orderClient.cancel(orderTrack);
            } catch (Exception e) {
                // Игнорируем ошибки при отмене
            }
        }
    }

    @Test
    @DisplayName("Параметризованное создание заказа с проверкой track-номера (статус 201)")
    public void createOrderSuccessCheckTrack() {
        Order order = new Order(
                faker.name().firstName(),
                faker.name().lastName(),
                faker.address().streetAddress(),
                "4",
                faker.phoneNumber().cellPhone(),
                2,
                "2026-12-05",
                faker.lorem().sentence(),
                colors
        );

        orderTrack = orderClient.create(order)
                .then()
                .statusCode(SC_CREATED) // Заменили 201 на константу SC_CREATED
                .body("track", notNullValue())
                .extract().path("track");
    }
}

