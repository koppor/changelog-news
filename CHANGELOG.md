# Changelog

All notable changes to changelog-news are documented in this file.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).
Versions are release dates ([CalVer](https://calver.org/), `YYYY-MM-DD`), tagged `v<date>` on GitHub.
Changes collect under *Unreleased* until the next morning's automatic release turns them into that day's version.

## [2026-12-18] - 2026-12-18

### Fixed

- Text in single asterisks is shown in *italics* instead of with the asterisks.

## [2026-12-12] - 2026-12-12

### Added

- `--icon <file>` shows the icon of the program that is about to start in the window and the taskbar.
- `--help` lists the options. An unknown option prints that list instead of the news, still exiting with 0.

### Changed

- The window switches between light and dark mode when the desktop does, also while it is open.
- The window opens with *Continue* focused, so Enter continues instead of opening the first link.

### Fixed

- The first run says "1 entry" instead of "1 entries".

## [2026-11-30] - 2026-11-30

### Added

- Initial version: a window (or, with `--stdout`, plain text) listing the `CHANGELOG.md` entries that are new in the checkout since the last run, grouped into changes by others and changes by me.

### Changed

- The window has a modern look with a slim scrollbar, following the desktop's light or dark mode.

[2026-12-18]: https://github.com/koppor/changelog-news/compare/v2026-12-12...v2026-12-18
[2026-12-12]: https://github.com/koppor/changelog-news/compare/v2026-11-30...v2026-12-12
[2026-11-30]: https://github.com/koppor/changelog-news/commits/v2026-11-30
