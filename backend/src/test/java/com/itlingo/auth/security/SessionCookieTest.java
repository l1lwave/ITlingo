package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.servlet.http.Cookie;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertiesPropertySource;
import org.springframework.core.env.PropertySourcesPropertyResolver;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockHttpServletRequest;

class SessionCookieTest {

    private static final long DAY_MS = 86_400_000;

    @Test
    void issuedCookieIsHttpOnlySecureStrictAndLivesAsLongAsTheJwt() {
        assertThat(attributes(new SessionCookie(true, DAY_MS).issue("jwt"))).contains(
                "itlingo_session=jwt", "HttpOnly", "Secure", "SameSite=Strict", "Path=/api", "Max-Age=86400");
    }

    @Test
    void clearedCookieHasTheSameAttributesButNoValueAndNoLifetime() {
        assertThat(attributes(new SessionCookie(true, DAY_MS).clear())).contains(
                "itlingo_session=", "HttpOnly", "Secure", "SameSite=Strict", "Path=/api", "Max-Age=0");
    }

    @Test
    void secureCanBeTurnedOffForLocalHttp() {
        SessionCookie cookie = new SessionCookie(false, DAY_MS);

        assertThat(attributes(cookie.issue("jwt"))).doesNotContain("Secure").contains("HttpOnly", "SameSite=Strict");
        assertThat(attributes(cookie.clear())).doesNotContain("Secure").contains("HttpOnly", "SameSite=Strict");
    }

    @Test
    void secureIsOnWhenNothingIsConfigured() {
        try (var context = new AnnotationConfigApplicationContext()) {
            context.getEnvironment().getPropertySources()
                    .addFirst(new MapPropertySource("test", Map.of("jwt.expiration-ms", DAY_MS)));
            context.register(SessionCookie.class);
            context.refresh();

            assertThat(attributes(context.getBean(SessionCookie.class).issue("jwt"))).contains("Secure");
        }
    }

    @Test
    void applicationYmlTurnsSecureOnByDefault() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yml"));
        // Only the file: environment variables and backend/.env must not change the result.
        MutablePropertySources sources = new MutablePropertySources();
        sources.addFirst(new PropertiesPropertySource("application.yml", yaml.getObject()));

        assertThat(new PropertySourcesPropertyResolver(sources)
                .getRequiredProperty("security.session-cookie.secure", Boolean.class)).isTrue();
    }

    @Test
    void readFindsOnlyTheSessionCookie() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        assertThat(SessionCookie.read(request)).isNull();

        request.setCookies(new Cookie("other", "x"));
        assertThat(SessionCookie.read(request)).isNull();

        request.setCookies(new Cookie("other", "x"), new Cookie("itlingo_session", "jwt"));
        assertThat(SessionCookie.read(request)).isEqualTo("jwt");
    }

    @Test
    void onlyTheExactHeaderValueIsTheWebClient() {
        assertThat(SessionCookie.isWebClient("web")).isTrue();
        assertThat(SessionCookie.isWebClient("ios")).isFalse();
        assertThat(SessionCookie.isWebClient("")).isFalse();
        assertThat(SessionCookie.isWebClient(null)).isFalse();
    }

    private static String[] attributes(String setCookie) {
        return Arrays.stream(setCookie.split(";")).map(String::trim).toArray(String[]::new);
    }
}
