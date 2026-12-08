# Changelog

## 0.5.4
- LumenBackpacks 0.4.2 size cap (1,000,000 bytes per backpack): Transfer / Fill / Restock / To shulkers can no longer grow a backpack past it, shulkers inside it included. What does not fit stays where it was. Sorting and moving things within the backpack still works, also on a backpack already over the cap.
- Fix: To shulkers (and Sort with shulkers on) could put a backpack, or a bundle carrying one, inside a shulker.
- Built against LumenBackpacks 0.4.2.

## 0.5.3
- Fix (item duplication): sorting the container side of a villager / wandering trader window moved the trade preview into the second payment slot, giving the item without paying. The trade output slot is now never part of any operation.
- Fix: a request with a side (scope) outside 0-3 is refused. Requests from a player who is already disconnecting are refused.
- `/tidyup sort|fill|restock|transfer` now respect the locks reported by a client that has the mod.
- Config: invalid or null values in `lumentidyup-client.json` / `lumentidyup-server.json` (a mistyped enum, `"blockedMenus": null`) fall back to defaults instead of breaking keys, screens or every operation. A file that cannot be read is copied to `<name>.broken` before anything saves over it (client, server and locks files).
- A LumenBackpacks version that does not match the API now switches the integration off with a warning instead of throwing.
- Tests: the server test warms up before timing the sort (best of 7), and the fuzz loops report how many runs really happened, which removes the intermittent "sort too slow" / "fuzz barely exercised: 0" failures.
- Same network protocol as 0.5.2: client and server can be updated separately.

## 0.5.2
- LumenBackpacks 0.4.0 (sizes 27/54/81/108 with scrolling): Sort / Fill / Restock / Transfer in the backpack window now act on the whole container, including the rows scrolled out of view, not only the 5 visible rows. The control row (scroll up/down, indicator, look, wear, switch, ender chest) and the power and tool slots are never touched; the scroll position does not change, and the full window state is resent after each operation. Ignored slots still apply to the rows shown.
- Keybinds are now unbound by default; assign them in Controls. The options, lock and bypass keys used to default to N, C and B. Existing saved bindings in options.txt are kept.
- `recommends` lumenbackpacks >= 0.4.0; built against 0.4.0.
- Tests: new server tests with a 108-slot backpack scrolled to rows 7, 3 and 0 (sort leaves everything compacted and ordered, per-item totals identical, control row and power/tool unchanged; transfers in and out reach hidden rows). Mutation check: with the old filter (visible slots only) these tests fail.

## 0.5.1
- Fix for LumenBackpacks 0.3.0 (its window is now a vanilla chest window with a control row): the slot filter used the old 54-slot layout and would have counted the control row (fillers, power and tool slots) as storage. It now uses the window's real storage size, so Sort / Fill / Restock / Transfer never touch the control row.
- Built against LumenBackpacks 0.3.0; tests also check the control row stays unchanged.

## 0.5.0
- LumenBackpacks support (optional; every reference sits behind `isModLoaded("lumenbackpacks")`, without the mod nothing changes). In the backpack window Sort / Fill / Restock / Transfer, buttons and keys act on the storage slots only: the power and tool slots are excluded by slot type. Item locks and ignored slots still apply. The backpack window gets the same top sort button and button offsets as Traveler's Backpack windows.
- Hotbar refill (server): when the last item of a hotbar slot is used up it is refilled from the player's backpacks (loose items first, then the shulkers inside them) through the LumenBackpacks container API. Not triggered by dropping, swapping to the off hand, stacks that vanish at once, or while a menu is open; locked slots are skipped (new packet `locks_v2`, the client reports its locks on join and on every change).
- Fill stacks / Restock from the plain inventory (also `/tidyup fill|restock`) pull from the backpacks the same way.
- New server options `backpackRefill`, `backpackRefillShulkers`, `backpackRefillOnAction` (all default on) and `/tidyup admin backpackrefill`. The existing `request_v2` packet is unchanged, so 0.4.0 clients still work with this server.
- Tests: unit tests for the slot exclusion and the refill logic; `runServerTest` now loads the real LumenBackpacks (sort/transfer/locks in its window, refill actions, hotbar auto refill). The unload fuzz now reports how many runs were refused.
- Traveler's Backpack compat unchanged.

