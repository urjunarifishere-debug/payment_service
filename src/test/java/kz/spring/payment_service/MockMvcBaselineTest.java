package kz.spring.payment_service;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
@SpringBootTest(properties = "payments.indexed=false")
@AutoConfigureMockMvc
class MockMvcBaselineTest {
    @Autowired MockMvc mvc;
    @Test @WithMockUser(username="user1")
    void oneThousandRequests() throws Exception {
        PerformanceMeasurement.run(mvc, "before", false);
    }
}
