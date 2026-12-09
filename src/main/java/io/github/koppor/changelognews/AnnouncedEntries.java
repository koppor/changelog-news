package io.github.koppor.changelognews;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.SequencedSet;
import java.util.Set;
import java.util.stream.Collectors;

/// The changelog entries announced so far, kept in a file: one entry per line, its section, heading and text
/// separated by tabs. The text comes last and may itself contain tabs; a section or heading is a Markdown title
/// and never does.
/// Announcing adds to the file: an entry shown once stays announced, whichever revision is checked out later.
///
/// The file lives in the checkout's git directory, so it follows the worktree and is never committed.
final class AnnouncedEntries {

    private static final String FILE_NAME = "whats-new-announced.tsv";
    private static final String FIELD_SEPARATOR = "\t";

    private final Path file;

    AnnouncedEntries(Path file) {
        this.file = file;
    }

    /// The announced entries of the checkout whose git directory is `gitDir`.
    static AnnouncedEntries inGitDir(Path gitDir) {
        return new AnnouncedEntries(gitDir.resolve(FILE_NAME));
    }

    /// The announced entries, or empty when nothing has been announced yet — the first run in a checkout.
    Optional<Set<ChangelogEntry>> read() throws IOException {
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        return Optional.of(Files.readAllLines(file).stream()
                                .map(AnnouncedEntries::fromLine)
                                .flatMap(Optional::stream)
                                .collect(Collectors.toUnmodifiableSet()));
    }

    /// Adds `entries` to the announced ones: from now on, none of them is news. The file is replaced in one
    /// step, so an interrupted write leaves the entries announced before, never a partial file.
    void announce(Collection<ChangelogEntry> entries) throws IOException {
        SequencedSet<ChangelogEntry> all = new LinkedHashSet<>(read().orElse(Set.of()));
        all.addAll(entries);
        Path directory = file.toAbsolutePath().getParent();
        Files.createDirectories(directory);
        Path fresh = Files.createTempFile(directory, FILE_NAME, ".tmp");
        Files.write(fresh, all.stream().map(AnnouncedEntries::toLine).toList());
        Files.move(fresh, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String toLine(ChangelogEntry entry) {
        return String.join(FIELD_SEPARATOR, entry.section(), entry.heading(), entry.text());
    }

    private static Optional<ChangelogEntry> fromLine(String line) {
        String[] fields = line.split(FIELD_SEPARATOR, 3);
        if (fields.length != 3) {
            return Optional.empty();
        }
        return Optional.of(new ChangelogEntry(fields[0], fields[1], fields[2]));
    }
}
