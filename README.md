# Boss Trophies

A NeoForge 1.21.1 mod, made for the Create: Mint & Machine modpack. Mod ID: `boss_trophies`.

- **Boss Trophies:** a boss drops a trophy of itself when a player helped kill it (hit it in the last five seconds, the rule the game uses for player-only loot). The trophy is the boss's head. It stands on the floor in sixteen directions like a skull, hangs on a wall, and can be worn: in the helmet slot, or in the hat slot when [Accessories](https://www.curseforge.com/minecraft/mc-mods/accessories) is installed (right-click puts it on). Worn, it takes the place of your own head, and a helmet under one in the hat slot isn't drawn. It keeps its boss when broken and picked up. The Ender Dragon has no death drops, so its trophy goes to the nearest player when it fades out (into their inventory, or at their feet). All trophies are in the Boss Trophies creative tab.
- **Boss bars:** boss edit files give any mob a boss bar like the Wither's, more health and a set experience drop, for bosses and mini-bosses that have none. The bar's title is the mob's own name, so resource packs that restyle boss bars by name (such as Enhanced Boss Bars) can match it.

## Which bosses drop a trophy

The entity type tag `#boss_trophies:drops_trophy`. Out of the box: the Wither, the Ender Dragon, the Elder Guardian and the Warden, and, when their mods are installed, L_Ender's Cataclysm's eight bosses, Bosses of Mass Destruction's four, Ars Nouveau's Wilden Chimera, Botania's Guardian of Gaia, The Undergarden's Forgotten Guardian, Friends & Foes' Wildfire, and Thaumaturge's Eldritch Warden and Eldritch Golem. The Twilight Forest's bosses are left out because they drop trophies of their own.

Add or remove bosses with a datapack (or `kubejs/data`), at `data/boss_trophies/tags/entity_type/drops_trophy.json`:

```json
{
  "values": [
    {"id": "somemod:big_boss", "required": false}
  ]
}
```

`"required": false` lets the tag load when that mod isn't installed. To replace the list instead of adding to it, put `"replace": true` beside `"values"`. A trophy whose boss is gone from the game (its mod removed) shows as a plain plate and says which boss it was in its tooltip.

## Head files

`assets/<namespace>/boss_trophies/heads/<entity>.json`, from a resource pack, `kubejs/assets` or another mod, says what the head of `<namespace>:<entity>` is. The mod has files for the bosses above and for Bosses'Rise's five. A boss without a file shows the part called `head` of its own model, or its whole model, small and still, if it has no such part. Every field is optional:

```json
{
  "layer": "somemod:big_boss#main",
  "parts": ["head", "jaw"],
  "hide": ["tail"],
  "texture": "somemod:textures/entity/big_boss.png",
  "glow": "somemod:textures/entity/big_boss_eyes.png",
  "size": 0.9
}
```

- `layer`: the model layer the parts are in, or `geckolib`: the GeckoLib model (`somemod:geo/big_boss.geo.json`). With neither, the parts are looked up in the model that the boss's renderer uses, by name.
- `parts` (default `["head"]`): the parts that make up the head, each with everything attached to it. `hide`: parts to leave out.
- `texture` (default: the renderer's), `glow`: a second texture that glows in the dark, `tint`: a color number the texture is multiplied with, `viewer_skin`: `true` uses the skin of whoever looks at it.
- `size` (default 0.6): the longest side of the head, in blocks. `rotation`: degrees around x, y and z; the head should look north. `offset`: moves it, in blocks.
- `worn` (default 1.2): how much bigger it is when worn, `worn_offset`: moves it there, `covers` (default `true`): whether the wearer's own head is left out. `icon` (default 1): how much bigger it is in its item icon.

The files are read again when resource packs reload (F3 + T).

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
