package textformatter.model;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The document being edited. It stores content (a title and paragraphs).
 */
public final class Document {

    /** **text** marks bold. [*] means a literal asterisk
     * .+? means "at least one character, but stop at the first chance you get."
     * */
    private static final String BOLD = "[*][*](.+?)[*][*]";

    /** _text_ marks italic. */
    private static final String ITALIC = "_(.+?)_";

    /** Matches either marker: group 1 is bold text, group 2 is italic text. */
    private static final Pattern INLINE_STYLE = Pattern.compile(BOLD + "|" + ITALIC);

    private final String title;
    private final List<Paragraph> paragraphs;

    public Document(String title, List<Paragraph> paragraphs) {
        this.title = title == null ? "" : title.trim();
        this.paragraphs = List.copyOf(paragraphs);
    }

    /**
     * Builds a document from the text a user typed in the editor.
     * Paragraphs are separated by one or more blank lines.
     * **text** marks bold text.
     * _text_ marks italic text.
     */
    public static Document fromEditorText(String title, String body) {
        List<Paragraph> paragraphs = new ArrayList<>();
        if (body == null) {
            return new Document(title, paragraphs);
        }

        StringBuilder current = new StringBuilder(); // the paragraph being built
        for (String line : body.lines().toList()) {
            String text = line.trim();
            if (text.isEmpty()) {
                // A blank line ends the current paragraph.
                addParagraph(paragraphs, current);
            } else {
                // A normal line joins the current paragraph, separated by a space.
                if (current.length() > 0) {
                    current.append(' ');
                }
                current.append(text);
            }
        }
        addParagraph(paragraphs, current); // the last paragraph has no blank line after it
        return new Document(title, paragraphs);
    }

    /** Adds the text collected so far as a paragraph, then starts a new one. */
    private static void addParagraph(List<Paragraph> paragraphs, StringBuilder current) {
        if (current.length() > 0) {
            paragraphs.add(parseParagraph(current.toString()));
            current.setLength(0);
        }
    }
    /**
     * Splits one paragraph of editor text into styled runs.
     * The text is scanned for **bold** and _italic_ markers.
     * Each marked piece becomes a bold or italic TextRun with the
     * markers removed, and the plain text between markers becomes an
     * unstyled run.
     */
    private static Paragraph parseParagraph(String text) {
        List<TextRun> runs = new ArrayList<>();
        Matcher matcher = INLINE_STYLE.matcher(text);
        int last = 0;
        while (matcher.find()) {
            if (matcher.start() > last) {
                runs.add(TextRun.plain(text.substring(last, matcher.start())));
            }
            if (matcher.group(1) != null) {
                runs.add(new TextRun(matcher.group(1), true, false));
            } else {
                runs.add(new TextRun(matcher.group(2), false, true));
            }
            last = matcher.end();
        }
        if (last < text.length()) {
            runs.add(TextRun.plain(text.substring(last)));
        }
        return new Paragraph(runs);
    }

    public String getTitle() {
        return title;
    }

    public List<Paragraph> getParagraphs() {
        return paragraphs;
    }
}