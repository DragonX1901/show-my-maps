# SHOW MY MAPS

<div align="center">

**See what a filled map shows without putting it in your hand.**

</div>

Vanilla only draws a map's picture while you hold it. Everywhere else it is a blank roll of
parchment: in your inventory, in a chest, in an auction GUI, lying on the ground. This draws the
real thing instead.

---

## What it does

![Map art drawn as the item icon](https://cdn.modrinth.com/data/ANHah0JE/images/5d5a3f16db790d9ebe6bd8d8c3c61e7a80af3196.png)

- **Map icons** — the slot shows the art in place of the parchment sprite, so a page full of map
  art reads at a glance, with no hovering.
- **Joined map art** (26.x) — maps in touching slots (a 2×2 in a chest, a row in your inventory, a wall
  in an auction page) draw as one continuous picture instead of separate icons with parchment
  gaps. Turn it off with **Join adjacent maps**.
- **Tooltip preview** — hover a map anywhere a tooltip appears — inventory, chest, hopper,
  creative menu, a shop GUI — and the picture renders under the normal lines.
- **Maps you never carried** — a chest full of art reads as art, not as a row of identical
  parchment.
- **Dropped maps** spin as the art itself instead of a rolled parchment.
- **Shulker box tooltip** — hover a box and its contents appear as a slot grid, maps included,
  replacing vanilla's list of item names. Steps aside automatically if you have
  [Shulker Box Tooltip](https://modrinth.com/mod/shulkerboxtooltip) installed.
- **Map art optimisation** (26.x) — framed map art can be rebuilt at a lower resolution, or
  blanked past a set distance, so a wall of maps stops eating video memory. Off by default;
  pick a quality tier from Ultra down to Off in the settings.

More screenshots on [Modrinth](https://modrinth.com/mod/show-my-maps/gallery).

---

## Settings

Mod Menu opens the screen; the file is `config/show_my_maps.json`. Vanilla widgets only, so the
mod carries no config library. Sizes, and every feature, can be turned off.

---

## The one thing to understand

Map pixels live on the server, and the client is only ever *given* them. Vanilla gives them in
exactly two cases: the map is **in your own inventory**, or it hangs **in an item frame near
you**.

That is the whole list. A map in a chest, in an auction page, inside a shulker box or on the
ground is never sent to anybody, and no client mod can draw pixels it was never given — the
protocol has no way to ask for a map.

So the mod has a server half, and the answer to "why is this listing still blank" is always which
half is missing.

| Where you are | What previews |
| --- | --- |
| Singleplayer or LAN | everything — you are running both halves |
| A server running a server half | everything |
| A server whose maps are published (see below) | everything published |
| Any other server | maps you have carried or walked past in a frame, plus anything cached from those |

---

## Art sources: no server half at all

A server half is not the only place those pixels can come from. They are also sitting in the
server's own `world/data/map_*.dat`, and an owner who publishes that folder gives every player a
place to read them from — **without installing anything or restarting**.

Publishing is done by hand now: a world's `data/map_*.dat` files are converted to
`<id>.bin` plus a `manifest.json` and copied to any static host over HTTPS. (The
bundled exporter was dropped; see the project history for why.)
On the client, turn on **Fetch missing art** and put the address in **Art source**. It is set per
server, off by default, and only asked for maps that would otherwise draw blank. A folder is
enough; a template with `{id}` in it works too if your host wants a different layout. Three
shapes are read: the mod's own `.bin`, a bare 16384-byte colour array, and a 128×128 PNG.

Two things worth being straight about:

- **This is not verification.** Colours off a web host are a stranger's word for what a map looks
  like, so they are stored marked as a guess, and **Strict previews** refuses them outright. If
  the server later sends that map for real, the two are compared; a source that gets locked maps
  wrong three times is switched off and everything it sent is thrown away.
- **It makes your game talk to a host that is not the server.** Only point it at one you would
  visit yourself. HTTPS is required unless the address is your own machine, redirects are refused,
  and an address pointing into your private network is refused.

---

## The server half

**Fabric servers** take the same jar in `mods/`. Maps in an inventory get painted without being
held, and maps in an open container get sent.

**Paper, Spigot and their forks** cannot load a Fabric mod at all, which is most public servers.
Download the **Paper** file from the [Modrinth versions tab](https://modrinth.com/mod/show-my-maps/versions)
and drop it in `plugins/` instead — it sends map colours for maps in whatever inventory a player
has open, chests and auction pages included, plus shulker box contents and maps lying nearby. One
jar covers 1.20.1 through 26.4.1, on Java 17 and up. Keep the Fabric mod on your client.

It also covers the places maps hide that are not inventories at all: item frames and glow frames
(`nearby-displays`), armour stands and display entities, and a villager or wandering trader's
trade offers (`merchant-trades`), which are not in the merchant's inventory and so are invisible
to anything that only walks containers.

Owners decide who gets previews: everyone holds `showmymaps.see` unless you take it away, and
`disabled-worlds` turns whole worlds off by name. A player without it is never *sent* the
colours, so there is nothing on their client to reveal.

If previews stay blank after installing it, run **`/showmymaps`**. Installed-and-nothing-changed
has three causes that look identical in game, and the report says which one you have:

```
SHOW MY MAPS 1.1.1
  sweeps run:      23
  maps sent:       108
  unresolvable:    0
  players tracked: 1
  Maps are being sent. Anything still blank is the client: install the Fabric mod.
```

No sweeps means it is not running, so check the console. Sweeps with no maps sent means it is
looking and finding nothing, so check `showmymaps.see` and `disabled-worlds`. Maps sent and still
blank means the client half is missing or on a different version. A non-zero `unresolvable` count
means another plugin is showing maps the server holds no data for, which is the one case nothing
on either side can fix.

For the full picture set `debug: true`, which logs every individual send.

Either half announces itself and its version on joining, so the mod can tell "this server sends
nothing" apart from "this server is behind", and say which. Update both halves together.

---

## Map cache

Every map you receive is saved to disk per server, so art you have seen once keeps previewing
later — across relogs, dimension changes, and the other addresses the same network answers to.
It cannot conjure maps you have never been sent; only a server half or a published art source
can supply those.

---

## Requirements

The mod needs Fabric Loader and Fabric API, and is client side; a client-only install works, with
the limits above.

| Jar | Game versions |
| --- | --- |
| 1.20.1 | 1.20, 1.20.1 |
| 1.20.4 | 1.20.3, 1.20.4 |
| 1.20.6 | 1.20.5, 1.20.6 |
| 1.21.1 | 1.21, 1.21.1 |
| 1.21.3 | 1.21.2, 1.21.3 |
| 1.21.4 | 1.21.4 |
| 1.21.5 | 1.21.5 |
| 1.21.8 | 1.21.6 – 1.21.8 |
| 1.21.11 | 1.21.9 – 1.21.11 |
| 26.1.2 | 26.1 – 26.1.2 |
| 26.2 | 26.2 |
| 26.3 | 26.3 |
| 26.4.1 | 26.4, 26.4.1 |

The Paper plugin needs neither and goes on the server on its own.

Downloads on [Modrinth](https://modrinth.com/mod/show-my-maps).

## License

MIT, see [LICENSE](LICENSE).
