package app.commerce.shared.config;

import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Validation of the protected API documentation settings ({@link AppProperties.ApiDocs}) and the client check that
 * follows from them. Addresses are parsed as literals only: no value here ever triggers a DNS lookup.
 *
 * <ul>
 * <li>AWS-07.1 {@code restricted}: a network allowlist of the developers' public addresses.</li>
 * <li>AWS-07.2 {@code private-tunnel}: a request must arrive through the private HTTPS listener (the trusted proxy
 * reports its port and HTTPS) from one of a few explicitly listed private host addresses, in practice the Docker
 * gateway through which AWS Session Manager port forwarding reaches that listener. Public, loopback, link-local and
 * broad private networks are refused; a private network is never accepted in restricted mode.</li>
 * </ul>
 */
public final class ApiDocsAccess {

    public static final int MIN_PASSWORD_LENGTH = 32;
    /** Broader networks are refused: an allowlist this wide no longer restricts anything meaningful. */
    static final int MIN_IPV4_PREFIX = 16;
    static final int MIN_IPV6_PREFIX = 48;

    private static final Pattern IPV4 = Pattern
        .compile("(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}");
    private static final Pattern IPV6 = Pattern.compile("[0-9A-Fa-f:.]+");

    /** A private-tunnel list this long is no longer "a few gateway addresses". */
    static final int MAX_TUNNEL_CLIENT_ADDRESSES = 4;
    static final int MIN_TUNNEL_PORT = 1024;

    private final List<Network> networks;
    /** Private-tunnel mode only: the private listener's port; 0 in restricted mode (any listener). */
    private final int requiredPort;

    private ApiDocsAccess(List<Network> networks, int requiredPort) {
        this.networks = networks;
        this.requiredPort = requiredPort;
    }

    /**
     * The client check of valid restricted or private-tunnel settings.
     *
     * @throws IllegalStateException when the settings are not valid (see {@link #problems}) or the documentation is
     *                               not published
     */
    public static ApiDocsAccess of(AppProperties.ApiDocs settings) {
        if (settings == null || !settings.published()) {
            throw new IllegalStateException("API documentation is not published (APP_API_DOCS_MODE=disabled)");
        }
        List<String> problems = problems(settings, false);
        if (!problems.isEmpty()) {
            throw new IllegalStateException("Invalid " + (settings.privateTunnel() ? "private-tunnel" : "restricted")
                    + " API documentation settings: " + String.join("; ", problems));
        }
        List<String> entries = settings.privateTunnel() ? settings.tunnelClientAddresses() : settings.allowedCidrs();
        return new ApiDocsAccess(trimmed(entries).stream().map(ApiDocsAccess::parse).toList(),
                settings.privateTunnel() ? settings.tunnelPort() : 0);
    }

    /**
     * Whether a request may reach the documentation. {@code clientAddress}, {@code serverPort} and {@code secure} are
     * what the servlet container reports: behind the pinned proxy, Tomcat takes them from that proxy's
     * {@code X-Forwarded-For}, {@code X-Forwarded-Port} and {@code X-Forwarded-Proto}, and from nobody else. In
     * private-tunnel mode the request must also have arrived over HTTPS on the private listener's port.
     */
    public boolean allows(String clientAddress, int serverPort, boolean secure) {
        if (requiredPort != 0 && (!secure || serverPort != requiredPort)) {
            return false;
        }
        return allows(clientAddress);
    }

    /** Whether the documentation is reachable only through the private listener (private-tunnel mode). */
    public boolean privateListenerOnly() {
        return requiredPort != 0;
    }

    /** Whether a client address (an IP literal, as the servlet container reports it) is in the allowlist. */
    public boolean allows(String clientAddress) {
        if (clientAddress == null || !isLiteral(clientAddress.trim())) {
            return false;
        }
        byte[] address;
        try {
            address = InetAddress.getByName(clientAddress.trim()).getAddress();
        } catch (UnknownHostException e) {
            return false;
        }
        return networks.stream().anyMatch(network -> network.contains(address));
    }

