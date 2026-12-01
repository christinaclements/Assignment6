package textformatter.strategy;

import textformatter.model.Document;

/**
 * Strategy interface of the Strategy design pattern.
 * Every output format (plain text, HTML, Markdown, ...) is a separate class
 * that implements this interface. The editor only talks to this interface,
 * so a format can be swapped at runtime and new formats can be added without
 * changing the editor.
 */
public interface FormatStrategy {

    /** A human-readable name for the format, e.g. "HTML". */
    String getName();

    /** The file extension used when saving in this format, without the dot. */
    String getFileExtension();

    /** Converts the document into text in this format. */
    String format(Document document);
}
