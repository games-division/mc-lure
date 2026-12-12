# Lures: design

Status: **in development** (started 2026-12-12, split out of Animal Breeder).
Target: Fabric 26.3. Mod id `lures`, slug `lures` (free on Modrinth 2026-12-12), package `dev.lures`.
**Licence: MPL-2.0** for everything (code and art). All art original (the lure currently uses vanilla spruce textures).

## 1. Why a separate mod (owner, 2026-12-12)

"The Lure functionality should go into a separate mod to the breeder functionality. They work together but don't
really overlap... That will allow the lure mod to be appealing to more players if they want to focus on things like
attracting monsters." The name explains itself further in the mod description.

No dependency either way: the shared pieces (frames, the animal key table, the "walk to me" goal, the follow-parent
pause) are copied into each mod. With both installed they cooperate through ordinary mob movement.

## 2. The lure (decisions carried over from Animal Breeder's DESIGN.md §4b)

- **Calling**: periodically (every 30 s, so mobs don't swarm it) one matching mob, the **furthest** in reach, so animals
  can be pulled back from other paddocks; no headway for 20 s: skipped 5 min; on arrival it's let go and is a valid
  target again (being close, it won't be the furthest while others are in reach).
- **Post that stacks** like a fence post; the top is a **head block** just big enough (8 px) for a frame to hang flat on
  each side without overhanging; frames only on the head; stacking moves the head (and its frames) up.
- **Height picks the age**: 1 high = young, 2+ high = grown.
- **Frames pick what and how far**: 8 blocks per frame holding a group's item (a chunk across), **empty frames add 8 to
  every group**, max 32. A **lit redstone torch** on the head, or **redstone power into the base** (owner, 2026-12-12: "powered by redstone via a
  redstone line to its base"), doubles reach (64). Either one; they don't stack.
- **Hostile mobs by their drop**: gunpowder creeper; rotten flesh zombie / husk / drowned / zombie villager; arrow
  skeleton / stray / bogged (not bone: the wolf's key); string spider / cave spider; ender pearl enderman; blaze rod; magma cream; phantom
  membrane. Animal key items win (slime ball = frog, spider eye = armadillo). A mob with a target ignores the lure.
- No sneaking needed: lures have no storage, so a plain click stacks posts and fits frames.
- **Recipe** (owner, 2026-12-13; 0.1.7): a column, lead on top of two wooden fences, makes 2 (was shapeless; owner:
  "lazy... it should be vertical").

## 3. Open

- Own textures (currently vanilla spruce log / planks, birch / item-frame for frames).
- More mobs (slimes need a non-key item; witches, piglins...).
