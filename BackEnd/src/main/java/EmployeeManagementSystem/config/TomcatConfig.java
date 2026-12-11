package EmployeeManagementSystem.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Customizes embedded Tomcat connector settings for browser requests.
 */
@Configuration
public class TomcatConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcatMaxLocaleCustomizer(
        @Value("${app.tomcat.max-locale-count:50}") int maxLocaleCount
    ) {
        return factory -> factory.addConnectorCustomizers(connector ->
            connector.setMaxLocaleCount(maxLocaleCount));
    }
}
