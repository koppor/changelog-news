///usr/bin/env jbang "$0" "$@" ; exit $?
//JAVA 25
//DEPS org.junit.platform:junit-platform-console-standalone:6.1.3
//SOURCES ../src/ChangelogNews.java
//SOURCES AnnouncedEntriesTest.java
//SOURCES ChangelogNewsTest.java
//SOURCES ChangelogParserTest.java
//SOURCES NewsTest.java

import org.junit.platform.console.ConsoleLauncher;

/// Runs the tests: `jbang test/RunTests.java`.
public class RunTests {
    public static void main(String[] args) {
        ConsoleLauncher.main("execute", "--fail-if-no-tests", "--disable-banner", "--details=summary", "--select-package", "io.github.koppor.changelognews");
    }
}
