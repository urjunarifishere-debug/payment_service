package kz.spring.payment_service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Locale;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.assertj.core.api.Assertions.assertThat;

final class PerformanceMeasurement {
    private PerformanceMeasurement() {}

    static void run(MockMvc mvc, String mode, boolean enforceThreshold) throws Exception {
        String url = "/api/v1/payments?page=0&size=20";

        // Warm-up (50 requests, with Basic Auth)
        for (int i = 0; i < 50; i++) {
            mvc.perform(get(url).with(httpBasic("user1", "password1")))
               .andExpect(status().isOk());
        }

        long[] times = new long[1000];
        int errors = 0;
        long start = System.nanoTime();

        for (int i = 0; i < times.length; i++) {
            long requestStart = System.nanoTime();
            int code = mvc.perform(get(url).with(httpBasic("user1", "password1")))
                          .andReturn().getResponse().getStatus();
            times[i] = System.nanoTime() - requestStart;
            if (code != 200) errors++;
        }

        double seconds = (System.nanoTime() - start) / 1e9;
        double mean = Arrays.stream(times).average().orElseThrow() / 1e6;
        Arrays.sort(times);
        double p95 = times[949] / 1e6, p99 = times[989] / 1e6;

        String result = String.format(Locale.ROOT,
            "%s: requests=1000, avg=%.3f ms, p95=%.3f ms, p99=%.3f ms, RPS=%.2f, errors=%.2f%% %n",
            mode, mean, p95, p99, 1000 / seconds, errors / 10.0);
        System.out.println(result);
        Files.createDirectories(Path.of("target"));
        Files.writeString(Path.of("target", "fitness-" + mode + ".txt"), result);
        assertThat(errors).isZero();
        if (enforceThreshold) assertThat(mean).isLessThan(300.0);
    }
}