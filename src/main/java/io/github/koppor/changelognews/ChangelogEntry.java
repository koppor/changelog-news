package io.github.koppor.changelognews;

/// One `- ` line of a changelog together with the `## ` release section and the `### ` heading it stands under.
/// Section and heading are for display; what makes an entry the same entry over time is its text: a release
/// moves every entry from *Unreleased* under the release's section, and that must not make it news again.
///
/// @param section the release, e.g. `Unreleased` or `1.2.0 (2026-05-14)`
/// @param heading the kind of change, e.g. `Added`, `Changed` or `Fixed`
/// @param text    the entry itself, Markdown included, without the leading `- `
record ChangelogEntry(String section, String heading, String text) {
}
