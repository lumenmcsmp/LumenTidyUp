# LumenTidyUp

![LumenTidyUp in game](docs/thumbnail.png)

Sort, fill stacks, restock and transfer for inventories and containers, with a **server-side fast path**, **item locks** and **Traveler's Backpack** and **LumenBackpacks** support. Fabric, Minecraft 26.3. Install it on the client and, for the fast path, on the server.

**Renamed from TidyUp** (0.4.0). The mod id is now `lumentidyup`; this jar replaces the old `tidyup` jar on client and server. Configs `tidyup-*.json` are copied once to `lumentidyup-*.json` on first start (the old files stay). The network channels changed, so old 0.3.x clients/servers do not talk to 0.4.0 (they stay inert). Saved screen-button positions are reset. The `/tidyup` command is unchanged.

**Report issues to:** https://github.com/lumenmcsmp/LumenTidyUp/issues

An independent, from-scratch alternative inspired by the feature set of ClientSort and ItemLocks. It shares no code with either.

**Recommends [LumenUI](https://github.com/lumenmcsmp/LumenUI)** (repo name still LeivurUI) (shared GUI library) on the client for the options and policy screens, tooltips and toasts. Without it LumenTidyUp still works with plain vanilla buttons and messages. The server does not need it. To build from source, put `lumenui-<version>+26.3.jar` and `lumenbackpacks-<version>+26.3.jar` in `libs/`.

## How it works
- **Server has LumenTidyUp:** one packet per operation. The server moves everything in one go, all-or-nothing: if item totals do not add up afterwards, the whole operation is rolled back.
- **Server without LumenTidyUp:** the client falls back to ordinary click packets, a few per tick (`packetsPerTick`). Slower, same result.
- **Client without LumenTidyUp:** `/tidyup sort|fill|restock|transfer` work on the menu you have open (no locks apply; a client that does have the mod keeps its locks). Operators get `/tidyup admin reload|show|enabled|cooldown`.

## Features
- **Sort** with the same orders as ClientSort: creative inventory order, quantity, A-Z, item id, plus **custom rules** (`item:`, `tag:`, `mod:`, first match wins) and "always first / always last" item lists
- **Fill stacks** (top up partial stacks), **Restock** (item types the container already has), **Transfer** (everything)
- **Items inside shulker boxes** (option *Use items inside shulkers*, off by default; works with Easy Shulker Boxes because it reads the vanilla container component; needs LumenTidyUp on the server):
  - **Sort**: before sorting, what a shulker holds comes out when the same item is loose among the slots being sorted. Items that do not fit stay in the shulker.
  - **Fill stacks / Restock / Transfer into a container**: your shulkers empty into the container when it already has that item loose, and your loose items go into a container shulker that already holds them (after topping up the container's own loose stacks). Shulkers already inside the container are not emptied by these moves, only by Sort.
  - *Skip full single-item shulkers* (on by default) leaves shulkers completely filled with one item alone. Stacked shulkers (more than one in a slot) are ignored. The click-packet fallback ignores these options.
  - *Fill/restock empties container shulkers* (off by default, 0.3.4): the one exception to "never emptied". Fill stacks / Restock to inventory also pull from the shulkers of the open container, only what fits.
  - Item totals are checked including the contents of every shulker, so the all-or-nothing rollback also protects what is inside them.
- **Hotbar is skipped by default** (never sorted, filled or used as a destination); the *Include hotbar* option turns it on
- Middle-click on a slot sorts that side; Shift / Ctrl / Alt pick the alternative sort orders
- Buttons next to the window, a key for every operation, per-menu **policies**: which operations show a button, work with keys only, or are off; slots to ignore; sort on open
- **Item locks**: hold the lock key (assign it in Controls) and left-click one of your slots to lock it. Locked slots cannot be clicked, shift-clicked, swapped, dropped or gathered by a double-click, even by other mods, unless you hold the bypass key. An empty locked slot is reserved: sorting never fills it. Locks are saved per world or server and sent with every operation, so the server respects them too
- Hold the lock key and click a container slot to make LumenTidyUp ignore it in that menu
- **Traveler's Backpack**: only storage slots are sorted; slots marked unsortable or reserved (memory) in the backpack settings are left alone; the backpack's own sort buttons are hidden while LumenTidyUp replaces them (option)
- **LumenBackpacks** (optional, 0.5.0+): inside the backpack window Sort / Fill / Restock / Transfer and their buttons and keys work on the backpack's WHOLE storage (27 to 108 slots, also the rows scrolled out of view, 0.5.2); the control row (scroll, look, wear, switch, ender chest) and the power and tool slots are never touched, and sorting never changes the scroll position. Item locks still apply. With the mod on the server (needs LumenTidyUp there too):
  - **Hotbar refill**: when the last item of a hotbar slot is used up (block placed, food eaten, tool broken) the slot is refilled from your backpacks (worn first), loose items before shulkers, then from the shulkers inside them. Dropping the item, swapping it to the off hand, or moving it with the inventory open does not count. Locked hotbar slots are skipped.
  - **Fill stacks / Restock in the plain inventory** (key or `/tidyup fill|restock`) pull from the backpacks the same way instead of doing nothing.
  - Server config `lumentidyup-server.json`: `backpackRefill` (automatic hotbar refill and the actions, default on), `backpackRefillShulkers` (also from shulkers inside backpacks, default on), `backpackRefillOnAction` (default on). `/tidyup admin backpackrefill <true|false>`. Without LumenBackpacks nothing changes.
- Server master list of menus where LumenTidyUp never acts (Create toolbox, Tom's terminals, backpack settings by default)

## Controls
| Key | Action |
| --- | --- |
| Middle click | Sort the side under the cursor |
| Lock key (hold) + click | Lock / unlock a slot |
| Bypass key (hold) | Use locked slots |
| Options key | Open the options |
| Sort, Fill stacks, Restock, Transfer | Actions with their own keys |

Keybinds are unbound by default (0.5.2, project rule: no Lumen mod binds a default key); assign them in Controls. Middle click works without any key.

## Config
- Client: `config/lumentidyup-client.json` (also the options screen: the Options key, once assigned, or Mod Menu). Shulkers (0.3.0): `useShulkers` (items go into shulkers that already hold them, never out), `sortInsideShulkers`, `shulkerExcludeUniform`. Sort puts shulkers last, grouped by content; the new button/op "inventory to shulkers" fills a container's shulkers (matching ones first, then empty). The request packet changed in 0.3.0, so client and server must both be 0.3.0.
- Button placement (0.3.1): `buttonCorner` `GRID` (default) puts the buttons in a grid at an open container's top-left; any other corner (with `buttonsHorizontal` or vertical) puts them in one strip there instead. The lock mark is a circle: `lockMarkColor` (`#RRGGBB`), `lockMarkOpacity` (0-100) and `lockMarkRadius` (1-8), all in the options screen under Locks. Middle click sorts anywhere inside the window (the container side if there is one). Backpacks get an extra sort button on the window's top edge, and button strips are kept on screen. `backpackButtonOffsetX/Y` shift the buttons only while a backpack is open (e.g. to clear its addon toggles).
- Server: `config/lumentidyup-server.json` (`enabled`, `cooldownTicks`, `blockedMenus`). A broken file is never overwritten on load; if a command or screen saves later, the broken one is first copied to `.broken`.
- Locks: `config/lumentidyup-locks.json`

## Building
`./gradlew build`; headless server test: `./gradlew runServerTest` (item conservation, locks, ordering, a 400-run fuzz with shulkers that checks every total including shulker contents, and the LumenBackpacks integration with the real mod loaded).

Not combined with ItemLocks: it locks slots too, so remove ItemLocks.

MIT licensed.
