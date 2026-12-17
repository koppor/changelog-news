package io.github.koppor.changelognews;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.StringJoiner;
import java.util.regex.Pattern;

/// The changelog entries not seen yet, grouped for display by who wrote them.
record News(List<AttributedEntry> items) {

    /// Every other contributor as they first appear, then me: what others did is the news, my own entries I know.
    private static final Comparator<Contributor> OTHERS_FIRST = Comparator.comparing(contributor -> contributor instanceof Contributor.Me);

    /// Code spans match first, so that an asterisk inside one is kept.
    private static final Pattern CODE_OR_ITALIC = Pattern.compile("(?<code>`[^`]+`)|" + InlineMarkdown.ITALIC);

    News {
        items = List.copyOf(items);
    }

    boolean isEmpty() {
        return items.isEmpty();
    }

    int size() {
        return items.size();
    }

    /// The items by contributor, others first; within a group in changelog order.
    SequencedMap<Contributor, List<AttributedEntry>> grouped() {
        SequencedMap<Contributor, List<AttributedEntry>> groups = new LinkedHashMap<>();
        items.stream()
             .map(AttributedEntry::by)
             .distinct()
             .sorted(OTHERS_FIRST)
             .forEach(by -> groups.put(by, items.stream().filter(item -> item.by().equals(by)).toList()));
        return groups;
    }

    static String groupTitle(Contributor contributor) {
        return switch (contributor) {
            case Contributor.Other other ->
                    Message.CHANGES_BY.format(other.name());
            case Contributor.Me _ ->
                    Message.CHANGES_BY_ME.format();
        };
    }

    /// The groups as text for a terminal, one bullet per entry with the emphasis and key markup dropped.
    String asPlainText() {
        StringJoiner groups = new StringJoiner("\n\n");
        grouped().forEach((contributor, entries) -> {
            StringJoiner group = new StringJoiner("\n");
            group.add(groupTitle(contributor));
            entries.forEach(item -> group.add("• " + plain(item.entry().text())));
            groups.add(group.toString());
        });
        return groups.toString();
    }

    private static String plain(String text) {
        String unemphasized = CODE_OR_ITALIC.matcher(text.replace("**", "")).replaceAll("${code}${italic}");
        return unemphasized.replace("<kbd>", "").replace("</kbd>", "");
    }
}
