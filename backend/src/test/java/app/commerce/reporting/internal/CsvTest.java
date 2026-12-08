package app.commerce.reporting.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import app.commerce.reporting.internal.Report.Type;

import org.junit.jupiter.api.Test;

/** Task 19A: CSV escaping, Khmer text, and spreadsheet formula injection protection. */
class CsvTest {

    @Test
    void textIsQuotedWhenNeededAndFormulasAreDefused() {
        assertThat(Csv.text("plain")).isEqualTo("plain");
        assertThat(Csv.text("a,b")).isEqualTo("\"a,b\"");
        assertThat(Csv.text("say \"hi\"")).isEqualTo("\"say \"\"hi\"\"\"");
        assertThat(Csv.text("two\nlines")).isEqualTo("\"two\nlines\"");
        assertThat(Csv.text("=HYPERLINK(\"x\")")).isEqualTo("\"'=HYPERLINK(\"\"x\"\")\"");
        assertThat(Csv.text("+1")).isEqualTo("'+1");
        assertThat(Csv.text("-2")).isEqualTo("'-2");
        assertThat(Csv.text("@SUM(A1)")).isEqualTo("'@SUM(A1)");
        assertThat(Csv.text("\tx")).isEqualTo("'\tx");
        assertThat(Csv.text(" padded ")).isEqualTo("\" padded \"");
    }

    @Test
    void numbersStayNumbersEvenWhenNegative() {
        assertThat(Csv.cell(-5L, Type.INTEGER)).isEqualTo("-5");
        assertThat(Csv.cell(new BigDecimal("-1.50"), Type.MONEY)).isEqualTo("-1.50");
        assertThat(Csv.cell(new BigDecimal("1E+3"), Type.MONEY)).isEqualTo("1000");
        assertThat(Csv.cell(null, Type.TEXT)).isEmpty();
        assertThat(Csv.cell(true, Type.BOOLEAN)).isEqualTo("true");
        assertThat(Csv.cell(-7L, Type.TEXT)).isEqualTo("'-7");
    }

    @Test
    void aTableIsUtf8WithAByteOrderMarkAndCrlf() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("bucket", LocalDate.of(2021, 3, 1));
        row.put("name", "អាវយឺត");
        row.put("units", 3L);
        byte[] bytes = Csv.write(Report.Table.of(List.of(Report.col("bucket", Type.DATE), Report.col("name", Type.TEXT),
                Report.col("units", Type.INTEGER)), List.of(row)));
        assertThat(bytes).startsWith(Csv.BOM);
        assertThat(new String(bytes, 3, bytes.length - 3, StandardCharsets.UTF_8))
            .isEqualTo("bucket,name,units\r\n2021-03-01,អាវយឺត,3\r\n");
    }
}
