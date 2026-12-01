package textformatter;

import textformatter.strategy.FormatStrategy;
import textformatter.strategy.JsonFormatter;

import java.io.IOException;
import java.nio.file.Path;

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
        FormatterRegistry registry = FormatterRegistry.withDefaults();

        // A new style is added from the outside; the editor is untouched.
        registry.register(new JsonFormatter());

        // One editor, one document: only the strategy changes.
        DocumentEditor editor = new DocumentEditor(registry.getAll().get(0));
        editor.setContent(TITLE, BODY);

        for (FormatStrategy format : registry.getAll()) {
            editor.setFormatter(format);
            System.out.println("=== Preview: " + editor.getFormatter().getName() + " ===");
            System.out.println(editor.preview());
            System.out.println();
        }

        // Save the document in the format the user chose.
        editor.setFormatter(registry.find("html").orElseThrow());
        Path saved = editor.save(Path.of("exports"), "design-patterns-notes");
        System.out.println("Saved " + editor.getFormatter().getName() + " document to " + saved);
    }
}