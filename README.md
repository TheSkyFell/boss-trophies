# Boss Trophies

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `boss_trophies`.

- **Boss Trophies:** a boss drops a trophy of itself when a player helped kill it (hit it in the last five seconds, the rule the game uses for player-only loot). The trophy is a small stand with a little model of the boss on it, drawn the way a mob spawner draws its mob, and it faces you when placed. It keeps its boss when broken and picked up (any pickaxe). The Ender Dragon has no death drops, so its trophy goes to the nearest player when it fades out (into their inventory, or at their feet). All trophies are in the Boss Trophies creative tab.
- **Boss bars:** boss edit files give any mob a boss bar like the Wither's, more health and a set experience drop, for bosses and mini-bosses that have none. The bar's title is the mob's own name, so resource packs that restyle boss bars by name (such as Enhanced Boss Bars) can match it.

## Which bosses drop a trophy

The entity type tag `#boss_trophies:drops_trophy`. Out of the box: the Wither, the Ender Dragon, the Elder Guardian and the Warden, and, when their mods are installed, L_Ender's Cataclysm's eight bosses, Bosses of Mass Destruction's four, Ars Nouveau's Wilden Chimera, Botania's Guardian of Gaia, The Undergarden's Forgotten Guardian, Friends & Foes' Wildfire, Integrated Aether's four Keepers, and Thaumaturge's Eldritch Warden and Eldritch Golem. The Twilight Forest's bosses are left out because they drop trophies of their own.

Add or remove bosses with a datapack (or `kubejs/data`), at `data/boss_trophies/tags/entity_type/drops_trophy.json`:

```json
{
  "values": [
    {"id": "somemod:big_boss", "required": false}
  ]
}
```

`"required": false` lets the tag load when that mod isn't installed. To replace the list instead of adding to it, put `"replace": true` beside `"values"`. A trophy whose boss is gone from the game (its mod removed) keeps its stand and says which boss it was in its tooltip.

## Boss edit files

`data/<namespace>/boss_trophies/boss_edits/<name>.json`, from any datapack, `kubejs/data` or another mod. Every field but the entity is optional:

```json
{
  "requires_mods": ["friendsandfoes"],
  "entity": "friendsandfoes:wildfire",
  "max_health": 250,
  "experience": 500,
  "boss_bar": {"color": "yellow", "overlay": "progress", "range": 64}
}
```

- `requires_mods`: the file is skipped unless all these mods are installed.
- `entity`, or `entities` with a list: the mobs it changes.
- `max_health`: the mob's new base max health (over 0, at most 1024). A hurt mob keeps the same share of its health.
- `experience`: the experience it drops when a player kills it.
- `boss_bar`: `color` (pink, blue, red, green, yellow, purple or white; default purple), `overlay` (progress, notched_6, notched_10, notched_12 or notched_20; default progress) and `range` in blocks (default 64, at most 256). Players within range see the bar. `"boss_bar": true` gives a purple bar with the defaults.

The files are read again on `/reload`. Mobs already in the world pick up a change when they're next loaded. A mob named in two files gets one of them; the log says which mobs have edits.

## License

MIT. See [LICENSE](LICENSE).
