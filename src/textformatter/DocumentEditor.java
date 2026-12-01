package textformatter;

import textformatter.model.Document;
import textformatter.strategy.FormatStrategy;

import java.util.List;
import java.util.Objects;

/**
 * Context class of the Strategy design pattern.
 * The editor holds the document and a reference to the current
 * FormatStrategy. It delegates all formatting work to that strategy,
 * so the editor's code never changes when formats are added.
 */
public class DocumentEditor {

    private Document document;
    private FormatStrategy formatter;

    public DocumentEditor(FormatStrategy formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        this.document = new Document("", List.of());
    }

    /** Replaces the editor's content with the given title and body text. */
    public void setContent(String title, String body) {
        this.document = Document.fromEditorText(title, body);
    }

    public Document getDocument() {
        return document;
    }

    public FormatStrategy getFormatter() {
        return formatter;
    }

    /**
     * Switches the formatting style at runtime. The document itself is not
     * changed, so the user can preview the same content in any format.
     */
    public void setFormatter(FormatStrategy formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
    }

    /** Returns the document formatted with the current strategy. */
    public String preview() {
        return formatter.format(document);
    }
}