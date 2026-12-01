package textformatter.strategy;

import textformatter.model.Document;
import textformatter.model.Paragraph;
import textformatter.model.TextRun;

/**
 * Concrete strategy: outputs the document as a complete HTML page.
 * The title becomes <h1>, each paragraph a <p>, and
 * bold/italic runs become <strong>/<em>.
 */
public class HtmlFormatter implements FormatStrategy {

    @Override
    public String getName() {
        return "HTML";
    }

    @Override
    public String getFileExtension() {
        return "html";
    }

    @Override
    public String format(Document document) {
        String title = escape(document.getTitle());
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html>\n");
        sb.append("<head>\n");
        sb.append("  <meta charset=\"UTF-8\">\n");
        sb.append("  <title>").append(title).append("</title>\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        if (!title.isEmpty()) {
            sb.append("  <h1>").append(title).append("</h1>\n");
        }
        for (Paragraph paragraph : document.getParagraphs()) {
            sb.append("  <p>");
            for (TextRun run : paragraph.getRuns()) {
                sb.append(formatRun(run));
            }
            sb.append("</p>\n");
        }
        sb.append("</body>\n");
        sb.append("</html>");
        return sb.toString();
    }

    private String formatRun(TextRun run) {
        String text = escape(run.getText());
        if (run.isItalic()) {
            text = "<em>" + text + "</em>";
        }
        if (run.isBold()) {
            text = "<strong>" + text + "</strong>";
        }
        return text;
    }

    /** Escapes characters that have a special meaning in HTML. */
    private static String escape(String text) {
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
