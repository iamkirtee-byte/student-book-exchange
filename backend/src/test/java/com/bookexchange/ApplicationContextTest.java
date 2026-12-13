package com.bookexchange;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:app-context;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "app.jwt.secret=application-context-test-secret-key-long-enough-12345"
})
class ApplicationContextTest {
    @Autowired private ApplicationContext context;

    @Test
    void startsWithControllersSecurityAndServicesWired() {
        assertThat(context.containsBean("securityFilterChain")).isTrue();
        assertThat(context.containsBean("bookRequestService")).isTrue();
        assertThat(context.containsBean("adminController")).isTrue();
    }
}
