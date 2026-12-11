package io.github.koppor.changelognews;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;

/// The whole tool against a real repository, printing to the terminal instead of opening a window.
class ChangelogNewsTest {

    private static final String ME = "me@example.org";

    @TempDir
    Path repository;

    private Git git;

    @BeforeEach
    void createRepository() throws IOException, InterruptedException {
        git = new Git(repository);
        git.lines("init", "--quiet");
        git.lines("config", "user.email", ME);
        git.lines("config", "user.name", "Me");
        commit("Me", ME, "## [Unreleased]", "### Added", "- An old entry.");
        run();
    }

    @Test
    void afterTheFirstRunNothingIsNew() throws IOException, InterruptedException {
        assertEquals("What's new: nothing new in CHANGELOG.md", firstWords(run(), 6));
    }

    @Test
    void newEntriesAreGroupedByWhoAddedThem() throws IOException, InterruptedException {
        commit("Alice", "alice@example.org", "## [Unreleased]", "### Added", "- Alice added a button.", "- An old entry.");
        commit("Me", ME, "## [Unreleased]", "### Added", "- Alice added a button.", "- I added a menu.", "- An old entry.");

        assertEquals("Changes by Alice\n• Alice added a button.\n\nChanges by me\n• I added a menu.", run());
    }

    @Test
    void aRewordedEntryKeepsItsFirstAuthor() throws IOException, InterruptedException {
        commit("Alice", "alice@example.org", "## [Unreleased]", "### Added", "- Alice added a button to the toolbar.", "- An old entry.");
        commit("Me", ME, "## [Unreleased]", "### Added", "- Alice added a button to the main toolbar. [#1](https://example.org/1)", "- An old entry.");

        assertEquals("Changes by Alice\n• Alice added a button to the main toolbar. [#1](https://example.org/1)", run());
    }

    @Test
    void shownEntriesAreNotShownAgainAfterARelease() throws IOException, InterruptedException {
        commit("Alice", "alice@example.org", "## [Unreleased]", "### Added", "- Alice added a button.", "- An old entry.");
        run();
        commit("Me", ME, "## [Unreleased]", "## [1.0.0] - 2026-01-01", "### Added", "- Alice added a button.", "- An old entry.");

        assertEquals("What's new: nothing new in CHANGELOG.md", firstWords(run(), 6));
    }

    @Test
    void countsUseSingularAndPlural() {
        assertEquals("What's new: showing 1 change at abc. Close the window to continue.", ChangelogNews.message("showing", 1, "abc"));
        assertEquals("What's new: showing 2 changes at abc. Close the window to continue.", ChangelogNews.message("showing", 2, "abc"));
    }

    private void commit(String name, String email, String... changelog) throws IOException, InterruptedException {
        Files.write(repository.resolve("CHANGELOG.md"), List.of(changelog));
        git.lines("add", "CHANGELOG.md");
        git.lines("-c", "user.name=" + name, "-c", "user.email=" + email, "commit", "--quiet", "--message", "Update changelog");
    }

    /// What one run prints.
    private String run() throws IOException, InterruptedException {
        PrintStream terminal = System.out;
        ByteArrayOutputStream printed = new ByteArrayOutputStream();
        System.setOut(new PrintStream(printed, true, StandardCharsets.UTF_8));
        try {
            ChangelogNews.run(git, true);
        } finally {
            System.setOut(terminal);
        }
        return printed.toString(StandardCharsets.UTF_8).strip();
    }

    private static String firstWords(String text, int count) {
        return String.join(" ", List.of(text.split(" ")).subList(0, count));
    }
}
