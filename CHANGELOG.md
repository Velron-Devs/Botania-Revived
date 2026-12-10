# ⚡ Botania Revived — Changelog

## 🚀 [3.0.3-26.1.2] 10/12/2026 20:08

### Additions
- 21 new Coats of Arms for Latin American and Hispanic countries, each crafted from Iridescent Leaves in the colors of its flag.
- New runes: Rune of Light, Rune of Shadow and Rune of Storm, used by the Munchdew, Gourmaryllis, Thermalily and Wither Mana Rose recipes.
- New brews: Shadows (invisibility), Vigor (haste and speed) and Leaping (jump boost).
- New tools: Terrasteel Shears, and the Gaia Terra Blade, Gaia Shatterer, Gaia Terra Truncator and Gaia Terra Shears.
- New storage blocks: Rune Box, Flower Box and Petal Box. They keep their contents when broken.
- New Rune Pouch.
- Trapdoors, buttons and pressure plates for Livingwood, Dreamwood and Shimmerwood; Shimmerwood fence, fence gate, door, sign and hanging sign.
- The Ring of the Aesir now explains how to split it, in its tooltip, in JEI and in the Lexica.

### Fixes
-

### Changes
- The Munchdew, Gourmaryllis, Thermalily and Wither Mana Rose recipes now need the new runes.

### Lineas de codigo cambiadas


## 🚀 [3.0.2-26.1.2] 07/12/2026 15:53

### Additions
-

