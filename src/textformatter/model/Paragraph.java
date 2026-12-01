package textformatter.model;

import java.util.List;

/**
 * A paragraph is an ordered list of text runs.
 */
public final class Paragraph {

    private final List<TextRun> runs;

    public Paragraph(List<TextRun> runs) {
        this.runs = List.copyOf(runs);
    }

    public List<TextRun> getRuns() {
        return runs;
    }

    /** Returns the paragraph's text with all styling removed. */
    public String getPlainText() {
        StringBuilder sb = new StringBuilder();
        for (TextRun run : runs) {
            sb.append(run.getText());
        }
        return sb.toString();
    }
}