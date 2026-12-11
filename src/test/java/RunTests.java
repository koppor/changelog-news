///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 25
//DEPS org.junit.platform:junit-platform-console-standalone:6.1.3
//SOURCES ../../main/java/io/github/koppor/changelognews/ChangelogNews.java
//SOURCES io/github/koppor/changelognews/AnnouncedEntriesTest.java
//SOURCES io/github/koppor/changelognews/ChangelogNewsTest.java
//SOURCES io/github/koppor/changelognews/ChangelogParserTest.java
//SOURCES io/github/koppor/changelognews/MessageTest.java
//SOURCES io/github/koppor/changelognews/NewsTest.java

import org.junit.platform.console.ConsoleLauncher;

/// Runs the tests: `jbang src/test/java/RunTests.java`.
public class RunTests {
    public static void main(String[] args) {
        ConsoleLauncher.main("execute", "--fail-if-no-tests", "--disable-banner", "--details=summary", "--select-package", "io.github.koppor.changelognews");
    }
}
