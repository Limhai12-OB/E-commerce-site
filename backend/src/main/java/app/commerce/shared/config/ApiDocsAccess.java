package app.commerce.shared.config;

import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * AWS-07.1: validation of the restricted API documentation settings ({@link AppProperties.ApiDocs}) and the client
 * network allowlist. Addresses are parsed as literals only: no value here ever triggers a DNS lookup.
 */
public final class ApiDocsAccess {

    public static final int MIN_PASSWORD_LENGTH = 32;
    /** Broader networks are refused: an allowlist this wide no longer restricts anything meaningful. */
    static final int MIN_IPV4_PREFIX = 16;
    static final int MIN_IPV6_PREFIX = 48;

    private static final Pattern IPV4 = Pattern
        .compile("(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}");
    private static final Pattern IPV6 = Pattern.compile("[0-9A-Fa-f:.]+");

    private final List<Network> networks;

    private ApiDocsAccess(List<Network> networks) {
        this.networks = networks;
    }

    /**
     * The allowlist of valid restricted settings.
     *
     * @throws IllegalStateException when the settings are not valid (see {@link #problems})
     */
    public static ApiDocsAccess of(AppProperties.ApiDocs settings) {
        List<String> problems = problems(settings, false);
        if (!problems.isEmpty()) {
            throw new IllegalStateException("Invalid restricted API documentation settings: "
                    + String.join("; ", problems));
        }
        return new ApiDocsAccess(settings.allowedCidrs().stream().map(String::trim).map(ApiDocsAccess::parse).toList());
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
     * Problems with restricted settings; empty when the mode is not restricted. In production, private, loopback and
     * link-local networks are refused as well: there the documentation is reached from the internet, and such a
     * network would match addresses of the server's own infrastructure (for example the container network) instead
     * of a developer.
     */
    public static List<String> problems(AppProperties.ApiDocs settings, boolean production) {
        List<String> problems = new ArrayList<>();
        if (settings == null || !settings.restricted()) {
            return problems;
        }
        List<String> cidrs = settings.allowedCidrs() == null ? List.of()
                : settings.allowedCidrs().stream().map(String::trim).filter(c -> !c.isEmpty()).toList();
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
        String username = settings.username() == null ? "" : settings.username();
        if (username.isBlank() || username.contains(":") || !username.equals(username.trim())) {
            problems.add("app.api-docs.username (APP_API_DOCS_USERNAME) must be set, without ':' or surrounding spaces");
        }
        String password = settings.password() == null ? "" : settings.password();
        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH || password.isBlank()) {
            problems.add("app.api-docs.password (APP_API_DOCS_PASSWORD) must be at least " + MIN_PASSWORD_LENGTH
                    + " characters (generate one: openssl rand -base64 33)");
        }
        if (settings.origin() != null) {
            var origin = settings.origin();
            boolean https = "https".equals(origin.getScheme());
            boolean plainOrigin = origin.getHost() != null && (origin.getPath() == null || origin.getPath().isEmpty())
                    && origin.getQuery() == null && origin.getFragment() == null && origin.getUserInfo() == null;
            if (!plainOrigin || (production && !https)) {
                problems.add("app.api-docs.origin (APP_API_DOCS_ORIGIN) must be an origin such as "
                        + "https://api.example.test (scheme and host only" + (production ? ", https" : "") + ")");
            }
        }
        return problems;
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