### Fixes
- Floating flowers are centered on their island again, both placed and in the inventory. ([#22](https://github.com/Velron-Devs/Botania-Revived/issues/22))

### Changes
-

### Lineas de codigo cambiadas
+4 −2

## 🚀 [3.0.1-26.1.2] 04/12/2026 17:38

### Additions
-

### Fixes
- Red String Dispenser: items can be inserted into the bound Dispenser again (hoppers and pipes did nothing before). ([#20](https://github.com/Velron-Devs/Botania-Revived/issues/20))

### Changes
-

### Lineas de codigo cambiadas
+2 −1

## 🚀 [3.0.0-26.1.2] 03/12/2026 14:22

### Additions
- New item tag `botania:mana_repairable`: any damaged item in it (for example a tool added with KubeJS) is repaired with mana from the player, one point of durability per tick for 120 mana, like the Manasteel gear.

### Fixes
- Mana Shears and Elementium Shears now work on grass, ferns, vines, leaves, cobwebs and the other plants that only drop with shears (they dropped nothing before). ([#18](https://github.com/Velron-Devs/Botania-Revived/issues/18)) ([#21](https://github.com/Velron-Devs/Botania-Revived/issues/21))

### Changes
-

### Lineas de codigo cambiadas
+3434 −159

## 🚀 [2.0.4-26.1.2] 19/11/2026 00:51

### Additions
-

### Fixes
- Fixed Floral Powder not working on Grass Blocks: Minecraft 26.1 trimmed the `#minecraft:dirt` tag to dirt, coarse dirt and rooted dirt, so grass, podzol, mycelium, moss and mud stopped counting as soil. Floral Powder and the Magic Sapling now accept all of them again. ([#15](https://github.com/Velron-Devs/Botania-Revived/issues/15))

### Changes
-

### Lineas de codigo cambiadas
+24 −3

## 🚀 [2.0.3-26.1.2] 19/11/2026 00:26

### Additions
-

### Fixes
-

### Changes
- Petal Apothecary: pipes, pumps and backpacks can now fill it with water or lava (fluid capability, for example Create's Mechanical Pump or Ultimate Transport System fluid cables). Fluid that arrives in small amounts is stored until it adds up to one bucket and then fills the apothecary, and the stored amount is saved with the block. It can be drained again as long as it holds no petals, so a pipe can't wipe a half-made recipe. Buckets keep working as before. ([#16](https://github.com/Velron-Devs/Botania-Revived/issues/16))

### Lineas de codigo cambiadas
+201 −1

## 🚀 [2.0.2-26.1.2] 12/11/2026 14:06

### Additions
-

### Fixes
-

### Changes
- Botania creative tab: the search field that was drawn in the green banner of the tab texture is gone, and the tab no longer has a search bar.
- Botania creative tab: the Spanish side tabs "Red de maná" and "Decoración" now use the same thick pixel font as the other tabs, with their accent (the font has no accented letters, so the accent is drawn as a small stroke over the letter).

### Lineas de codigo cambiadas
+133 −2

## 🚀 [2.0.1-26.1.2] 10/11/2026 14:54

### Additions
- New optional integrations: Ears (armor with Phantom Ink no longer hides the Ears traits and the Flugel Tiara hides the Ears wings), Inventory Sorter (the Flower Pouch is not sorted) and Omni Pots (Botania soils work in the Omni Pot and the Infused Grass speeds it up with mana from a nearby pool, as a stand-in until Botany Pots is available).

### Fixes
- Fixed the Ponder scenes of the generating and functional flowers, the Mana Spreader tiers and the Mana Lenses showing only the base platform: Ponder discarded every block placed above the floor because the scene structures only contained the floor layer. Those scenes now show their blocks. With the Ponder bundled in Create: Adapted, the scene texts now follow the game language instead of always showing English.

### Changes
- Botania's own shaders are back: the Mana Pool water, the Pylons, the Terrestrial Agglomeration Plate and Mana Enchanter runes, the halos (Flugel Tiara, Babylon, Luminizer), the Gaia Guardian grain and deformation, its boss bar and the corrupted particles. If one of them fails to compile it falls back to the vanilla look and writes one line in the log.
- The Garden of Glass sky (planets, aurora, daily rainbow, colored stars) and the Magic Skies module sky (stars, planets and rainbow, also in the End) are back, together with the Starfield Creator block effect.
- The Lexica Botania is drawn as a 3D book in first person again, the Gaia Head shows your skin (or the skin of the mob you are watching from) as a block, as an item and worn, and a renamed Tiny Potato uses its named model.
- Create integration: fixed the Mana Motor item model failing to load with Create: Adapted. Create: Adapted needs the official Create jar in the `create_original` folder of the game directory.
- Masterful Botany 1.0.1 for 26.1.2 is the version the AlfSteel Spreader is tested against.
- Still not ported to 26.1.2: Ars Nouveau, Spectrum, Botany Pots, Quark and the Magic Skies sky in the Nether and in dimensions without sky.

### Lineas de codigo cambiadas
+4252 −72

## 🚀 [2.0.0-26.1.2] 10/11/2026 01:09

### Additions
- New Mana Spreader tiers: the Elementium Spreader and the Terrasteel Spreader sit between the Elven and the Gaia Spreader (Elementium: 320 mana per burst, 2400 capacity; Terrasteel: 480 per burst, 4000 capacity). With Masterful Botany installed there is also the AlfSteel Spreader, made from a Gaia Spreader, 2 Alfsteel Ingots and a Dragonstone: it moves mana 4 times faster than the Gaia Spreader (`integrations.masterful_botany.alfsteel_spreader_speed_multiplier`, 4.0 by default). It does not exist without Masterful Botany.
- New Ring of the Aesir: craft a Ring of Thor, a Ring of Odin and a Ring of Loki together (same owner, or all unbound) to get one relic that gives the effects of the three at once. Tossing it with Shift pressed splits it back into the three rings.
- New balance options in `botania-common.toml`, all on by default with new values (set them back to turn them off): Fabulous Mana Pool capacity (100,000,000), mana sparks moving mana in batches, cheaper and smaller-range Orechid and Orechid Ignem (the Ignem now works in any dimension), a slower and more expensive Marimorphosis, the Entropinnyum accepting extra mana, a Gaia Guardian damage cap of 10,000 and a reduced update frequency for Hopperhock and redstone checks of flowers. Runic Altar recipes can set `return_runes` to false to consume the runes.

### Fixes
-

### Changes
- Create integration (only with Create: Adapted for Minecraft 26.1.2 installed): the new Mana Motor produces rotation from mana. Its speed is set with the value panel, it only spends mana while the network uses its stress, and it stops when it runs out. Speed, stress and mana cost are configurable under `integrations.create.mana_motor`. Create: Adapted needs the official Create jar in the `create_original` folder of the game directory.
- Thaumaturge integration (only with Thaumaturge installed): an aura node within 8 blocks makes generating and functional flowers, mana spreaders, mana sparks, the Botanical Brewery, the Runic Altar, the Mana Enchanter and the Elven Gateway work 20 times faster. The multiplier, the range and each of the affected blocks can be changed or turned off under `integrations.thaumaturge.node_boost`.
- Sophisticated Backpacks and Storage: new Petal Apothecary Upgrade (automates the Petal Apothecary, using a bucket of water per craft) and new Remote Terrestrial Agglomeration Plate Upgrade (works as a Terrestrial Agglomeration Plate and needs a Mana Spark in its own slot). The Runic Altar Upgrade now needs a Wand of the Forest in its own slot and the Elven Gateway Upgrade needs two Natura Pylons in its own slots. The recipes of the Mana Pile, Botanical Brewery and Runic Altar upgrades changed. A creative Mana Tablet now fills the Mana Pile of a backpack or chest. The Mana Pile base capacity is now 1,000,000 and old configs that still had 500,000 are updated once.
- The Asgardandelion is no longer made in the Terrestrial Agglomeration Plate: it is crafted in the Extreme Crafting Table of Re-Avaritia (and in a grid of Mechanical Crafters when Create is installed) with Infinity Ingots, an Infinity Catalyst, Neutronium Ingots and Neutronium Nuggets laid out like the flower.
- All settings now live in `botania-common.toml`: the Sophisticated, Create, Masterful Botany and Thaumaturge options are sections of it (`integrations.*`). The old `botania-sophisticated-common.toml` file is no longer read; copy any changed values into the new sections.
- Every item with a mana bar now shows its mana as a number (for example 10/1000000) above the bar, inside the tooltip.
- Ponder: every generating and functional flower, every Mana Spreader tier, every Mana Lens, the Mana Motor and the AlfSteel Spreader have their own scene that explains what they do and shows them working. With Create installed, Ponder comes from Create itself.
- Lexicon: new Modules category with the Sophisticated, Asgard, Creative, Exploration, Magic Skies and Thaumaturge entries, and new pages for the new Mana Spreaders and the Ring of the Aesir. The Asgardandelion entry is no longer locked behind the Elven Lexicon.

### Lineas de codigo cambiadas
+13669 −490

## 🚀 [1.0.7-26.1.2] 09/11/2026 00:32

### Additions
-

### Fixes
- Fixed the mana spreader and everything that depends on mana bursts (the Runic Altar and the Terrestrial Agglomeration Plate among them): the bursts got stuck inside the spreader because of a change in how projectiles move.

### Changes
- Port of Botania Revived to Minecraft 26.1.2 and NeoForge 26.1.2 (Java 25).
- Mana Pile Upgrade for Sophisticated Backpacks, Storage and chests: a Load/Unload mode button (Unload charges your Botania items from the pile when a Mana Support Upgrade is in the same backpack, wherever the backpack is carried), automatic mana infusion with its own input, output and optional catalyst slots (it refills the input from the storage and puts the results back in it; recipes without a catalyst work with the catalyst slot empty), a base capacity of 1,000,000 like a Mana Pool, and a tall mana bar in the right column of the window that reserves its own columns and no longer overlaps the Tank.
- The Runic Altar, Elven Gateway and Botanical Brewery upgrades now craft automatically from the storage and put the results back in it. Their recipes now use a Glimmering Livingwood Log on top and an Elven Gateway Core at the bottom of the middle column.
- The Mana Pile Upgrade shows up as a workstation of Mana Infusion in JEI and REI, and the "+" button transfers an infusion recipe to its input and catalyst slots.
- Fractal creative sub tabs, Curios 15, Sodium, KubeJS 8, JEI, REI, Reliable Recipe Viewer (replaces EMI), Jade, WTHIT and Create Ponder (only when Create is installed) are supported again. Ponder has one scene per flower and shows the flower you pick.
- Thaumaturge 1.1.0: revealing helmets and the new Botanurgist's Inkwell, a scribing tool that refills with mana. Re-Avaritia: the Asgardandelion and the creative items can be made in its Extreme Crafting Table.
- Not ported yet: Spectrum, Botany Pots, Ars Nouveau and Inventory Sorter (no 26.1 versions), the custom shaders (Gaia Guardian grain, halo, pylons, pool water, starfield) and the Garden of Glass and Magic Skies skies.

### Lineas de codigo cambiadas
+32958 −34883

## 🚀 [1.0.6-26.1.2] 05/11/2026 21:02

### Additions
-

### Fixes
- Fixed the look of the Botania Barrel and Chest tiers (Manasteel, Elementium, Terrasteel, Gaia and Alfsteel): items and placed blocks now always carry an explicit wood type (also when obtained with `/give`, crafting or loot) instead of rendering with a stray pink body, the tier upgrade keeps the wood, paint and materials of the original, and the names of the barrels and chests no longer show broken text. The creative tab and the JEI/REI lists now show every variant (all wood types and the flat top barrel) of each tier like Sophisticated Storage does for its own tiers, instead of a single entry.

### Changes
- Botania backpacks, barrels and chests (Manasteel, Elementium, Terrasteel, Gaia and Alfsteel) now open a wide inventory screen with 18 slot columns instead of 12, so they need far fewer rows and much less scrolling (695 slots take 39 rows instead of 58); the upgrade tabs stay on the left, the search and sort buttons on top, the scroll bar on the right and your inventory is centered below. It is purely visual and only active when Sophisticated Core is installed; other storages keep the normal screen. The panel backgrounds are based on Sophisticated ATM Tiers by GrafKakashi (MIT).

### Lineas de codigo cambiadas
+390 −40

## 🚀 [1.0.5-26.1.2] 02/11/2026 12:46

### Additions
-

### Fixes
- Fixed the recipe ids of the JEI categories showing as `Unknown` after running `/reload` (issue #11).

### Changes
-

### Lineas de codigo cambiadas
+11 −8047

## 🚀 [1.0.4-26.1.2] 30/10/2026 21:41

### Additions
- New Rune of Deception (`botania:rune_deception`). It is made in the Runic Altar from a Rune of Spring, a Rune of Water, Pixie Dust, a Dreamwood Twig and a Block of Mana Diamond for 20000 mana, has its own Lexicon page, counts as a rune for catalysts and advancements, and is registered like any other rune (KubeJS and `RegisterRunes` keep working).
- New optional module `sophisticated` (`modules.sophisticated`, on by default; it only loads when Sophisticated Core and Sophisticated Backpacks or Sophisticated Storage are installed, otherwise it does nothing): four Botania Stack Upgrades (Manasteel x1M, Elementium x2M, Terrasteel x3M and Gaia x12B, crafted in a chain from an Upgrade Base; the limit of a slot is still capped at 2,147,483,647 items, so the Mana Pile Upgrade reaches its maximum capacity with any of them), the Mana Pile Upgrade, which stores mana in a backpack or storage (capacity grows with Stack Upgrades; it fills from Mana Tablets and Mirrors kept inside, in its own slot or carried in your inventory, and from Mana Spreaders and Sparks when the backpack, barrel or chest is placed as a block; it shows a vertical mana bar, has its own tab and can be switched off with the slot button), and the Mana Support Upgrade (also switchable), which lets the Botania items you carry spend the mana of the Mana Pile Upgrades of your backpacks. Capacity, absorption rate and switches are in `botania-sophisticated-common.toml`.

### Fixes
- Fixed tooltips of rings, relics and other items showing literal `&6`, `&7`, `&b` color codes in the Spanish and Dutch translations.

### Changes
- The Wither Mana Rose Runic Altar recipe now takes one of each ingredient: Unactivated Wither Mana Rose, Mana Diamond, Mana Pearl, Mana Powder, Loonium, Daybloom Motif, Rune of Pride, Rune of Deception, Rune of Fire and Rune of Water, and its mana cost was lowered from 100000 to 20000 so it crafts much faster.
- The Creative Crafting module id is now `creative` (config key `modules.creative`, recipes under `botania:creative/`) instead of `cre`, and it no longer adds its own creative tab, since the objects it covers are regular Botania items already listed in the Botania tab.
- The `sophisticated` module also adds four Botania Backpack tiers that continue the Sophisticated Backpacks chain after the Netherite Backpack: Manasteel (280 slots, 8 upgrade slots), Elementium (380/9), Terrasteel (480/10) and Gaia (595/10), each crafted from the previous backpack with four ingots (Gaia Ingots for the last one), keeping its contents, upgrades and colors, fire resistant, wearable on the back slot, and with slot counts and an on/off switch (`backpacks.enabled`) in the config.
- The `sophisticated` module also adds four Botania Barrel tiers and four Botania Chest tiers for Sophisticated Storage that continue its chain after the Netherite ones: Manasteel (280 slots, 6 upgrade slots), Elementium (380/7), Terrasteel (480/8) and Gaia (595/10). Each is upgraded in the crafting grid with eight ingots around the previous barrel or chest (double chests with the previous double chest and two ingots), keeps its contents, paint and upgrades, Terrasteel and Gaia are fire and blast resistant, and slots can be changed or the whole feature switched off in `botania-sophisticated-common.toml` (`storage` section). Four Tier Upgrade items (Netherite to Manasteel, Manasteel to Elementium, Elementium to Terrasteel and Terrasteel to Gaia, each crafted from eight ingots around a lever) upgrade a barrel or chest already placed in the world with a right click, keeping its contents, upgrades, paint, name and orientation (a double chest uses two items and both halves are upgraded). They only exist when Sophisticated Storage is installed. Storages with many slots (up to 695) use the scrollable inventory screen of Sophisticated Core, and a small client fix caps its height so the background draws correctly on tall screens.
- The `sophisticated` module also integrates with two optional mods. With Sophisticated ATM Tiers installed the chain starts from its Unobtainium backpack, barrel and chest instead of the Netherite ones (the Netherite to Manasteel Tier Upgrade item accepts both), and with Masterful Botany installed a fifth tier, Alfsteel (695 inventory slots, 10 upgrade slots, a practically infinite Alfsteel Stack Upgrade and a Gaia to Alfsteel Tier Upgrade item), continues the chain after Gaia.
- The `sophisticated` module also adds three crafting upgrades that run Botania recipes inside a backpack or storage, each with its own tab and slots and powered by the Mana Pile Upgrade of the same storage: the Runic Altar Upgrade (up to 16 ingredients plus a Livingrock, returns the runes, mana cost of the recipe), the Elven Portal Upgrade (trades the items in its slots automatically, 500 mana per trade) and the Botanical Brewery Upgrade (a vial, flask, incense stick or blood pendant plus up to 6 reagents). They wait while the storage has no Mana Pile Upgrade, lacks mana or has no room for the result. Switches, rates and costs are in `botania-sophisticated-common.toml` (`runic_altar`, `elven_portal`, `brewery`). With JEI or REI, the + button of the Runic Altar, Elven Trade and Brewery recipes works while one of these upgrades is installed in the open backpack or storage: it moves the ingredients from your inventory and the storage into the upgrade slots (hold Shift to fill the Elven Portal Upgrade with as many trades as you have), highlighting the missing ones.
- The Botania creative tab now has side sections that split its items by purpose (Generating, Functional, Mana Network, Gear, Accessories, Ingredients, Brewing, Decoration and Misc, plus one section for each active module with content: Botania Extras, Asgard and Sophisticated). The search bar still looks through all of them and items that other mods or KubeJS add to the Botania tab appear in Misc. The Asgard and Botania Extras modules no longer register their own creative tabs, and the selected section is client-only and is not remembered between sessions. The sections come from the Fractal library (MIT), bundled inside the mod.

### Lineas de codigo cambiadas
+1 −1

## 🚀 [1.0.3-26.1.2] 22/10/2026 22:35

### Additions
-

### Fixes
-

### Changes
- JEI categories now expose the id of every Botania recipe (runic altar, petal apothecary, mana infusion, elven trade, brewery, pure daisy, terrestrial agglomeration, Orechid, Orechid Ignem and Marimorphosis). This fixes the `No registry name for recipe` warning of Just Enough Recipe Sharing, recipe bookmarks and mods that decorate Botania recipe categories.

### Lineas de codigo cambiadas
+84 −1

## 🚀 [1.0.2-26.1.2] 12/10/2026 06:38

### Additions
- New Helms of Revealing (manasteel, elementium and terrasteel) when Thaumaturge is installed.
- New modules: Exploration, Creative Crafting and Asgard, and the Skybox module (disabled by default).

### Fixes
- Fixed a crash on startup caused by Botania reading its client config before it was loaded (issue #6).

### Changes
- Compatibility with Spectrum: its black lotus items work in mana pools.
- The Ponder integration accepts Ponder 1.0.82 or newer.
- Loonium drops dungeon loot directly by default, with the mob mode still available in the config.

### Lineas de codigo cambiadas
+2960 −63

## 🚀 [1.0.1-26.1.2] 04/10/2026 00:00

### Additions
-

### Fixes
-

### Changes
- Version bump and Ponder dependency range fix.

### Lineas de codigo cambiadas
-

## 🚀 [1.0.0-26.1.2] 04/10/2026 03:17
04/10/2026 03:20
04/10/2026 03:22
04/10/2026 03:23
04/10/2026 03:26
04/10/2026 19:48
05/10/2026 16:31
05/10/2026 16:32
12/10/2026 06:38
22/10/2026 22:35
30/10/2026 21:15
30/10/2026 21:41
02/11/2026 12:46
05/11/2026 21:02
09/11/2026 00:32
10/11/2026 01:09
10/11/2026 14:54
12/11/2026 14:06
19/11/2026 00:26
19/11/2026 00:51

### Additions
-

### Fixes
-

### Changes
- First release: Botania ported to Minecraft 1.21.1 / NeoForge.

### Lineas de codigo cambiadas
-
