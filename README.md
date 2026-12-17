# Doom HP Tracker

Doom HP Tracker tracks Doom of Mokhaiotl's remaining HP, highlights a predicted killing blow and remembers the opening acid direction. It runs locally in RuneLite without another XP plugin.

Enable the plugin before entering the arena. It counts completed fights to select the starting HP for each delve. Leaving the arena, logging out or hopping worlds resets the count.

## Settings

| Setting | Default | Effect |
| --- | --- | --- |
| Show Remaining HP | Off | Shows boss bar HP during vulnerable phases, falling back to tracked HP. |
| Highlight Dead NPC | On | Outlines Doom's tiles when a hit appears lethal or tracked HP reaches zero. |
| Kill Highlight Color | Red | Sets the outline and fill color. |
| Tile Highlight Width | 2 px | Sets the outline width. |
| Fill Tile | Off | Adds a translucent fill. |
| Show Opening Acid Direction | On | From delve 3, remembers the first observed cardinal spray as N, E, S or W until the kill. |

The acid infobox uses world directions. It appears after a qualifying blood projectile or splash outside the boss footprint. Ambiguous diagonal targets and tiles underneath Doom are ignored.

## How estimates work

The boss bar supplies current and maximum HP while Doom is vulnerable. A valid reading overrides the local delve estimate. The plugin ignores shield HP and uses hitsplats when the boss bar is unavailable. While you target Doom, the plugin converts Hitpoints XP drops into estimated damage using the boss health bar's maximum HP or the delve table. A prediction can trigger the highlight before the hit lands. It expires after five ticks and never reduces the HP counter itself.

Joining mid-run, missed hitsplats, boosted XP, multiple simultaneous attacks or switching targets can cause inaccurate estimates. Attacks that award no Hitpoints XP cannot trigger an early highlight.

## Development

Use JDK 17 and Gradle 9.6.0. The plugin targets Java 11.

- Run `gradle test jar` to test and build against the latest RuneLite release.
- Run `gradle "-PruneLiteVersion=1.13.10" test jar` to reproduce the reviewed build.
- Run `gradle run` to launch the development client with other copies of this plugin disabled.

The tests cover HP progression, XP conversion, lethal predictions, healing and direction geometry. Live event ordering and infobox rendering require encounter testing.

## License

[BSD 2-Clause](LICENSE) by BallerOSRS.
