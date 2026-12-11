///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 25
//DEPS org.openjfx:javafx-controls:27.0.1.1
// JavaFX loads its native libraries through System.load, which Java 25 flags (JEP 472). jbang puts JavaFX on the
// module path, so the caller is the `javafx.graphics` module. Without this, every run prints four WARNING lines.
//RUNTIME_OPTIONS --enable-native-access=javafx.graphics
// In a native image JavaFX is on the class path (see src/test/native/trace.sh), so the caller is the unnamed module.
//NATIVE_OPTIONS --enable-native-access=ALL-UNNAMED
//SOURCES AnnouncedEntries.java
//SOURCES AttributedEntry.java
//SOURCES ChangelogEntry.java
//SOURCES ChangelogParser.java
//SOURCES Contributor.java
//SOURCES EntryOrigins.java
//SOURCES Git.java
//SOURCES InlineMarkdown.java
//SOURCES News.java
//SOURCES NewsView.java
//SOURCES NewsWindow.java
//FILES io/github/koppor/changelognews/news.css=../../../../../resources/io/github/koppor/changelognews/news.css
//FILES META-INF/native-image/io.github.koppor/changelog-news/reachability-metadata.json=../../../../../resources/META-INF/native-image/io.github.koppor/changelog-news/reachability-metadata.json

package io.github.koppor.changelognews;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Set;
import java.util.stream.Collectors;

/// "What's new in this checkout since I last looked", personalized.
///
/// Shows the `CHANGELOG.md` entries at `HEAD` that were not announced yet, grouped by who wrote them, and
/// announces everything at `HEAD`. Made to run between `git pull` and starting the freshly pulled program:
/// "Continue" (or closing the window) exits 0, "Cancel" exits 1. `--stdout` prints instead of opening a window.
/// `--icon <file>` gives the window the icon of that program.
/// The first run in a checkout only records the changelog.
///
/// The news never block the caller: a failure is reported and exits 0, and the news stay unannounced for the
/// next run.
///
/// The terminal always says what happened: the caller waits for as long as the window is open, so a window
/// that opened behind another one, or a run with nothing new, is otherwise indistinguishable from a hang.
public final class ChangelogNews {

    private static final String CHANGELOG = "CHANGELOG.md";
    private static final String STDOUT_FLAG = "--stdout";
    private static final String ICON_OPTION = "--icon";
    private static final String ENTRY_PREFIX = "- ";
    private static final int CANCELLED = 1;

    private ChangelogNews() {
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> options = List.of(args);
        int icon = options.indexOf(ICON_OPTION) + 1;
        if (icon > 0 && icon < options.size()) {
            NewsWindow.useIcon(options.get(icon));
        }
        try {
            if (run(new Git(Path.of("").toAbsolutePath()), options.contains(STDOUT_FLAG)) == NewsWindow.Answer.CANCEL) {
                System.out.println("What's new: cancelled.");
                System.exit(CANCELLED);
            }
        } catch (IOException e) {
            System.err.println("What's new is unavailable: " + e.getMessage());
        }
    }

    static NewsWindow.Answer run(Git git, boolean toStdout) throws IOException, InterruptedException {
        AnnouncedEntries announced = AnnouncedEntries.inGitDir(Path.of(git.lines("rev-parse", "--absolute-git-dir").getFirst()));
        String head = git.lines("show", "--no-patch", "--date=format:%Y-%m-%d %H:%M", "--format=%h (%cd)", "HEAD").getFirst();
        List<String> changelog = git.lines("show", "HEAD:" + CHANGELOG);
        SequencedMap<Integer, ChangelogEntry> entriesByLine = ChangelogParser.entries(changelog);
        List<ChangelogEntry> entries = List.copyOf(entriesByLine.values());
        Optional<Set<ChangelogEntry>> announcedSoFar = announced.read();
        if (announcedSoFar.isEmpty()) {
            announced.announce(entries);
            System.out.println("What's new: first run, recorded the " + entries.size() + " entries of " + CHANGELOG + " at " + head + ". News show from the next run on.");
            return NewsWindow.Answer.CONTINUE;
        }
        // Without `--default`, an unset user.email is a failing command, not an empty answer.
        EntryOrigins origins = new EntryOrigins(git, CHANGELOG, git.lines("config", "--default", "", "--get", "user.email").getFirst());
        News news = pending(entriesByLine, announcedSoFar.get(), changelog, origins);
        if (news.isEmpty()) {
            announced.announce(entries);
            System.out.println("What's new: nothing new in " + CHANGELOG + " at " + head + ".");
            return NewsWindow.Answer.CONTINUE;
        }
        if (toStdout || GraphicsEnvironment.isHeadless()) {
            System.out.println(news.asPlainText());
            announced.announce(entries);
            return NewsWindow.Answer.CONTINUE;
        }
        System.out.println("What's new: showing " + news.size() + (news.size() == 1 ? " change" : " changes") + " at " + head + ". Close the window to continue.");
        // Announced once the window is on screen: a failure before that keeps the news for the next run.
        return NewsWindow.show(news, "What's new — " + head, () -> remember(announced, entries));
    }

    /// The entries not among `announced`, each with who first added it. An entry listed in two sections (a merge
    /// filing it under a release too) shows once, in the newest.
    private static News pending(SequencedMap<Integer, ChangelogEntry> entriesByLine, Set<ChangelogEntry> announced, List<String> changelog, EntryOrigins origins) throws IOException, InterruptedException {
        Set<String> knownTexts = announced.stream().map(ChangelogEntry::text).collect(Collectors.toCollection(HashSet::new));
        List<AttributedEntry> items = new ArrayList<>();
        for (Map.Entry<Integer, ChangelogEntry> entryAtLine : entriesByLine.entrySet()) {
            ChangelogEntry entry = entryAtLine.getValue();
            if (knownTexts.add(entry.text())) {
                // The history is searched for the bullet line as committed: an entry continued on further lines
                // is joined for display only.
                String bulletLine = changelog.get(entryAtLine.getKey()).substring(ENTRY_PREFIX.length()).strip();
                items.add(origins.attribute(entry, bulletLine));
            }
        }
        return new News(items);
    }

    private static void remember(AnnouncedEntries announced, List<ChangelogEntry> entries) {
        try {
            announced.announce(entries);
        } catch (IOException e) {
            System.err.println("What's new cannot remember the announced entries: " + e.getMessage());
        }
    }
}
