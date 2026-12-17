package io.github.koppor.changelognews;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NewsTest {

    private static final Contributor ALICE = new Contributor.Other("Alice");
    private static final Contributor BOB = new Contributor.Other("Bob");
    private static final Contributor ME = new Contributor.Me();
    private static final ChangelogEntry ADDED = new ChangelogEntry("Unreleased", "Added", "added");
    private static final ChangelogEntry FIXED = new ChangelogEntry("Unreleased", "Fixed", "fixed");
    private static final ChangelogEntry MINE = new ChangelogEntry("Unreleased", "Fixed", "**Bold** start, <kbd>Ctrl</kbd> + <kbd>W</kbd>.");

    @Test
    void groupsListOthersAsTheyAppearThenMe() {
        News news = new News(List.of(
                new AttributedEntry(ME, MINE),
                new AttributedEntry(BOB, FIXED),
                new AttributedEntry(ALICE, ADDED),
                new AttributedEntry(BOB, ADDED)));

        assertEquals(List.of(BOB, ALICE, ME), List.copyOf(news.grouped().keySet()));
        assertEquals(List.of(new AttributedEntry(BOB, FIXED), new AttributedEntry(BOB, ADDED)), news.grouped().get(BOB));
    }

    @Test
    void plainTextIsOneBulletPerEntryUnderItsGroupTitle() {
        News news = new News(List.of(new AttributedEntry(ME, MINE), new AttributedEntry(ALICE, ADDED)));

        assertEquals("Changes by Alice\n• added\n\nChanges by me\n• Bold start, Ctrl + W.", news.asPlainText());
    }

    @Test
    void plainTextDropsItalicAsterisksOnly() {
        ChangelogEntry entry = new ChangelogEntry("Unreleased", "Changed", "Group *Due today* after *Overdue*, 2 * 3 * 4, `*.java` and `*.css`.");

        assertEquals("Changes by me\n• Group Due today after Overdue, 2 * 3 * 4, `*.java` and `*.css`.", new News(List.of(new AttributedEntry(ME, entry))).asPlainText());
    }
}
