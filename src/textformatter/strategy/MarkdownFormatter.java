package textformatter.strategy;

import textformatter.model.Document;
import textformatter.model.Paragraph;
import textformatter.model.TextRun;

/**
 * Concrete strategy: outputs the document as Markdown.
 * The title becomes a level-1 heading, bold runs are wrapped in  **
 * and italic runs in _.
 */
public class MarkdownFormatter implements FormatStrategy {

    @Override
    public String getName() {
        return "Markdown";
    }

    @Override
    public String getFileExtension() {
        return "md";
    }

    @Override
    public String format(Document document) {
        StringBuilder sb = new StringBuilder();
        if (!document.getTitle().isEmpty()) {
            sb.append("# ").append(escape(document.getTitle())).append("\n\n");
        }
        for (Paragraph paragraph : document.getParagraphs()) {
            for (TextRun run : paragraph.getRuns()) {
                sb.append(formatRun(run));
            }
            sb.append("\n\n");
        }
        return sb.toString().stripTrailing();
    }

    private String formatRun(TextRun run) {
        String text = escape(run.getText());
        if (run.isItalic()) {
            text = "_" + text + "_";
        }
        if (run.isBold()) {
            text = "**" + text + "**";
        }
        return text;
    }

    /** Escapes Markdown control characters that appear in the user's own text. */
    private static String escape(String text) {
        return text.replace("\\", "\\\\")
                .replace("*", "\\*")
                .replace("_", "\\_")
                .replace("#", "\\#");
    }
}
