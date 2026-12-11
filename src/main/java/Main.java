///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 25
//DEPS org.openjfx:javafx-controls:27.0.1.1
//DEPS org.aesh:aesh:3.19.4
// JavaFX loads its native libraries through System.load, which Java 25 flags (JEP 472). jbang puts JavaFX on the
// module path, so the caller is the `javafx.graphics` module. Without this, every run prints four WARNING lines.
//RUNTIME_OPTIONS --enable-native-access=javafx.graphics
// In a native image JavaFX is on the class path (see src/test/native/trace.sh), so the caller is the unnamed module.
//NATIVE_OPTIONS --enable-native-access=ALL-UNNAMED
//SOURCES io/github/koppor/changelognews/ChangelogNews.java
//SOURCES io/github/koppor/changelognews/AnnouncedEntries.java
//SOURCES io/github/koppor/changelognews/AttributedEntry.java
//SOURCES io/github/koppor/changelognews/ChangelogEntry.java
//SOURCES io/github/koppor/changelognews/ChangelogParser.java
//SOURCES io/github/koppor/changelognews/Contributor.java
//SOURCES io/github/koppor/changelognews/EntryOrigins.java
//SOURCES io/github/koppor/changelognews/Git.java
//SOURCES io/github/koppor/changelognews/InlineMarkdown.java
//SOURCES io/github/koppor/changelognews/News.java
//SOURCES io/github/koppor/changelognews/NewsView.java
//SOURCES io/github/koppor/changelognews/NewsWindow.java
//FILES io/github/koppor/changelognews/news.css=../resources/io/github/koppor/changelognews/news.css
//FILES META-INF/native-image/io.github.koppor/changelog-news/reachability-metadata.json=../resources/META-INF/native-image/io.github.koppor/changelog-news/reachability-metadata.json

// A compact source file (JEP 512): it holds the JBang directives, the command itself is ChangelogNews, which the
// tests and the native-image tracing reach by name.
import io.github.koppor.changelognews.ChangelogNews;

void main(String[] args) {
    ChangelogNews.main(args);
}
