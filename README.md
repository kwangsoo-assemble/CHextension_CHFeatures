# CHextension_CHFeatures

A custom CommandHelper (MethodScript) extension for Purpur (Paper-based) servers.
It exposes the Paper API, NMS and other plugins as MethodScript functions and events.
This extension was written with an AI coding assistant (Claude Code) and checked by the maintainer on a real server.

## At a glance

| | 26.4.1 (`main`) | 1.21.8 ([`1.21.8`](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/1.21.8) branch) |
|---|---|---|
| Version | `0.19.0+26.4.1` | `0.17.0` |
| Server API | `paper-api 26.4.1.build.72-alpha` | Paper API 1.21.8-R0.1-SNAPSHOT |
| CommandHelper | [CommandHelper quadaFork](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork) `3.3.5.3` | CommandHelper 3.3.5-SNAPSHOT (letsbuild.net Jenkins build) |
| Java | 25 | 21+ |

Put `chfeatures-<version>.jar` in the server's `plugins/CommandHelper/extensions/`.
Then run `/reloadaliases` or restart the server.
Downloads are on the [Releases](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/releases) page.

## What it does

- Paper API and NMS features as MethodScript functions and events.
- ModelEngine integration.
- [FiguraFSB](https://github.com/kwangsoo-assemble/MCplugin_FiguraFSB_quadaFork) integration.
- [FiguraController](https://github.com/kwangsoo-assemble/MCplugin_FiguraController) integration (0.9.0+).
- Simple Voice Chat integration (0.17.0+).

The function and event list is in `CLAUDE.md` (section `함수 인벤토리`), in Korean.
Per-version changes are in `CHANGELOG.md`, in Korean too.

## More

The [wiki](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/wiki) has the details.

- [Builds](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/wiki/Builds): the two builds, what differs, and how to build them
- [Structure](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/wiki/Structure): the source layout and references
- [History](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/wiki/History)

## License

MIT (`LICENSE`).
