package textformatter.model;

import java.util.Objects;

/**
 * A piece of text inside a paragraph that shares the same styling.
 */
public final class TextRun {

    private final String text;
    private final boolean bold;
    private final boolean italic;

    public TextRun(String text, boolean bold, boolean italic) {
        this.text = Objects.requireNonNull(text, "text");
        this.bold = bold;
        this.italic = italic;
    }

    public static TextRun plain(String text) {
        return new TextRun(text, false, false);
    }

    public String getText() {
        return text;
    }

    public boolean isBold() {
        return bold;
    }

    public boolean isItalic() {
        return italic;
    }
}