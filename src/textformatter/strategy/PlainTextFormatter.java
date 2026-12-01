package textformatter.strategy;

import textformatter.model.Document;
import textformatter.model.Paragraph;

/**
 * Concrete strategy: outputs the document with no special formatting.
 * Bold and italic styling is removed; only the words.
 */
public class PlainTextFormatter implements FormatStrategy {

    public String getName() {
        return "Plain Text";
    }

    public String getFileExtension() {
        return "txt";
    }

    public String format(Document document) {
        StringBuilder sb = new StringBuilder();
        if (!document.getTitle().isEmpty()) {
            sb.append(document.getTitle()).append(System.lineSeparator());
            sb.append(System.lineSeparator());
        }
        for (Paragraph paragraph : document.getParagraphs()) {
            sb.append(paragraph.getPlainText()).append(System.lineSeparator());
            sb.append(System.lineSeparator());
        }
        return sb.toString().stripTrailing();
    }
}
