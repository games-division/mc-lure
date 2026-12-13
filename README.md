# Lures

Ring the dinner bell. A lure is a post that calls animals, or monsters, to it from across your land, one at a time: to round up a herd, pull animals back from another paddock, or bring mobs into your farm or trap.

Minecraft 26.4 (26.3 on the mc-26.3 branch) · Fabric · requires Fabric API · install on the server **and** every client.

---

## The lure

| Block | What it is | Recipe |
|---|---|---|
| **Lure** | A post that stacks like a fence post, with a head block on top. Frames hang on the head. | A lead on top of two wooden fences, in a column, makes **two** lure posts. |

![Lure recipe](https://raw.githubusercontent.com/games-division/mc-lure/main/docs/recipes/lure-fe9010ef.png)

Stack them in any column of the grid, lead at the top; any wooden fences work.

- **Stack posts** by clicking the top of a lure with another lure post. The **head** (a small block, just big enough for a frame on each side) always sits on the top post; stacking moves it, and its frames, up.
- **Height picks the age:**

| Height | Calls |
|---|---|
| 1 block | **Young** animals (and baby monsters) |
| 2 or more blocks | **Grown** animals and monsters |

---

## Frames: choosing what it calls and how far

**Right-click the head with an item frame** to hang a frame on that side (up to four, one per side). Then:

- **right-click the frame with an item** to put it in (it uses one);
- **right-click with an empty hand** to take the item back;
- **hit the frame** (left-click) to knock the item out, then the frame off;
- **sneak + right-click an empty frame** with an empty hand to take it off.

**What a framed item calls:**

1. an animal's **key item** calls **that animal** (table below);
2. a monster's **drop** calls **that monster** (table below);
3. **any other food** calls **the animals that breed on it** (carrots: pigs and rabbits).

Different items make separate groups; the groups **take turns**.

### Reach

| | Reach added |
|---|---|
| Each frame holding an item | **+8 blocks** for that item's group (half a chunk each way) |
| Each **empty** frame | **+8 blocks** for **every** group |
| Most it can reach | **32 blocks** (four frames) |
| **Redstone** | With no redstone attached, a lure is **always on**. Attach redstone and it becomes a switch: **on only while it has a signal**, and then it reaches **twice as far** (up to **64**). Redstone means a **redstone torch** on top of the head, or a **redstone line, lever, button, pressure plate, repeater, redstone block...** next to or under the base. Turn the signal off and the lure stops calling. |

Examples: wheat ×1 calls cows from 8 blocks; wheat ×2 from 16; wheat ×1 plus three empty frames from 32; the same with a lit redstone torch on top from 64. Put a lever by the base to switch a lure on and off: off, it calls nothing; on, it reaches twice as far.

---

## How it calls

- **Every 15 seconds** it calls **one** mob: **the furthest** one in reach that matches the group whose turn it is. That way it draws animals in from the edges (and out of other paddocks) instead of just keeping the closest ones crowded round.
- The called mob **walks to the lure**, through gates that let it pass.
- Once it **arrives** it's let go and free to wander. It can be called again later, but being close it won't be the furthest while others are in reach.
- A mob that makes **no headway for 20 seconds** (a wall, a gate that won't let it through) is **skipped for 5 minutes** and the next furthest is called straight away.
- Left alone: mobs on **leads**, being **ridden**, pets **told to sit**, and monsters that are **already after a target** (a lure won't call a creeper off you).
- **Right-click** the lure with an empty hand to see what it calls, how far, whether it's boosted or switched off, and what it's calling now.

---

## Animals: key items

| Animal | Key item | Also called by (foods it breeds on that aren't another animal's key) |
|---|---|---|
| Cow | Wheat | |
| Mooshroom | Red Mushroom | |
| Sheep | Any Wool | |
| Goat | Goat Horn | |
| Pig | Potato | Carrot, Beetroot |
| Rabbit | Dandelion | Carrot |
| Chicken | Wheat Seeds | Melon, Pumpkin or Beetroot Seeds, Pitcher Pod |
| Horse | Golden Carrot | Golden Apple, Enchanted Golden Apple |
| Donkey | Chest | Golden Apple, Enchanted Golden Apple |
| Llama (and trader llama) | Hay Bale | |
| Wolf | Bone | Any meat |
| Cat | Raw Cod | |
| Ocelot | Raw Salmon | |
| Camel | Cactus | |
| Sniffer | Torchflower Seeds | |
| Turtle | Seagrass | |
| Frog | Slime Ball | |
| Axolotl | Bucket of Tropical Fish | |
| Bee | Honeycomb | Any flower except dandelions |
| Fox | Sweet Berries | Glow Berries |
| Panda | Bamboo | |
| Strider | Warped Fungus | |
| Hoglin | Crimson Fungus | |
| Armadillo | Spider Eye | |
| Nautilus | Nautilus Shell | Tropical Fish, Pufferfish |

A key item always means **just its animal**, even if other animals eat it or a monster drops it: wheat calls only cows (not sheep or goats), raw cod only cats, slime balls only frogs, spider eyes only armadillos, bones only wolves. To call sheep, use wool.

## Monsters: their drop

| Item | Calls |
|---|---|
| Gunpowder | Creeper |
| Rotten Flesh | Zombie, Husk, Drowned, Zombie Villager |
| Arrow | Skeleton, Stray, Bogged |
| String | Spider, Cave Spider |
| Ender Pearl | Enderman |
| Blaze Rod | Blaze |
| Magma Cream | Magma Cube |
| Phantom Membrane | Phantom |

Hostile mobs still despawn as normal and still attack players they see; a lure is for drawing them somewhere, not taming them. Mob farm and trap builders: put the lure where you want them to end up.

---

## Better together

**Sorting Pipes**, **Mob Breeder** and **Lures** are made to work as one farm. Each stands on its own; together they run the whole job, from the field to the storage chest.

- **Lures + Mob Breeder**: lures call animals in from up to 64 blocks away and walk them through Mob Breeder's one-way gates to the troughs, so grown animals come back from the fields to the breeding pen by themselves. Both read the same key items from their frames.
- **Sorting Pipes + Mob Breeder**: troughs are containers, so pipes keep them fed. Run a line from your farm's storage and give the exit into each trough an Allow filter of that animal's food.
- **Lures + Sorting Pipes**: put a monster's drop in a lure's frame to pull that monster into your trap, catch the loot with a hopper, and pipe it off to sorted chests.

**A farm that runs itself**: lures bring the animals in, pipes fill the troughs, the troughs breed them, and the gates sort the young from the grown.

Licence: MPL-2.0.
