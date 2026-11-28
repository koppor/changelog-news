package io.github.koppor.changelognews;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/// Who first added a changelog entry.
///
/// `git log -S` finds the commit where the entry's current wording appeared. When that commit reworded an
/// older entry (a removed line in the same hunk shares at least half of its words), the search follows the
/// older wording back: a link fix or a rewording by someone else keeps the original author.
final class EntryOrigins {

    private static final Pattern WORD = Pattern.compile("\\w+");
    private static final double REWORDING_SHARED_WORDS = 0.5;
    private static final int MAX_REWORDING_HOPS = 8;

    /// The commit that first added an entry, and who wrote it.
    private record Origin(String commit, String email, String name) {
    }

    private final Git git;
    private final String changelog;
    private final String myEmail;

    /// @param changelog the path of the changelog inside the repository
    /// @param myEmail   the checkout's `user.email`; entries first added under it are mine
    EntryOrigins(Git git, String changelog, String myEmail) {
        this.git = git;
        this.changelog = changelog;
        this.myEmail = myEmail;
    }

    /// `entry` with who first added its `bulletLine` (the `- ` line as committed, without the marker); mine
    /// when the history does not tell.
    AttributedEntry attribute(ChangelogEntry entry, String bulletLine) throws IOException, InterruptedException {
        Contributor by = origin(bulletLine, 0).map(this::contributor).orElseGet(Contributor.Me::new);
        return new AttributedEntry(by, entry);
    }

    private Contributor contributor(Origin origin) {
        return myEmail.equalsIgnoreCase(origin.email()) ? new Contributor.Me() : new Contributor.Other(origin.name());
    }

    /// The commit that first added the entry now reading `text`, following up to [#MAX_REWORDING_HOPS] rewordings back.
    private Optional<Origin> origin(String text, int hops) throws IOException, InterruptedException {
        List<String> found = git.lines("log", "--reverse", "--format=%H%x09%ae%x09%an", "--pickaxe-regex", "-S" + quoteFreeRegex(text), "--", changelog);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        String[] fields = found.getFirst().split("\t", 3);
        Origin origin = new Origin(fields[0], fields.length > 1 ? fields[1] : "", fields.length > 2 ? fields[2] : "");
        if (hops >= MAX_REWORDING_HOPS) {
            return Optional.of(origin);
        }
        Optional<String> olderWording = rewordedFrom(origin.commit(), text);
        if (olderWording.isPresent()) {
            return origin(olderWording.get(), hops + 1);
        }
        return Optional.of(origin);
    }

    /// The entry `commit` replaced by `text`: the removed line of the hunk adding `text` that shares the most
    /// words with it, at least [#REWORDING_SHARED_WORDS] of them; empty for a plain addition.
    private Optional<String> rewordedFrom(String commit, String text) throws IOException, InterruptedException {
        List<String> removed = new ArrayList<>();
        boolean hunkAddsText = false;
        for (String line : git.lines("show", "--format=", "-U0", commit, "--", changelog)) {
            if (line.startsWith("@@")) {
                if (hunkAddsText) {
                    break;
                }
                removed.clear();
            } else if (line.startsWith("-- ")) {
                removed.add(line.substring(3).strip());
            } else if (line.startsWith("+- ") && line.contains(text)) {
                hunkAddsText = true;
            }
        }
        if (!hunkAddsText) {
            return Optional.empty();
        }
        Set<String> words = words(text);
        Optional<String> best = Optional.empty();
        double bestShare = REWORDING_SHARED_WORDS;
        for (String candidate : removed) {
            Set<String> common = words(candidate);
            common.retainAll(words);
            double share = words.isEmpty() ? 0 : (double) common.size() / words.size();
            if (share >= bestShare && !candidate.equals(text)) {
                best = Optional.of(candidate);
                bestShare = share;
            }
        }
        return best;
    }

    /// An extended regex matching `text` literally, with `"` and `\` matched by `.` instead: on Windows, Java
    /// passes an argument's embedded quotes unescaped, so git would receive `text` split into several arguments.
    static String quoteFreeRegex(String text) {
        StringBuilder regex = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (c == '"' || c == '\\') {
                regex.append('.');
            } else {
                if (".[]()*+?{}|^$".indexOf(c) >= 0) {
                    regex.append('\\');
                }
                regex.append(c);
            }
        }
        return regex.toString();
    }

    private static Set<String> words(String text) {
        Set<String> words = new HashSet<>();
        Matcher matcher = WORD.matcher(text.toLowerCase());
        while (matcher.find()) {
            words.add(matcher.group());
        }
        return words;
    }
}
