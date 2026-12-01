package textformatter;

import textformatter.strategy.FormatStrategy;
import textformatter.strategy.HtmlFormatter;
import textformatter.strategy.MarkdownFormatter;
import textformatter.strategy.PlainTextFormatter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Console demo for the Text Formatter system (Strategy pattern).
 */
public class TextFormatterDemo {

    static final String TITLE = "Design Patterns Notes";
    static final String BODY = """
            The **Strategy** pattern lets us pick an algorithm at _runtime_.

            Each format is its own class, so the editor stays **simple** & clean.
            """;

    public static void main(String[] args) throws IOException {
        // One editor, one document: only the strategy changes.
        DocumentEditor editor = new DocumentEditor(new PlainTextFormatter());
        editor.setContent(TITLE, BODY);

        List<FormatStrategy> formats = List.of(
                new PlainTextFormatter(), new HtmlFormatter(), new MarkdownFormatter());

        for (FormatStrategy format : formats) {
            editor.setFormatter(format);
            System.out.println("=== Preview: " + editor.getFormatter().getName() + " ===");
            System.out.println(editor.preview());
            System.out.println();
        }

        // Save the document in the format the user chose.
        editor.setFormatter(new HtmlFormatter());
        Path saved = editor.save(Path.of("exports"), "design-patterns-notes");
        System.out.println("Saved " + editor.getFormatter().getName() + " document to " + saved);
    }
}