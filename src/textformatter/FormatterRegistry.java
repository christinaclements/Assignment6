package textformatter;

import textformatter.strategy.FormatStrategy;
import textformatter.strategy.HtmlFormatter;
import textformatter.strategy.MarkdownFormatter;
import textformatter.strategy.PlainTextFormatter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Keeps the list of formatting styles the application offers.
 * To add a new style (for example JSON or XML) you write a new class that
 * implements FormatStrategy and call register. Neither
 * DocumentEditor nor the existing strategies change.
 */
public class FormatterRegistry {

    private final Map<String, FormatStrategy> strategies = new LinkedHashMap<>();

    /** Creates a registry that already contains the built-in formats. */
    public static FormatterRegistry withDefaults() {
        FormatterRegistry registry = new FormatterRegistry();
        registry.register(new PlainTextFormatter());
        registry.register(new HtmlFormatter());
        registry.register(new MarkdownFormatter());
        return registry;
    }

    /**
     * Adds a formatting style. If a style with the same name already exists,
     * it is replaced.
     */
    public void register(FormatStrategy strategy) {
        Objects.requireNonNull(strategy, "strategy");
        strategies.put(strategy.getName().toLowerCase(), strategy);
    }

    /** Looks up a style by name, ignoring upper/lower case. */
    public Optional<FormatStrategy> find(String name) {
        return Optional.ofNullable(strategies.get(name.toLowerCase()));
    }

    /** All registered styles, in the order they were added. */
    public List<FormatStrategy> getAll() {
        return new ArrayList<>(strategies.values());
    }
}
