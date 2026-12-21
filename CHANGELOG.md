# Changelog for Enemy Echelons API 1.21.1 for NeoForge

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.1] - 2026-12-20

### Fixed
- the mod version was missing from the jar (it showed as `${mod_version}`), so mods that require this API couldn't match it.

### Changed
- Requires GottschCore 2.7.0 or newer (GottschCore's version format changed from `1.21.1-2.x.x` to `2.x.x`, which older range checks rejected).
- version format is now `1.0.1` instead of `1.21.1-1.0.0`, like the other gottsch mods.

## [1.0.0] - 2025-08-08

Initial Release of Enemy Echelons API - Server