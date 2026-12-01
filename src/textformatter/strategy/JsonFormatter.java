package textformatter.strategy;

import textformatter.model.Document;
import textformatter.model.Paragraph;
import textformatter.model.TextRun;

import java.util.List;

/**
 * Example of a custom formatting style added after the editor was built.

 * It only implements FormatStrategy; no other class had to be
 * modified for the editor to add JSON output.
 */
public class JsonFormatter implements FormatStrategy {

    @Override
    public String getName() {
        return "JSON";
    }

    @Override
    public String getFileExtension() {
        return "json";
    }

    @Override
    public String format(Document document) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"title\": ").append(quote(document.getTitle())).append(",\n");
        sb.append("  \"paragraphs\": [");

        List<Paragraph> paragraphs = document.getParagraphs();
        for (int p = 0; p < paragraphs.size(); p++) {
            sb.append(p == 0 ? "\n" : ",\n");
            sb.append("    [");
            List<TextRun> runs = paragraphs.get(p).getRuns();
            for (int r = 0; r < runs.size(); r++) {
                TextRun run = runs.get(r);
                sb.append(r == 0 ? "\n" : ",\n");
                sb.append("      {\"text\": ").append(quote(run.getText()))
                        .append(", \"bold\": ").append(run.isBold())
                        .append(", \"italic\": ").append(run.isItalic())
                        .append("}");
            }
            sb.append("\n    ]");
        }
        sb.append(paragraphs.isEmpty() ? "]\n" : "\n  ]\n");
        sb.append("}");
        return sb.toString();
    }

    /** Wraps text in double quotes, escaping characters JSON does not allow. */
    private static String quote(String text) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.append('"').toString();
    }
}
