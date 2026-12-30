package com.pavanwagh.springease.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.pavanwagh.springease.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class SpringEaseAutoConfigurationTest {

    private final WebApplicationContextRunner webContextRunner = new WebApplicationContextRunner()
        .withConfiguration(AutoConfigurations.of(SpringEaseAutoConfiguration.class));

    @Test
    @DisplayName("Should auto-configure GlobalExceptionHandler by default in servlet web apps")
    void shouldRegisterGlobalExceptionHandlerByDefaultInServletWebApp() {
        webContextRunner.run(context -> {
            assertThat(context).hasSingleBean(SpringEaseAutoConfiguration.class);
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
        });
    }

    @Test
    @DisplayName("Should auto-configure GlobalExceptionHandler when springease.response.enabled=true")
    void shouldRegisterGlobalExceptionHandlerWhenExplicitlyEnabled() {
        webContextRunner
            .withPropertyValues("springease.response.enabled=true")
            .run(context -> {
                assertThat(context).hasSingleBean(SpringEaseAutoConfiguration.class);
                assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
            });
    }

    @Test
    @DisplayName("Should disable auto-configuration when springease.response.enabled=false")
    void shouldNotRegisterWhenKillSwitchPropertyIsFalse() {
        webContextRunner
            .withPropertyValues("springease.response.enabled=false")
            .run(context -> {
                assertThat(context).doesNotHaveBean(SpringEaseAutoConfiguration.class);
                assertThat(context).doesNotHaveBean(GlobalExceptionHandler.class);
            });
    }

    @Test
    @DisplayName("Should back off when host application defines its own GlobalExceptionHandler bean")
    void shouldBackOffWhenUserDefinesCustomGlobalExceptionHandlerBean() {
        webContextRunner
            .withUserConfiguration(CustomHandlerConfiguration.class)
            .run(context -> {
                assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
                assertThat(context.getBean(GlobalExceptionHandler.class))
                    .isSameAs(CustomHandlerConfiguration.CUSTOM_HANDLER);
            });
    }

    @Test
    @DisplayName("Should not activate in non-servlet / non-web ApplicationContext")
    void shouldNotRegisterInNonWebApplicationContext() {
        new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SpringEaseAutoConfiguration.class))
            .run(context -> {
                assertThat(context).doesNotHaveBean(SpringEaseAutoConfiguration.class);
                assertThat(context).doesNotHaveBean(GlobalExceptionHandler.class);
            });
    }

    @Test
    @DisplayName("Should be listed in META-INF AutoConfiguration.imports for Spring Boot 3 SPI")
    void shouldBeDiscoverableViaSpringBootAutoConfigurationImports() {
        ImportCandidates candidates = ImportCandidates.load(
            AutoConfiguration.class,
            SpringEaseAutoConfigurationTest.class.getClassLoader()
        );

        assertThat(candidates.getCandidates())
            .contains(SpringEaseAutoConfiguration.class.getName());
    }

    @Configuration(proxyBeanMethods = false)
    static class CustomHandlerConfiguration {

        static final GlobalExceptionHandler CUSTOM_HANDLER = new GlobalExceptionHandler();

        @Bean
        GlobalExceptionHandler customGlobalExceptionHandler() {
            return CUSTOM_HANDLER;
        }
    }
}