## 0.4.0
- Renamed from TidyUp to LumenTidyUp. Mod id `tidyup` -> `lumentidyup`, jar `lumentidyup-<ver>+26.3.jar`, Java package `dev.leivur.tidyup` -> `dev.lumenmc.tidyup`, lang keys, assets and mixin config renamed. Remove the old `tidyup` jar when installing.
- Network channel ids moved to the `lumentidyup` namespace: 0.3.x clients/servers are inert against 0.4.0, so update both sides together.
- Configs `config/tidyup-client|server|locks.json` are copied once to `config/lumentidyup-*.json` on first start; the old files are left in place.
- Uses LumenUI (renamed from LeivurUI) >= 0.3.0 as the optional client library. Saved positions of the screen buttons are reset (their ids are now `lumentidyup:*`).
- Traveler's Backpack compat unchanged. The `/tidyup` command keeps its name.

## 0.3.7
- Locked slots now show a padlock icon (dark outline, body in the configured colour) instead of the small coloured circle. Slots of containers and backpacks that TidyUp ignores show the same padlock in blue instead of a blue square. The size option picks a small (1-4) or large (5+) padlock. Client-only, compatible with 0.3.5 servers.

## 0.3.6
- Fix: the lock marks were drawn over item previews (e.g. the shulker contents of Easy Shulker Boxes). They are now drawn before the carried item and the tooltip. Client-only, compatible with 0.3.5 servers.

## 0.3.5
- Network channel ids now end in `_v2`. Clients on an older jar no longer share a channel with the server, so the mod stays inactive for them instead of causing a decode error. Client and server must both be 0.3.5.

## 0.3.4
- New opt-in option "Fill/restock empties container shulkers" (off by default): Fill stacks and Restock to inventory also take items out of the shulkers in the open container, only what fits and with the same rules as loose stacks (fill = top up partial stacks, restock = types you already carry). Boxes never move; "skip full single-item shulkers" applies. The request packet gained a flag, so client and server must both be 0.3.4. Everything else still never empties a shulker

## 0.1.6
- Fix: hold C + left-click did not lock slots (it checked the left-arrow key instead of the left mouse button, so the click just picked up the item). Client-only

## 0.1.5
- Fix: the keybinding category showed the raw key `key.category.tidyup.main` in Controls; the lang key was misnamed (`key.categories...`). Client-only, compatible with 0.1.4 servers

## 0.1.4
- New option "Use items inside shulkers": stack fill, restock and transfer into a container also empty your shulkers (and the container's) into it when it already holds that item loose, and put your loose items into a container shulker that already holds them. Works with EasyShulkerBoxes (vanilla container component)
- New option to leave shulkers completely filled with one item alone
- Needs TidyUp 0.1.4 on both client and server (the request packet gained two flags); the client click fallback ignores these options

## 0.1.3
- Buttons now sit at the bottom-right of the window by default (inventory, chests, backpack)
- New options: button corner (4 choices) and X/Y offset, next to the existing horizontal toggle

## 0.1.1
- Sort buttons can be moved, hidden or reset with LeivurUI 0.2.0 (needs LeivurUI >= 0.2.0 on the client)
- Hotbar is skipped by default; "Include hotbar" turns it on
- Mod icon and contact data in fabric.mod.json

## 0.1.0
- First version: server-side sort, fill stacks, restock and transfer with rollback, client click fallback
- Item locks (per world/server) with bypass key, enforced at the lowest click level
- Custom sort rules, per-menu policies, ignored slots, sort on open
- LeivurUI options, policy and rule screens (optional)
- Traveler's Backpack support: unsortable and reserved slots respected, own sort buttons hidden
