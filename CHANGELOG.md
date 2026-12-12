# Changelog

Lures for Minecraft 26.4 and 26.3 (Fabric). Requires Fabric Loader 0.20.1+, Fabric API and Java 25.

## 0.1.7 (2026-12-13)
- **New recipe**: the lead on top of two wooden fences, in a column, like a post. Still makes two.

## 0.1.6 (2026-12-12)
- **Redstone switches a lure on and off**: with no redstone attached a lure is always on, as before. Attach redstone (a redstone torch on the head, or a line, lever, button, plate, repeater... next to or under the base) and it only calls while it has a signal, reaching twice as far while on. Switched off, it lets go of the mob it was calling. Right-clicking shows when it's off.
- **Calls every 15 seconds** (was 30).
- Built for Minecraft 26.4 as well as 26.3.

## 0.1.5 (2026-12-12)
- Mentions of Animal Breeder now use its new name, Mob Breeder.

## 0.1.4 (2026-12-12)
- **Skeletons are called with arrows only**: a bone is the wolf's key item (and key items always mean their animal), so a bone never called skeletons. The bone entry is gone so the item list matches what lures do.

## 0.1.3 (2026-12-12)
- **Redstone into the base boosts a lure**: power the bottom post (a redstone line, lever, button...) and the lure's reach doubles, the same as a lit redstone torch on its head. Either one works; they don't stack.

## 0.1.2 (2026-12-12)
- **New icon**: a glowing lure ringing out, with a pig and a creeper looking up at it (512 px).

## 0.1.1 (2026-12-12)
- **Mod icon**: a lure on a patch of grass, sound waves ringing from its head, with a pig and a creeper stepping towards it, heads tilted up (cartoon pixel art, 512 px).

## 0.1.0 (2026-12-12)
- First version, split out of Animal Breeder (its lure, 0.6.0 to 0.8.0) so it can be used on its own.
- **Lure**: a post that stacks like a fence post, with a head block on top. One block high it calls young animals, two or more high it calls grown ones. Recipe: a lead and two wooden fences make two lure posts.
- **Frames on the head** pick what it calls and how far: right-click the head with an item frame, then put an item in. An animal's key item (wheat for cows, wool for sheep, bone for wolves...) or any food calls those animals; a mob's drop calls that mob (gunpowder: creepers, rotten flesh: zombies, arrow or bone: skeletons, string: spiders, ender pearl: endermen, blaze rod, magma cream, phantom membrane). Each frame with an item adds 8 blocks of reach for its group, and each empty frame adds 8 to every group, up to 32 blocks. A lit redstone torch on the head doubles it.
- Every 30 seconds it calls one mob, the furthest in reach, to walk to it; kinds take turns. A mob that can't get there is skipped for 5 minutes; one that arrives is let go. Mobs on leads, ridden, told to sit or after a target are left alone.
- Hitting a frame knocks it (item first, then frame) instead of breaking the lure. Right-click with an empty hand for its status.
- Works with Animal Breeder: lures draw animals through its one-way gates to its troughs.
