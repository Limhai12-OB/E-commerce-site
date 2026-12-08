package app.commerce.reporting.internal;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import app.commerce.reporting.internal.Report.Column;
import app.commerce.reporting.internal.Report.Table;
import app.commerce.reporting.internal.Report.Type;

/**
 * CSV for report export (Task 19A): UTF-8 with a byte-order mark (so spreadsheet programs read Khmer text correctly),
 * CRLF line ends, RFC 4180 quoting, and a header row of the stable column keys. Text cells that a spreadsheet would
 * run as a formula (starting with =, +, -, @, tab, or carriage return) get a leading apostrophe (OWASP CSV injection);
 * number cells are written as plain numbers and are never changed.
 */
final class Csv {

    static final byte[] BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    private Csv() {
    }

    static byte[] write(Table table) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < table.columns().size(); i++) {
            out.append(i == 0 ? "" : ",").append(text(table.columns().get(i).key()));
        }
        out.append("\r\n");
        for (Map<String, Object> row : table.rows()) {
            for (int i = 0; i < table.columns().size(); i++) {
                Column column = table.columns().get(i);
                out.append(i == 0 ? "" : ",").append(cell(row.get(column.key()), column.type()));
            }
            out.append("\r\n");
        }
        byte[] body = out.toString().getBytes(StandardCharsets.UTF_8);
        byte[] result = new byte[BOM.length + body.length];
        System.arraycopy(BOM, 0, result, 0, BOM.length);
        System.arraycopy(body, 0, result, BOM.length, body.length);
        return result;
    }

    static String cell(Object value, Type type) {
        if (value == null) {
            return "";
        }
        if (value instanceof Number n && type != Type.TEXT && type != Type.ID) {
            return n instanceof BigDecimal b ? b.toPlainString() : n.toString();
        }
        if (value instanceof Boolean b) {
            return b.toString();
        }
        return text(value.toString());
    }

    static String text(String value) {
        String v = value;
        if (!v.isEmpty() && "=+-@\t\r".indexOf(v.charAt(0)) >= 0) {
            v = "'" + v;
        }
        if (v.indexOf(',') >= 0 || v.indexOf('"') >= 0 || v.indexOf('\n') >= 0 || v.indexOf('\r') >= 0
                || (!v.isEmpty() && (v.charAt(0) == ' ' || v.charAt(v.length() - 1) == ' '))) {
            return "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }
}
