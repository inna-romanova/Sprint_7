import io.restassured.RestAssured;
import org.example.data.ApiConstants;
import org.junit.Before;

public class BaseApiTest {

    @Before
    public void setUp() {

        RestAssured.baseURI = ApiConstants.BASE_URL;
    }
}

