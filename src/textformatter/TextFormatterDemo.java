package textformatter;

import textformatter.strategy.HtmlFormatter;
import textformatter.strategy.MarkdownFormatter;
import textformatter.strategy.PlainTextFormatter;

/**
 * Console demo for the Text Formatter system (Strategy pattern).
 */
public class TextFormatterDemo {

    static final String TITLE = "Design Patterns Notes";
    static final String BODY = """
            The **Strategy** pattern lets us pick an algorithm at _runtime_.

            Each format is its own class, so the editor stays **simple** & clean.
            """;

    public static void main(String[] args) {
        DocumentEditor editor = new DocumentEditor(new PlainTextFormatter());
        editor.setContent(TITLE, BODY);

        System.out.println("=== " + editor.getFormatter().getName() + " ===");
        System.out.println(editor.preview());

        DocumentEditor htmlEditor = new DocumentEditor(new HtmlFormatter());
        htmlEditor.setContent(TITLE, BODY);
        System.out.println("\n=== " + htmlEditor.getFormatter().getName() + " ===");
        System.out.println(htmlEditor.preview());

        DocumentEditor markdownEditor = new DocumentEditor(new MarkdownFormatter());
        markdownEditor.setContent(TITLE, BODY);
        System.out.println("\n=== " + markdownEditor.getFormatter().getName() + " ===");
        System.out.println(markdownEditor.preview());
    }
}