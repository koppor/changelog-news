#!/usr/bin/env bash
# Runs changelog-news (the command given as arguments) in a scratch checkout with one news entry, under Xvfb,
# and closes the window with Escape (the Cancel button; Enter would press the focused Continue). Fails unless it
# exits cancelled, or on an exception on the console: a native image without enough reachability metadata starts fine and fails only when the window opens.
# Used by CI on the native image, and with the tracing agent to regenerate the metadata (see README).
set -euo pipefail
icon=$(cd "$(dirname "$0")/../../.." && pwd)/docs/window.png
repo=$(mktemp -d)
log=$(mktemp)
trap 'rm -rf "$repo" "$log"' EXIT
git -C "$repo" init -q
git -C "$repo" config user.email me@example.org
git -C "$repo" config user.name Me
printf '# Changelog\n\n## [Unreleased]\n\n### Added\n\n- First\n' > "$repo/CHANGELOG.md"
git -C "$repo" add CHANGELOG.md
git -C "$repo" commit -qm first
(cd "$repo" && "$@" --stdout)
printf -- '- Second with **bold**, *italic*, `code` and a [link](https://example.org)\n' >> "$repo/CHANGELOG.md"
git -C "$repo" commit -qam second
status=0
xvfb-run -a bash -c '
    (cd "$0" && "${@}") &
    app=$!
    for _ in $(seq 60); do
        win=$(xdotool search --name "What.s new" 2>/dev/null | head -1) && [ -n "$win" ] && break
        kill -0 $app 2>/dev/null || break
        sleep 1
    done
    [ -n "${win:-}" ] && { sleep 2; xdotool windowfocus "$win"; sleep 1; xdotool key Escape; }
    wait $app
' "$repo" "$@" --icon "$icon" > "$log" 2>&1 || status=$?
cat "$log"
if [ "$status" -ne 1 ] || ! grep -q "What's new: cancelled." "$log" || grep -q -e Exception -e 'No toolkit' -e 'cannot load the icon' "$log"; then
    echo "smoke test failed (exit $status)" >&2
    exit 1
fi
grep -q "showing 1 change" "$log" || { echo "smoke test failed: no window shown" >&2; exit 1; }
