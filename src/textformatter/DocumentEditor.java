package textformatter;

import textformatter.model.Document;
import textformatter.strategy.FormatStrategy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

    /**
     * Saves the document in the currently selected format.
     *
     * @param directory folder to save into (created if it does not exist)
     * @param baseName  file name without extension; the extension is
     *                  supplied by the current strategy
     * @return the path of the saved file
     */
    public Path save(Path directory, String baseName) throws IOException {
        Files.createDirectories(directory);
        Path file = directory.resolve(baseName + "." + formatter.getFileExtension());
        Files.writeString(file, preview(), StandardCharsets.UTF_8);
        return file;
    }
}