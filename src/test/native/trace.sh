#!/usr/bin/env bash
# Regenerates the GraalVM reachability metadata: runs the smoke test on the JVM under the tracing agent.
# Needs GraalVM as the JDK JBang runs (JAVA_HOME). Runs on the class path, as `jbang --native` builds:
# JBang's own `run` puts JavaFX on the module path, and the agent would record module-qualified resources the
# native image then does not find.
set -euo pipefail
root=$(cd "$(dirname "$0")/../../.." && pwd)
script="$root/src/main/java/io/github/koppor/changelognews/ChangelogNews.java"
jbang build "$script" >/dev/null
"$(dirname "$0")/smoke.sh" java \
    -agentlib:native-image-agent=config-output-dir="$root/src/main/resources/META-INF/native-image/io.github.koppor/changelog-news" \
    --enable-native-access=ALL-UNNAMED \
    -cp "$(jbang info classpath "$script")" io.github.koppor.changelognews.ChangelogNews
