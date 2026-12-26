package com.itlingo.auth.security;

import jakarta.servlet.http.HttpServletRequest;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Finds the client address used as a rate-limit key.
 *
 * <p>Each trusted proxy appends the address it saw to X-Forwarded-For, so with {@code trustedProxies} = N the
 * client is the N-th entry from the END. Everything before it was sent by the client and is ignored. With 0
 * (the default) the header is not read at all. If the header is shorter than expected or the entry is not an
 * IP address, the remote address is used.
 *
 * <p>An IPv6 client usually controls a whole /64 network, so IPv6 addresses are cut to that prefix.
 */
class ClientIpResolver {

    private static final String FORWARDED_FOR = "X-Forwarded-For";
    private static final String OCTET = "(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)";
    private static final Pattern IPV4 = Pattern.compile(OCTET + "(\\." + OCTET + "){3}");
    // A colon is required, so InetAddress only parses a literal and never makes a DNS query.
    private static final Pattern IPV6_CHARACTERS = Pattern.compile("(?=.*:)[0-9A-Fa-f:.]{2,45}");
    private static final int IPV6_PREFIX_BYTES = 8;

    private final int trustedProxies;

    ClientIpResolver(int trustedProxies) {
        if (trustedProxies < 0) {
            throw new IllegalArgumentException("security.rate-limit.trusted-proxies must not be negative");
        }
        this.trustedProxies = trustedProxies;
    }

    String resolve(HttpServletRequest request) {
        String remote = request.getRemoteAddr();
        String forwarded = trustedProxies == 0 ? null : normalise(forwardedClient(request));
        if (forwarded != null) {
            return forwarded;
        }
        String normalisedRemote = normalise(remote);
        return normalisedRemote != null ? normalisedRemote : String.valueOf(remote);
    }

    private String forwardedClient(HttpServletRequest request) {
        // The header may be repeated; all lines together form one list, in order.
        List<String> entries = new ArrayList<>();
        for (String line : Collections.list(request.getHeaders(FORWARDED_FOR))) {
            entries.addAll(Arrays.asList(line.split(",", -1)));
        }
        int index = entries.size() - trustedProxies;
        return index >= 0 ? entries.get(index).trim() : null;
    }

    /** Canonical form of an IP literal, or null when the value is not one. */
    private static String normalise(String value) {
        if (value == null) {
            return null;
        }
        int zone = value.indexOf('%');
        String address = zone >= 0 ? value.substring(0, zone) : value;
        if (IPV4.matcher(address).matches()) {
            return address;
        }
        if (!IPV6_CHARACTERS.matcher(address).matches()) {
            return null;
        }
        try {
            InetAddress parsed = InetAddress.getByName(address);
            if (!(parsed instanceof Inet6Address)) {
                return parsed.getHostAddress(); // IPv4-mapped, for example ::ffff:192.0.2.1
            }
            byte[] bytes = parsed.getAddress();
            Arrays.fill(bytes, IPV6_PREFIX_BYTES, bytes.length, (byte) 0);
            return InetAddress.getByAddress(bytes).getHostAddress() + "/64";
        } catch (UnknownHostException e) {
            return null;
        }
    }
}
