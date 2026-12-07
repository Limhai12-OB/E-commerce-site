package app.commerce.access.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import javax.crypto.spec.SecretKeySpec;

import com.eatthepath.otp.TimeBasedOneTimePasswordGenerator;

import app.commerce.TestAccounts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** RFC 6238 Appendix B test vectors (SHA-1), and the Base32 encoding used in provisioning URIs (RFC 4648). */
class TotpTest {

    static final byte[] RFC_SECRET = "12345678901234567890".getBytes(StandardCharsets.US_ASCII);

    @ParameterizedTest
    @CsvSource({"59, 94287082", "1111111109, 07081804", "1111111111, 14050471", "1234567890, 89005924",
        "2000000000, 69279037", "20000000000, 65353130"})
    void generatesTheRfcVectors(long seconds, String expected) throws Exception {
        TimeBasedOneTimePasswordGenerator eight = new TimeBasedOneTimePasswordGenerator(Duration.ofSeconds(30), 8);
        assertThat(eight.generateOneTimePasswordString(new SecretKeySpec(RFC_SECRET, "HmacSHA1"),
            Instant.ofEpochSecond(seconds))).isEqualTo(expected);
    }

    @Test
    void base32MatchesRfc4648AndRoundTrips() {
        assertThat(Base32.encode("foobar".getBytes(StandardCharsets.US_ASCII))).isEqualTo("MZXW6YTBOI");
        assertThat(Base32.encode("f".getBytes(StandardCharsets.US_ASCII))).isEqualTo("MY");
        byte[] random = new byte[20];
        new java.security.SecureRandom().nextBytes(random);
        assertThat(TestAccounts.base32Decode(Base32.encode(random))).isEqualTo(random);
    }
}
