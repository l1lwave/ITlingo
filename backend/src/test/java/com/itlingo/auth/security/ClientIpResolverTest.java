package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {

    private static final String REMOTE = "10.0.0.1";

    private static String resolve(int trustedProxies, String remote, String... forwardedForLines) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(remote);
        for (String line : forwardedForLines) {
            request.addHeader("X-Forwarded-For", line);
        }
        return new ClientIpResolver(trustedProxies).resolve(request);
    }

    @Test
    void headerIsIgnoredByDefault() {
        assertThat(resolve(0, REMOTE, "192.0.2.1")).isEqualTo(REMOTE);
    }

    @Test
    void entryIsCountedFromTheEndSoSpoofedEntriesAreIgnored() {
        assertThat(resolve(1, REMOTE, "6.6.6.6, 192.0.2.1")).isEqualTo("192.0.2.1");
        assertThat(resolve(2, REMOTE, "6.6.6.6, 192.0.2.1, 10.0.0.2")).isEqualTo("192.0.2.1");
    }

    @Test
    void repeatedHeadersFormOneList() {
        assertThat(resolve(1, REMOTE, "6.6.6.6", "192.0.2.1")).isEqualTo("192.0.2.1");
    }

    @Test
    void missingShortOrInvalidHeaderFallsBackToTheRemoteAddress() {
        assertThat(resolve(1, REMOTE)).isEqualTo(REMOTE);
        assertThat(resolve(2, REMOTE, "6.6.6.6")).isEqualTo(REMOTE);
        for (String invalid : new String[] {"", "192.0.2.1,", "unknown", "localhost", "cafe", "1.2.3", "999.1.1.1", "::zz", ":::"}) {
            assertThat(resolve(1, REMOTE, invalid)).as(invalid).isEqualTo(REMOTE);
        }
    }

    @Test
    void ipv6IsCutToItsNetworkAndMappedIpv4IsUnwrapped() {
        assertThat(resolve(0, "2001:db8:1:2:aaaa::1")).isEqualTo(resolve(0, "2001:db8:1:2:bbbb::2"))
                .isNotEqualTo(resolve(0, "2001:db8:1:3::1"));
        assertThat(resolve(0, "::ffff:192.0.2.1")).isEqualTo("192.0.2.1");
        assertThat(resolve(0, "fe80::1%en0")).isEqualTo(resolve(0, "fe80::1"));
    }

    @Test
    void negativeProxyCountIsRejected() {
        assertThatThrownBy(() -> new ClientIpResolver(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
