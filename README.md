# Jólasveinar — The Shoe in the Window

Iceland doesn't have one Santa. It has thirteen.

For the thirteen nights before Christmas, Icelandic children put a shoe on the
windowsill. Overnight, one of the Jólasveinar — the Yule Lads — visits. If you've
been good, you find a small gift in the shoe. If you haven't, you find a raw
potato.

This mod brings that thirteen-night cycle into Minecraft.

> [!NOTE]
> Built for the [WinterJam](https://winterjam.tophatcat.dev/) (Dec 12 – Jan 10).
> This is a jam project: expect rapid changes and rough edges.

## Status

`0.1.0` — early development. See the
[CurseForge page](<your link>) / [Modrinth page](<your link>) for the current
feature list.

| Feature | Status |
|---|---|
| Shoe block (placeable on a windowsill) | ✅ |
| Thirteen-night season clock (SavedData) | ✅ |
| Nightly shoe resolution: offering → gift, bare → potato | 🔧 |
| Individual Yule Lad behaviours | ⏳ Planned |
| Jólakötturinn, the Yule Cat | ⏳ Planned |
| Config: in-game-day cycle vs. real dates | 🔧 |

## Requirements

- Minecraft 26.4.x
- NeoForge
- No other dependencies

## Building from source

```bash
git clone https://github.com/CoderForkle54/jolasveinar.git
cd jolasveinar
./gradlew build        # jar lands in build/libs/
./gradlew runClient    # dev client
./gradlew runServer    # dedicated-server test
```

Requires JDK 25 (match the version pinned in `gradle.properties`).

## Contributing

Issues and pull requests welcome — this is a solo jam entry, so the main branch
may move quickly. If you want to contribute during the jam window, ping me
first so we don't duplicate work.

## License

Code: [MIT](LICENSE).
Art, sound and lang files: © Sword_Sparks (CoderForkle54), all rights reserved
(unless you choose otherwise).

## Notes

This mod will not just be 26.4 neoforge ports beyond to other loaders are in the works.

## Acknowledgements

- Icelandic folklore belongs to Iceland; this mod borrows it with affection.
- Sources on the Yule Lads, Grýla and Jólakötturinn:
  - <link 1 — e.g. Visit Iceland / Icelandic Tourist Board>
  - <link 2>
