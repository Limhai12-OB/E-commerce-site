package app.commerce.shared.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import app.commerce.shared.config.ApiDocsAccess;
import app.commerce.shared.config.AppProperties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * AWS-07.1: the pieces of the restricted documentation chain (SecurityConfiguration). A request must come from an
 * allowed network and carry the dedicated documentation credentials. The resulting authentication exists only for the
 * documentation request: it is never stored in a session, and it carries only {@link #AUTHORITY}, which no business
 * endpoint accepts (the business chains have no HTTP Basic at all).
 */
final class DocumentationAccess {

    static final String AUTHORITY = "API_DOCUMENTATION";
    static final String REALM = "Commerce API documentation";

    private static final Logger log = LoggerFactory.getLogger(DocumentationAccess.class);

    private DocumentationAccess() {
    }

    /**
     * Refuses documentation requests from outside the allowlist with 403, before any credentials are asked for. The
     * client address is the connection's remote address: in production Tomcat replaces it with the forwarded address
     * only when the request comes from the pinned Nginx container (SERVER_TOMCAT_REMOTEIP_INTERNALPROXIES), so a
     * client-supplied {@code X-Forwarded-For} never counts.
     */
    static final class NetworkFilter extends OncePerRequestFilter {

        private final ApiDocsAccess access;
        private final ProblemSecurityHandlers problems;

        NetworkFilter(ApiDocsAccess access, ProblemSecurityHandlers problems) {
            this.access = access;
            this.problems = problems;
        }

        @Override
        protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                throws ServletException, IOException {
            if (!access.allows(request.getRemoteAddr())) {
                log.warn("API documentation request refused: client network not in APP_API_DOCS_ALLOWED_CIDRS");
                problems.handle(request, response, new AccessDeniedException("network not allowed"));
                return;
            }
            chain.doFilter(request, response);
        }
    }

    /** Checks the documentation user and password in constant time; there is no other account it can match. */
    static final class CredentialsProvider implements AuthenticationProvider {

        private final byte[] username;
        private final byte[] password;

        CredentialsProvider(AppProperties.ApiDocs settings) {
            this.username = digest(settings.username());
            this.password = digest(settings.password());
        }

        @Override
        public Authentication authenticate(Authentication authentication) throws AuthenticationException {
            String name = String.valueOf(authentication.getPrincipal());
            Object credentials = authentication.getCredentials();
            boolean nameMatches = MessageDigest.isEqual(username, digest(name));
            boolean passwordMatches = MessageDigest.isEqual(password, digest(credentials == null ? ""
                    : credentials.toString()));
            if (!(nameMatches & passwordMatches)) {
                log.warn("API documentation sign-in refused: wrong documentation credentials");
                throw new BadCredentialsException("Bad documentation credentials");
            }
            return UsernamePasswordAuthenticationToken.authenticated(name, null,
                    List.of(new SimpleGrantedAuthority(AUTHORITY)));
        }

        @Override
        public boolean supports(Class<?> authentication) {
            return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
        }

        private static byte[] digest(String value) {
            try {
                return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /** 401 problem document with a Basic challenge, so that a browser asks for the documentation credentials. */
    static AuthenticationEntryPoint challenge(ProblemSecurityHandlers problems) {
        return (request, response, exception) -> {
            response.setHeader("WWW-Authenticate", "Basic realm=\"" + REALM + "\", charset=\"UTF-8\"");
            problems.commence(request, response, exception);
        };
    }
}
