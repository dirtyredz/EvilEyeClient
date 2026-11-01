package io.github.dirtyredz.evileyeclient.screens.controls;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * A parsed search string: space separated terms that must all match. A term is plain text (matches the
 * binding name, category name or key name) or carries a {@code name:}, {@code category:} or {@code key:}
 * prefix that restricts it to that field. Matching is a case-insensitive substring test.
 */
public final class KeySearchQuery {
    public static final KeySearchQuery EMPTY = new KeySearchQuery(List.of());

    public enum Field {
        ANY,
        NAME,
        CATEGORY,
        KEY
    }

    public record Term(Field field, String text) {
    }

    private final List<Term> terms;

    private KeySearchQuery(List<Term> terms) {
        this.terms = terms;
    }

    /** Parses the text. A prefix with nothing after it yet (the user is still typing) is ignored. */
    public static KeySearchQuery parse(String text) {
        if (text == null || text.isBlank()) {
            return EMPTY;
        }
        List<Term> terms = new ArrayList<>();
        for (String token : text.trim().split("\s+")) {
            String lower = token.toLowerCase(Locale.ROOT);
            Field field = Field.ANY;
            String body = lower;
            int colon = lower.indexOf(':');
            if (colon > 0) {
                Field prefixed = fieldFor(lower.substring(0, colon));
                if (prefixed != null) {
                    field = prefixed;
                    body = lower.substring(colon + 1);
                }
            }
            if (!body.isEmpty()) {
                terms.add(new Term(field, body));
            }
        }
        return terms.isEmpty() ? EMPTY : new KeySearchQuery(List.copyOf(terms));
    }

    private static Field fieldFor(String prefix) {
        return switch (prefix) {
            case "name" -> Field.NAME;
            case "category" -> Field.CATEGORY;
            case "key" -> Field.KEY;
            default -> null;
        };
    }

    public boolean isEmpty() {
        return terms.isEmpty();
    }

    public List<Term> terms() {
        return terms;
    }

    public boolean matches(KeyRecord record) {
        for (Term term : terms) {
            if (!matches(term, record)) {
                return false;
            }
        }
        return true;
    }

    private static boolean matches(Term term, KeyRecord record) {
        return switch (term.field()) {
            case NAME -> contains(record.name(), term.text());
            case CATEGORY -> contains(record.category(), term.text());
            case KEY -> contains(record.keyName(), term.text());
            case ANY -> contains(record.name(), term.text())
                    || contains(record.category(), term.text())
                    || contains(record.keyName(), term.text());
        };
    }

    private static boolean contains(String haystack, String needleLower) {
        return haystack.toLowerCase(Locale.ROOT).contains(needleLower);
    }
}
