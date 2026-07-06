import io.qameta.allure.junit4.DisplayName;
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

@RunWith(Parameterized.class)
public class OrderCreationTest extends BaseApiTest {
    private final List<String> colors;
    private OrderClient orderClient;
    private final Faker faker = new Faker();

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

        orderClient.create(order)
                .then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}

