# changelog-news

What's new in this checkout since I last looked?

After a `git pull`, `changelog-news` shows the entries of `CHANGELOG.md` you have not seen yet, grouped by who wrote them: changes by others first, then your own.
It is made to sit between pulling and starting the freshly pulled program.

![The window: changes by Alice, then changes by me](docs/window.png)

## Usage

Run it in a git checkout whose `CHANGELOG.md` follows [Keep a Changelog](https://keepachangelog.com):

```bash
jbang changelog-news@koppor/changelog-news            # a window
jbang changelog-news@koppor/changelog-news --stdout   # plain text instead
jbang changelog-news@koppor/changelog-news --icon app.png   # a window with the icon of your program
jbang changelog-news@koppor/changelog-news --help           # all options
```

jbang asks once whether to trust the catalog.

- **Continue** (or closing the window) exits with 0, **Cancel** exits with 1, so a script can stop there:

  ```bash
  git pull && jbang changelog-news@koppor/changelog-news && ./gradlew run
  ```

- The first run in a checkout only records the current changelog and shows nothing.
- A failure (no git, no changelog) is reported and exits with 0: the news never block the program you want to start.
- Without a display, the news are printed as with `--stdout`.

## How it works

- **What is new** is decided by the entries shown before, not by a commit range. They are kept in `whats-new-announced.tsv` inside the checkout's git directory, so nothing is shown twice and nothing is missed. An entry is known by its text: a release that moves entries from *Unreleased* into its own section does not make them news again.
  Other tools may read and add to this file, so an entry read there is not shown here again (ContextSwitcher's in-app *What's new* does): one entry per line, release, heading and text separated by tabs, the text last with continuation lines joined by a space. Replace the file in one step (write a temporary file, then rename) and keep the lines already in it.
- **Who wrote an entry** is the author of the commit that first added it. A later rewording or link fix by someone else keeps the original author. Entries first committed under the checkout's `user.email` are yours.

## Development

The tool is a [JBang](https://www.jbang.dev/) script, `src/main/java/io/github/koppor/changelognews/ChangelogNews.java`, with its classes next to it; there is no build file.
The sources follow the Maven layout (`src/main/java`, `src/main/resources`, `src/test/java`); the GraalVM reachability metadata is in `src/main/resources/META-INF/native-image`.

```bash
jbang src/main/java/io/github/koppor/changelognews/ChangelogNews.java --stdout   # run from the sources
jbang src/test/java/RunTests.java                                                # run the tests
```

CI also builds a GraalVM native image and opens its window under Xvfb (`src/test/native/smoke.sh`).
When that fails after a change, regenerate the reachability metadata with GraalVM as `JAVA_HOME`
(needs `xvfb-run` and `xdotool`):

```bash
src/test/native/trace.sh
GRAALVM_HOME=$JAVA_HOME jbang export native -O changelog-news src/main/java/io/github/koppor/changelognews/ChangelogNews.java
src/test/native/smoke.sh "$PWD/changelog-news"
```
