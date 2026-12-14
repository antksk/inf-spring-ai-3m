package example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ApplicationContext;
import org.springframework.orm.jpa.support.OpenEntityManagerInViewInterceptor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

@ExtendWith(OutputCaptureExtension.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("a")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class DDefaultTest {
    @Autowired ApplicationContext context;
    @Test void defaults(CapturedOutput output) {
        boolean interceptor = !context.getBeansOfType(OpenEntityManagerInViewInterceptor.class).isEmpty();
        String log = output.getAll().lines().filter(line -> line.contains("spring.jpa.open-in-view"))
                .map(line -> line.substring(line.indexOf("spring.jpa.open-in-view")))
                .findFirst().orElse("없음");
        System.out.println("[결과] 시험4 기본설정 인터셉터=" + interceptor + " 시작로그=" + log);
    }
}
