import io.qameta.allure.junit4.DisplayName;
import org.junit.Before;
import org.junit.Test;
import org.example.steps.OrderClient;
import static org.hamcrest.Matchers.*;

public class OrderListTest extends BaseApiTest {
    private OrderClient orderClient;

    @Before
    @Override
    public void setUp() {
        super.setUp();
        orderClient = new OrderClient();
    }

    @Test
    @DisplayName("Запрос возвращает список заказов (статус 200)")
    public void getOrderListReturnsOrders() {
        orderClient.getList()
                .then()
                .statusCode(200)
                .body("orders", isA(java.util.List.class))
                .body("orders", not(empty()));
    }
}

