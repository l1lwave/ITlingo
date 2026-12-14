package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class FrontendOriginTest {

    @Test
    void acceptsHttpAndHttpsOrigins() {
        assertThat(new FrontendOrigin("http://localhost:5173").origin()).isEqualTo("http://localhost:5173");
        assertThat(new FrontendOrigin("https://itlingo.example.com").origin()).isEqualTo("https://itlingo.example.com");
    }

    @Test
    void normalisesCaseWhitespaceAndSingleTrailingSlash() {
        assertThat(new FrontendOrigin(" HTTPS://App.Example.Test:8443/ ").origin())
                .isEqualTo("https://app.example.test:8443");
    }

    @Test
    void buildsAbsoluteLoginUrl() {
        assertThat(new FrontendOrigin("https://app.example.test:8443").loginUrl("error=google"))
                .isEqualTo("https://app.example.test:8443/login?error=google");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "http://localhost:5173/app",        // path
            "http://localhost:5173/login",      // path
            "localhost:5173",                   // no scheme
            "//localhost:5173",                 // no scheme
            "ftp://localhost",                  // wrong scheme
            "javascript:alert(1)",              // wrong scheme, no host
            "http://user@localhost:5173",       // user info
            "http://localhost:5173?x=1",        // query
            "http://localhost:5173#frag",       // fragment
            "http://local host",                // not a URI
    })
    void rejectsValuesThatAreNotPlainOrigins(String value) {
        assertThatThrownBy(() -> new FrontendOrigin(value))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("app.frontend-url");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void rejectsEmptyValues(String value) {
        assertThatThrownBy(() -> new FrontendOrigin(value)).isInstanceOf(IllegalStateException.class);
    }

    // Startup: the property is bound when the bean is created, so a bad value stops the context.
    private final ApplicationContextRunner context = new ApplicationContextRunner().withUserConfiguration(FrontendOrigin.class);

    @Test
    void contextFailsFastOnAValueWithAPath() {
        context.withPropertyValues("app.frontend-url=http://localhost:5173/app")
                .run(ctx -> assertThat(ctx).hasFailed().getFailure()
                        .rootCause().hasMessageContaining("must not contain a path"));
    }

    @Test
    void contextFailsFastOnAValueWithoutScheme() {
        context.withPropertyValues("app.frontend-url=localhost:5173")
                .run(ctx -> assertThat(ctx).hasFailed().getFailure()
                        .rootCause().hasMessageContaining("http or https"));
    }

    @Test
    void contextUsesTheDefaultWhenUnset() {
        context.run(ctx -> assertThat(ctx.getBean(FrontendOrigin.class).origin()).isEqualTo("http://localhost:5173"));
    }
}