    /**
     * Problems with restricted or private-tunnel settings; empty when the documentation is disabled. In production,
     * restricted mode also refuses private, loopback and link-local networks: there the documentation is reached from
     * the internet, and such a network would match addresses of the server's own infrastructure (for example the
     * container network) instead of a developer. Private-tunnel mode is the only way to admit a private address, and
     * then only single, explicitly listed host addresses reached through the private listener.
     */
    public static List<String> problems(AppProperties.ApiDocs settings, boolean production) {
        List<String> problems = new ArrayList<>();
        if (settings == null || !settings.published()) {
            return problems;
        }
        if (settings.restricted()) {
            restrictedProblems(settings, production, problems);
        } else {
            tunnelProblems(settings, problems);
        }
        String username = settings.username() == null ? "" : settings.username();
        if (username.isBlank() || username.contains(":") || !username.equals(username.trim())) {
            problems.add("app.api-docs.username (APP_API_DOCS_USERNAME) must be set, without ':' or surrounding spaces");
        }
        String password = settings.password() == null ? "" : settings.password();
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH || password.isBlank()) {
            problems.add("app.api-docs.password (APP_API_DOCS_PASSWORD) must be at least " + MIN_PASSWORD_LENGTH
                    + " characters (generate one: openssl rand -base64 33)");
        }
        originProblems(settings, production, problems);
        return problems;
    }

    private static void restrictedProblems(AppProperties.ApiDocs settings, boolean production, List<String> problems) {
        List<String> cidrs = trimmed(settings.allowedCidrs());
        if (cidrs.isEmpty()) {
            problems.add("app.api-docs.allowed-cidrs (APP_API_DOCS_ALLOWED_CIDRS) must list the developer networks");
        }
        for (String cidr : cidrs) {
            Network network;
            try {
                network = parse(cidr);
            } catch (IllegalArgumentException e) {
                problems.add("app.api-docs.allowed-cidrs entry '" + cidr + "' " + e.getMessage());
                continue;
            }
            int minimum = network.ipv4() ? MIN_IPV4_PREFIX : MIN_IPV6_PREFIX;
            if (network.prefix() < minimum) {
                problems.add("app.api-docs.allowed-cidrs entry '" + cidr + "' is too broad (at least /" + minimum
                        + " required; 0.0.0.0/0 and ::/0 are never accepted)");
            } else if (production && network.internal()) {
                problems.add("app.api-docs.allowed-cidrs entry '" + cidr
                        + "' is a private, loopback or link-local network; list the developers' public addresses");
            }
        }
        if (!trimmed(settings.tunnelClientAddresses()).isEmpty()) {
            problems.add("app.api-docs.tunnel-client-addresses (APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES) belongs to"
                    + " APP_API_DOCS_MODE=private-tunnel and must be empty in restricted mode");
        }
    }

    /**
     * AWS-07.2. Each entry must be one private host address ({@code /32}, {@code /128}): RFC 1918 or IPv6 unique
     * local. Loopback is refused because the private listener is reached through Docker, never from the container
     * itself, and a loopback entry would match requests the container makes to itself.
     */
    private static void tunnelProblems(AppProperties.ApiDocs settings, List<String> problems) {
        List<String> addresses = trimmed(settings.tunnelClientAddresses());
        if (addresses.isEmpty()) {
            problems.add("app.api-docs.tunnel-client-addresses (APP_API_DOCS_TUNNEL_CLIENT_ADDRESSES) must list the"
                    + " private listener's client address, for example the Docker gateway 172.30.0.1/32");
        } else if (addresses.size() > MAX_TUNNEL_CLIENT_ADDRESSES) {
            problems.add("app.api-docs.tunnel-client-addresses lists more than " + MAX_TUNNEL_CLIENT_ADDRESSES
                    + " addresses; list only the gateway the private listener sees");
        }
        for (String entry : addresses) {
            Network network;
            try {
                network = parse(entry);
            } catch (IllegalArgumentException e) {
                problems.add("app.api-docs.tunnel-client-addresses entry '" + entry + "' " + e.getMessage());
                continue;
            }
            int host = network.ipv4() ? 32 : 128;
            if (network.prefix() != host) {
                problems.add("app.api-docs.tunnel-client-addresses entry '" + entry + "' must be a single host address"
                        + " (/" + host + "); networks, wildcards and 0.0.0.0/0 are never accepted");
            } else if (!network.privateHost()) {
                problems.add("app.api-docs.tunnel-client-addresses entry '" + entry + "' must be a private host"
                        + " address (10/8, 172.16/12, 192.168/16 or fc00::/7); public, loopback, link-local and"
                        + " unspecified addresses are refused (public developer addresses use restricted mode)");
            }
        }
        if (!trimmed(settings.allowedCidrs()).isEmpty()) {
            problems.add("app.api-docs.allowed-cidrs (APP_API_DOCS_ALLOWED_CIDRS) belongs to"
                    + " APP_API_DOCS_MODE=restricted and must be empty in private-tunnel mode");
        }
        int port = settings.tunnelPort();
        if (port < MIN_TUNNEL_PORT || port > 65535 || port == 8080) {
            problems.add("app.api-docs.tunnel-port (APP_API_DOCS_TUNNEL_PORT) must be the private listener's port"
                    + " (1024-65535, not the backend's own 8080), for example 8443");
        }
        if (settings.origin() == null) {
            problems.add("app.api-docs.origin (APP_API_DOCS_ORIGIN) is required in private-tunnel mode, for example"
                    + " https://api.example.test:" + AppProperties.ApiDocs.DEFAULT_TUNNEL_PORT);
        }
    }

    private static void originProblems(AppProperties.ApiDocs settings, boolean production, List<String> problems) {
        if (settings.origin() == null) {
            return;
        }
        var origin = settings.origin();
        boolean https = "https".equals(origin.getScheme());
        boolean plainOrigin = origin.getHost() != null && (origin.getPath() == null || origin.getPath().isEmpty())
                && origin.getQuery() == null && origin.getFragment() == null && origin.getUserInfo() == null;
        if (settings.privateTunnel()) {
            if (!plainOrigin || !https || origin.getPort() != settings.tunnelPort()) {
                problems.add("app.api-docs.origin (APP_API_DOCS_ORIGIN) must be the https origin of the private"
                        + " listener with its port, such as https://api.example.test:" + settings.tunnelPort());
            }
        } else if (!plainOrigin || (production && !https)) {
            problems.add("app.api-docs.origin (APP_API_DOCS_ORIGIN) must be an origin such as "
                    + "https://api.example.test (scheme and host only" + (production ? ", https" : "") + ")");
        }
    }

    private static List<String> trimmed(List<String> entries) {
        return entries == null ? List.of()
                : entries.stream().filter(e -> e != null).map(String::trim).filter(e -> !e.isEmpty()).toList();
    }

    static Network parse(String cidr) {
        int slash = cidr.indexOf('/');
        if (slash < 0 || slash != cidr.lastIndexOf('/')) {
            throw new IllegalArgumentException("must be an address with a prefix length, such as 203.0.113.10/32");
        }
        String literal = cidr.substring(0, slash);
        String prefixText = cidr.substring(slash + 1);
        if (!isLiteral(literal) || !prefixText.matches("\\d{1,3}")) {
            throw new IllegalArgumentException("is not a valid IPv4 or IPv6 network");
        }
        InetAddress address;
        try {
            address = InetAddress.getByName(literal);
        } catch (UnknownHostException e) {
            throw new IllegalArgumentException("is not a valid IPv4 or IPv6 network");
        }
        // An IPv4-mapped IPv6 literal becomes an IPv4 address; its prefix must then be given in IPv4 terms.
        int bits = address.getAddress().length * 8;
        int prefix = Integer.parseInt(prefixText);
        if (prefix > bits) {
            throw new IllegalArgumentException("has a prefix length above /" + bits);
        }
        return new Network(address, prefix);
    }

    private static boolean isLiteral(String text) {
        return IPV4.matcher(text).matches() || (text.contains(":") && IPV6.matcher(text).matches());
    }

    record Network(InetAddress address, int prefix) {

        boolean ipv4() {
            return address instanceof Inet4Address;
        }

        boolean internal() {
            byte[] bytes = address.getAddress();
            boolean uniqueLocal = !ipv4() && (bytes[0] & 0xfe) == 0xfc;
            boolean sharedAddressSpace = ipv4() && (bytes[0] & 0xff) == 100 && (bytes[1] & 0xc0) == 64;
            return address.isLoopbackAddress() || address.isSiteLocalAddress() || address.isLinkLocalAddress()
                    || address.isAnyLocalAddress() || uniqueLocal || sharedAddressSpace;
        }

        /** RFC 1918 or IPv6 unique local (fc00::/7), and nothing that is also loopback, link-local or unspecified. */
        boolean privateHost() {
            byte[] bytes = address.getAddress();
            boolean uniqueLocal = !ipv4() && (bytes[0] & 0xfe) == 0xfc;
            return (ipv4() && address.isSiteLocalAddress()) || uniqueLocal;
        }

        boolean contains(byte[] candidate) {
            byte[] network = address.getAddress();
            if (candidate.length != network.length) {
                return false;
            }
            int bits = network.length * 8;
            BigInteger mask = prefix == 0 ? BigInteger.ZERO
                    : BigInteger.ONE.shiftLeft(bits).subtract(BigInteger.ONE)
                        .xor(BigInteger.ONE.shiftLeft(bits - prefix).subtract(BigInteger.ONE));
            return new BigInteger(1, network).and(mask).equals(new BigInteger(1, candidate).and(mask));
        }
    }
}
