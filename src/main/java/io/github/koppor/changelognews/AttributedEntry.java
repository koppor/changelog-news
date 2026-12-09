package io.github.koppor.changelognews;

/// A changelog entry and who wrote it.
record AttributedEntry(Contributor by, ChangelogEntry entry) {
}
