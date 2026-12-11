# Cider Core

<a href='https://neoforged.net/'><img alt="neoforge" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg"></a>

Spiced Cider is a 1.21.1 NeoForge modpack currently in development. This project is the core mod for that modpack.
However, dependencies have been kept to a minimum to allow it to be used elsewhere.

## Core Mod Features

Everything marked *(off by default)* is opt-in. Nearly everything else is on by default and can be switched off.

**Anvil-Free Item Renaming**

Combine a named name tag with any item in the crafting grid to rename it.

**Gravestones**

Carry a Gravestone (crafted from cobblestone and a bone) and your items and experience go into a grave where you die.
Right-click it to get everything back in its original slot. Graves wear down over time and with later deaths. Adapted
from Pneumono's Gravestones.

**Unbreakable "Broken" Items** *(off by default)*

Tools and elytra become **Broken** instead of being destroyed when they run out of durability. Broken items can't be
used and mine at hand speed until repaired.

**Grindstone Sharpening** *(off by default)*

Using a sword, axe, pickaxe, shovel or hoe on a grindstone sharpens it once for 20% more max durability. A separate
option stops the grindstone combining damaged tools *(off by default)*, and holding Shift over gear lists its repair
materials *(off by default)*.

**Tidal Prismarite** *(off by default)*

Modest Mining's Prismarite tools mine at full speed while underwater, and deal 2 extra damage when the
wielder or target is wet. Its armor gives extra air instead of magic resistance, and the helmet lets you see clearly
underwater.

**Placeable Sluice Grates** *(off by default)*

Spelunkery's Sluice Grate can be placed as a block with its own inventory. Flowing water, spring water or lava running
over it slowly sifts out finds, and it catches and sifts loose blocks floating past, like a channel sluice.

**Meteor Wand**

A one-use wand that calls down a meteor where you point it. Holding it shows where it will land. The impact leaves a
crater with Meteorite (from Modest Mining, if installed) at its center.

**Musket**

A flintlock gun that you load by holding use, then fire with another use. Lead Balls hit hard, Silver Balls do 50% more
damage to undead, and Rubber Balls do no damage but knock the target back. It takes Power, Punch, Flame and Infinity, and can't be loaded or fired underwater.

**Less Deadly Bed & Respawn Anchors** *(off by default)*

Both show a message instead of exploding outside the dimensions they work in.

**End Crystal Changes** *(off by default)*

Placeable on any block and end crystals heal any nearby entities.

**Wolves in Armor** *(off by default)*

Tamed wolves can wear any horse armor. Recommended to remove regular wolf armor with this tweak.

**Unified Pet Armor** *(off by default)*

Horse armor works like wolf armor: it absorbs hits, loses durability, and is repaired with its material.

**Pets Avoid Creepers** *(off by default)*

Tamed animals run from nearby creepers instead of getting caught in the blast. Cats, sitting pets and ridden mounts
stay put.

**Monsters Avoid Pale Gardens** *(off by default)*

Hostile mobs path around pale gardens, stop chasing players who shelter inside, and walk back out if they end up in one. Creakings, bosses and spawner mobs are unaffected.

**Ranged Spiders** *(off by default)*

Spiders shoot temporary cobwebs at range then switch to melee once their target is trapped in a web. Adapted from
Dungeons Mobs/Raspberry Core.

**Skeleton/Stray Nerf** *(off by default)*

Reduced to 12 max health instead of 20.

**Skeletons Use Crude Bows** *(off by default)*

Skeletons spawn with a Crude Bow instead of a Bow, keeping their usual range.

**Slimes Spawn in the Dark** *(off by default)*

Slimes only spawn naturally where hostile mobs could.

**Weaker Skeleton Arrows** *(off by default)*

Arrows shot by skeletons deal 70% damage.

**Waterloggable Redstone**

Repeaters and comparators can be placed underwater. With the relevant mod installed, this extends to Caverns &
Chasms' Refractor/Resistor, Quark's Redstone Randomizer, and Create's diodes.

**Quasi-Connectivity Removal** *(off by default)*

Removes quasi-connectivity from pistons, dispensers, and droppers.

**Void Water**

Fluids at the bottom of the world have fading trails. Ported from Void Water. Looks great in the Aether!

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/void_water.png" alt="Lava and water trailing into the void below the world" width="640">

**Wind** *(off by default)*

- Server-side wind: its direction and strength shifts and it builds before rain and in storms. It's stronger high up and
  weaker in the Nether.
- Outdoors, particles drift with the wind and specks of grass, dust, sand and snow blow off the ground. Sheltered spots
  have no wind.
- Pushes clouds, Chimes, Particle Rain, Particular leaves, Create Windmills (visually), and Reliable Gliders.
- `/wind` shows the wind, and `/wind strength|direction|gust|reset` changes it.
- Grass, plants and leaves sway in the wind (also under snow), light catches grass tips in gusts, and grass varies
  gently in shade. Players, mobs, explosions and sweep attacks push plants aside. Works with Sodium.
- Hanging lanterns and their chains swing, banners lift and flutter, and faint streaks of moving air drift by
  outdoors. Nothing sways under water.

**Dynamic Cloud Cover**

Overworld weather cycles between clear, mostly clear, partly cloudy and cloudy skies, with clouds building up ahead of
rain. `mostly_clear`, `partly_cloudy`, and `cloudy` are added to `/weather`. Intended to be used with Cirrus and
Better Cloud Shadows.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/cloud_cover.png" alt="Partly cloudy skies" width="640">

**Frosted Leaves** *(off by default)*

Leaves gradually turn white where it's snowing and turn green again after the snow stops. Leaves are listed in the
`spicedcider:whitens_in_snowfall` block tag.

**Nether Atmosphere**

Heat haze, mist, and a warm ambient tint in the Nether. Inspired by Jaden's Nether Expansion.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/nether_atmosphere.png" alt="Nether wastes with warm haze" width="640">

**Water Depth Fog** *(off by default)*

Looking into water from above, deep water fades into a dark murk tinted by the water's colour while the shallows
stay clear enough to see the bottom. Requires Sodium.

**Water Caustics**

Sunlight shining into water casts shifting ripples of light across the bottom, brightest at midday in shallow water.
Requires Sodium.

**Usable Nether Maps**

Maps in dimensions with a ceiling show terrain below the roof instead of bedrock.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/nether_map.png" alt="A filled map in the Nether showing terrain under the roof" width="640">

**Exploration**

- Map in a Bottle: opens into an explorer map to a random Overworld structure, and can be fished up in the ocean
  with Tide
- The Pathfinder, a hooded trader (summon only) who trades Cartographer's Quills to structures and biomes for plants,
  with new map trades every day (requires Quark and Supplementaries)
- Cartographer's Quills search a whole structure family and pick the nearest one
- Field Guide Notes loot function: fills a page with a random entry the player hasn't unlocked
- Ocean monuments have a few loot chests
- Collectable pages of the End Poem are added to dungeon and archaeology loot

**Balloons**

Sixteen dyeable balloons that tie to players, mobs, boats, and fences. A few slow your fall and enough of them lift you
(or your boat) into the air.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/balloons.png" alt="Balloons tied to fence posts" width="640">

**Pocket Jukebox**

A dyeable item that holds up to 20 music discs and plays them to its holder, shuffling to the next disc. Ported from
the official Bedrock edition addon.

**Grappling Hooks**

Adds a Grappling Hook and a Sticky Grappling Hook. Attach one to a Tide fishing rod to grapple instead of fish.
Requires Tide. Ported from Raspberry Core/There's Always A Bigger Fish.

**Item Drawers**

An Item Drawer holds up to 80 stacks of one item and shows the item, its count and how full it is on its front.
Right-click to put the held stack in (double-click for every matching item in your inventory), left-click to take one
out (sneak for a stack). Lock it to its item with a Supplementaries Key. It keeps its contents when broken, and works
with hoppers, chutes and comparators. An Item Drawer Distributor sends items into every drawer connected to it.
Based on Raspberry Flavoured's take on Storage Drawers.

**Fish Trap**

Place it underwater with bait and it slowly catches fish from that biome. More surrounding water means more catches,
and better bait brings in more fish at once. Uses Tide's fish when Tide is installed. Adapted from There's Always A
Bigger Fish, with the model and textures from Fisherman's Trap.

**Golems**

- Straw Golems: build one with a hay bale and a carved pumpkin, and it harvests nearby crops into a container. Adapted
  from Straw Golem Updated
- Sputters: a barrel and a carved pumpkin make an archer golem. Ported from Nock Enough Arrows

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/golems.png" alt="A Straw Golem and a Sputter beside a wheat field" width="640">

**Sporals** *(off by default)*

Flowering plant mobs that spawn in lush caves, swamps and jungles. They flee from players and follow other monsters,
giving them speed and strength. Ported from Adapted Mobs.

**Wraiths and Wildfires** *(off by default)*

Wraiths haunt Soul Sand Valleys, teleporting around their target and hurling soul fireballs (3D with Amendments).
Wildfires guard Nether fortresses: shielded blaze lords that shoot fireballs, slam the ground and summon blazes. Ported
from cassiancc's Dungeons Mobs.

**Hides & Tanning**

Animals that drop leather drop Hide instead, as do wolves, goats and bears. Stretch a Hide on the two-block-tall
Tanning Rack, rub in Tree Bark, and after a couple of minutes it cures into Leather. Rabbits and foxes drop Small Hide,
which combines into a Hide. With My Nether's Delight, Hoglin Hide also fits on the rack and cures into 3 Leather, and
with Quark, Hides can be bonded into storage blocks.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/tanning_rack.png" alt="A row of Tanning Racks with hides at each stage of curing" width="640">

**Molten Metals**

Molten fluids and buckets for copper, tin, lead, gold, silver, bronze, rose gold, iron, cast iron, steel,
netherite, necromium, prismarite and valkyrium (each one only when the mod that adds the metal is installed). With
Create, metals are melted in a heated basin, cast back into ingots, and mixed into alloys. Placed molten metal glows,
burns anything that touches it, and hardens into its storage block when it meets water.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/molten_metals.png" alt="A channel filled with every molten metal, with their buckets in the hotbar" width="640">

**No Tree Punching** *(off by default)*

Logs need an axe to drop, stripping a log drops Farmer's Delight Tree Bark (which can be put back on a stripped log),
and moss needs a hoe. Separately, leaves drop sticks more commonly and two flint make a single-use Fire Striker.

**Worms & Geodes**

Emptying a composter can pop out worms, and wormy dirt generates underground. Deposit ores generate underground and
drop geodes, which also turn up in dungeon and Nether chests. With Tide, worms work as bait and geodes can be fished up.

**Rich Gravel**

Rich gravel generates in gravel patches and drops several flint.

**Smelting Netherite Tools** *(off by default)*

Netherite pickaxes, shovels, axes, hoes and hammers drop the smelted form of what they mine. Ores, raw metals, logs and
crops are left alone, and Silk Touch turns it off.

**Spring Pools**

With Spelunkery, small, shallow pools of spring water form on mountainsides, rimmed with gravel and moss and lined in
places with Thermal Calcite.

**Geysers**

Thermal Calcite steams under water and gives Comfort to anything bathing above it. Smoldering Basalt smokes and
forms patches on the Abyss floor and in basalt deltas. Either one erupts now and then with magma beneath it, or
nonstop with lava beneath, launching whatever is above: Thermal Calcite as a water geyser, Smoldering Basalt as a
pillar of fire that sets things alight, or a plume of black smoke under water that blinds.

**Dead Trees & Branches**

With Upgrade Aquatic, a few bare dead trees with branches jutting from their trunks stand in deserts. Branches can
be placed on the side of any log and break into sticks unless mined with Silk Touch.

**Fruit Trees**

Bountiful Fares style cacao, pear, and avocado trees whose flowering leaves grow cacao pods and hanging fruit. Pears
come from No Man's Land and avocados from Cultural Delights.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/fruit_trees.png" alt="Avocado, cacao and pear trees" width="640">

**Pale Gardens**

Pale pumpkins, pale roses, and pale bushes grow in pale gardens. Shears carve pale pumpkins which can be worn (with its
own overlay) or used to build golems, and snow golems keep the pale head. Pale jack o'lanterns come in every torch
variant. Tall flowers, pale plants and cactus flowers fit in flower pots.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/pale_gardens.png" alt="Pale pumpkins, jack o'lanterns, roses and bushes under gloomwood trees" width="640">

**Sulfur Fire**

Fire lit on sulfur burns blue. Sulfur torches, lanterns, campfires and jack o'lanterns give off a dimmer light;
standing in sulfur fire, or eating food cooked on a sulfur campfire, causes nausea. With the mods that add them, there
are also sulfur sconces, candle holders, braziers, candles, skull candles, large jack o'lantern slices and dwarf spruce
torches.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/sulfur_fire.png" alt="Sulfur fire, torches and a sulfur campfire at dusk" width="640">

**Ocean Depths**

Algae, algal sand and gravel, chromarine and achromarine, budding prismarine, deepsilt, hydrothermal vents, tubeworms
and brambles.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/ocean_depths.png" alt="Tubeworms in the Abyss" width="640">

**Food**

Margherita, Mushroom, Meat Lover's and Veggie Pizzas you place and eat by the slice; jams and marmalades; Seafood
Chowder, Truffle Risotto, Cherry Clafoutis, White Strawberry Tart, Cloud Meringue and four sandwiches. With Modest
Meals, foods can be sorted into data-driven tiers that set how much and how fast they heal (`food_tiers.json`,
optionally scaled by how many food ingredients go into each item), dynamic meals can be turned off, and overeating
can be blocked *(off by default)*.

**Hand Lanterns**

A shuttered cast iron lantern that casts a beam of light wherever you look. Requires LambDynamicLights.

**Building Blocks**

Missing stairs, slabs and walls for vanilla materials (concrete, dripstone, netherrack, quartz bricks and more),
glowstone bricks, cast iron and tallow blocks, plus extra variants for other mods' blocks when they're installed.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/building_blocks.png" alt="A selection of the added building blocks" width="640">

**Leaded Glass**

Over thirty leaded glass windows in plain, coloured and multicoloured patterns, plus a few picture windows. Matching
windows placed next to each other join into one larger window. They're made with lead. Ported from Medieval Glass.

**Industrial Decorations** *(requires Create for platforms and shipping containers)*

Platforms, platform stairs and railings in iron, copper, tin, bronze, steel and cast iron; Shipping Containers in
all sixteen colours that work like Create Item Vaults; and twenty hazard and arrow Decals cut from iron sheets. Ported
from Create Deco.

**In-World Dyeing**

Use a dye on a placed colored block to recolor it.

**Settings Screen Rework** *(off by default)*

Replaces the vanilla Options screen with a single screen with a sidebar and search. Settings from supported mods
(Sodium, Controlify, Better Biome Blend, LambDynamicLights, Mini Music Tweaks, Cirrus, No Man's Land) appear on their
matching pages. Inspired by BTA.

<img src="https://raw.githubusercontent.com/evanbones/Spiced-Cider/main/mod/images/settings_screen.png" alt="The Settings screen's Video page" width="640">

**Classic Loading Screens** *(off by default)*

Brings back the old progress screens for loading worlds, saving, and changing dimensions.

**Random World Naming**

New worlds get an auto-generated name, with a reroll button if Modern World Creation is present. Ported from Naming
Unconvention.

**Custom Player Death Sound** *(off by default)*

Plays the piano motif from C418 - Death when you die.

**Unmineable Block Sparks**

Hitting a block that requires a stronger tool spawns spark particles, plays hit sounds, and displays a warning
message. Ported from Valcon (thanks, Ivqry!).

**Small Tweaks**

- Torchflowers give off light
- Sign hitboxes match their model and rotation
- Ghast fireballs no longer destroy blocks *(off by default)*
- Hammers can't mine blocks, so they don't replace a pickaxe *(off by default)*
- Azaleas can't be bonemealed into trees *(off by default)*
- Players step up full blocks without jumping, with a Step Up toggle in place of Auto-Jump and a sprint-only toggle *(
  off by default)*
- The camera glides up steps and slabs instead of snapping, mounts included, with a Video setting
- Zombies sometimes carry a torch *(off by default)*
- Drowned throw their own trident and have to fetch it before throwing again *(off by default)*
- Brown mushrooms and mushroom colonies don't give off light *(off by default)*
- Piglins spawn with Piglin Broadswords and Battleaxes instead of golden weapons *(off by default)*
- Igloos have no basement *(off by default)*
- Mineshafts have a ladder shaft up to the surface, through a hillside tunnel or under a wooden headframe *(off by default)*
- Splash and lingering potions have a short cooldown *(off by default)*
- Advancement chat messages are only shown to the player who earned them *(off by default)*
- Cocoa pods can only come from cacao trees *(off by default)*
- Anvil screen without the rename field *(off by default)*
- Gameplay tips instead of chat while sleeping *(off by default)*
- Recipe book button moved beside the crafting grid *(off by default)*
- Drag the inventory player model to turn it *(off by default)*
- Arrows stay stuck in players and mobs until pulled out: your own from the inventory player model, a tamed animal's by
  right-clicking it; they drop when the mob dies and can break on a bad pull *(off by default)*
- Potions and water bottles used in recipes leave a glass bottle *(off by default)*
- Naturally spawned cats don't despawn *(off by default)*
- Mobs never drop the weapons and armor they spawned with, only items they picked up *(off by default)*
- Ghasts spawn more often in Soul Sand Valleys *(off by default)*
- Your own potion particles are hidden in first person *(off by default)*
- No armor bar on the HUD *(off by default)*
- Smithing template tooltips without the "Applies to" lines *(off by default)*
- Every horse, donkey and mule has the same configurable speed and jump strength for its kind *(off by default)*
- Configurable bundle capacity
- Mobs can sit on Quark stools like Create seats, including as Stock Ticker keepers *(off by default)*
- Sitting with Personality doubles Modest Meals stamina recovery *(off by default)*
- Comfort effect: slow healing, twice as fast while sitting or in bed. Soups and stews can grant it, scaled by
  nutrition, and so can sleeping through the night, and it can replace Farmer's Delight's retired Comfort on foods *(off
  by default)*. Spelunkery spring water can give Comfort instead of Regeneration *(off by default)*
- Invigorated effect: Modest Meals stamina refills twice as fast
- Food can stop restoring Modest Meals stamina directly *(off by default)*, and Farmer's Delight Nourishment can be
  shortened
- Ingredients can keep their full healing inside Modest Meals meals *(off by default)*
- The second layer of Modest Meals stamina icons can be teal with Overflowing Bars *(off by default)*
- Immersive Overlays panels on the right move to make room for a Map Atlases minimap *(off by default)*
- Plum Cider and Hoary Cider, bottled Cultural Delights-style drinks (with Bountiful Fares and Cultural Delights)
- Personality's crawl can be switched off, leaving crawling to another mod *(off by default)*
- Get Over It only climbs ledges taller than a jump, and only while jump is held or was just pressed *(off by default)*;
  climbs can cost Modest Meals stamina *(off by default)*, and a Ledge Climbing control setting turns climbing off
- Food doesn't list or give effects removed by Reliable Remover
- Optional custom window title, and taskbar icon on Windows
- Render Scale video setting: renders the world above or below the window's resolution
- First launch screen offering Quality and Fast graphics presets *(off by default)*
- A chime and message when equipment drops below 10% durability
- Empty air bubbles and the bubble pop sound from newer versions
- Turtle shells give 30 extra air bubbles instead of Water Breathing *(off by default)*. Ported from EquipMisc
- Valkyrium tools and weapons deal 2 extra damage while sprinting *(off by default)*
- Polyscrap in an anvil copies trophy items like trim templates and music discs (`spicedcider:polyscrap_duplicable`)
- Glass bottles milk cows, goats and yaks into Milk Bottles
- Scroll over a quiver to pick its arrow

**Pack Tools**

- Data-driven tool durability, mining speed and armor value overrides (`config/spicedcider/tool_stats.json`)
- Resource packs listed in `config/spicedcider/resource_pack_downloads.json` are downloaded from Modrinth on launch when
  missing or outdated
- Spawn control tags (`deny_spawn`, `deny_natural_spawn`, `restricted_spawns`) and a `spawn_equipment` data map
- Structures tagged `spicedcider:disabled` never generate
- Editable log filtering (`better_log4j_config.xml`)

**Performance Optimizations**

- Recipe book tracking disabled
- `/locate`, structure locating, and map biome previews run across several threads
- Blockstate model lookups cached during model loading
- Folder resource packs and data packs are indexed, so lookups for missing files are skipped
- Repeated climate samples reused during worldgen
- Memory leak fixes for a number of mods that held onto the old world after leaving it

## Configuration

Settings live in `config/spicedcider-startup.toml`, `spicedcider-common.toml` and `spicedcider-client.toml`, and in
an in-game config screen when [YACL](https://modrinth.com/mod/yacl) is installed. Options for optional mods only show
up in the screen when that mod is installed.

## Installation

Spiced Cider has no required dependencies. [YACL](https://modrinth.com/mod/yacl) is recommended for the in-game config
screen.

### Optional Dependencies

Spiced Cider runs fine without any of these: each one only unlocks the specific fix/feature listed below when present.

| Mod                                                                                                                                        | Feature added when installed                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
|--------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| [Adapted Mobs](https://modrinth.com/mod/H5xbZtYP)                                                                                          | Leapers deal less explosion damage *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| [Alloyed](https://modrinth.com/mod/create-alloyed)                                                                                         | The Steel Fishing Rod becomes a Tide rod                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| [Amendments](https://modrinth.com/mod/amendments)                                                                                          | Hanging blocks swing in the wind                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| [Architect's Palette](https://modrinth.com/mod/architects-palette)                                                                         | Adds Twisted signs, hanging signs and boats; brightens Cage Lanterns *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| Better Cloud Shadows                                                                                                                       | Cloud shadows follow cloud cover and the wind                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| [Big Water](https://modrinth.com/mod/big-water)                                                                                            | Voxy LoD water uses Big Water's textures                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| [Bountiful Fares](https://modrinth.com/mod/bountiful-fares)                                                                                | Adds a Lavender Tea Mug and fruit crates                                                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| [Caverns & Chasms](https://modrinth.com/mod/caverns-and-chasms)                                                                            | Uses C&C's tin spark particles for unmineable block sparks; adds waterlogging to Refractors/Resistors; disables building C&C copper golems *(off by default)*; with Jade, wearing a monocle shows Jade tooltips like a spyglass *(off by default)*                                                                                                                                                                                                                                                                                  |
| [Cirrus](https://modrinth.com/mod/cirrus)                                                                                                  | Clouds follow cloud cover and drift with the wind; options in the settings screen                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| [Clutter No More](https://modrinth.com/mod/clutter-no-more)                                                                                | Adds a radial wheel for switching block shapes *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| [Comfortable Campfires](https://modrinth.com/mod/comfortable-campfires)                                                                    | Campfire effect scans skip unloaded chunks                                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| [Controlify](https://modrinth.com/mod/controlify)                                                                                          | Controller settings and bindings in the settings screen                                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| [Create](https://modrinth.com/mod/create)                                                                                                  | Melting, casting and alloying molten metals; stir a Basin with a Manual Labour ladle to mix or brew potions by hand (a Mechanical Mixer brews too), use dyed or labelled items on a water Basin to wash them; dyes colour a water Basin, then dip dyeable items to dye them or bottle it as Amendments Dye Bottles *(off by default, needs Moonlight)*; Pointed Dripstone and Crying Obsidian drip into Basins, and water dripping into a heated Basin leaves salt; campfires heat Basins *(off by default)*; soul fire haunting; EMI shows haunting under a soul campfire and hides fan-only recipes *(off by default)*; hides Create's item descriptions *(off by default)* |
| [Cultural Delights](https://modrinth.com/mod/cultural-delights)                                                                            | Bountiful Fares/NML ciders, wines and meads cause Intoxication *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| [Dimensional Tears](https://modrinth.com/mod/dimensional-tears)                                                                            | Fish in Dimensional Tears with an Adamantite hook or rod (with Tide); respawn anchors drop the crying obsidian tooltip line                                                                                                                                                                                                                                                                                                                                                                                                         |
| [Easy Anvils](https://modrinth.com/mod/easy-anvils)                                                                                        | Anvil repairs and renames cost no experience *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Embers & Icicles + [Neapolitan](https://modrinth.com/mod/neapolitan)                                                                       | Neapolitan Ice Cubes replace Ice Balls                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| [EMI](https://modrinth.com/mod/emi)                                                                                                        | Recipe categories for anvil smithing, trim styling, basin stirring, basin brewing, basin dyeing *(with the option)* and chiseling; tapping, sluicing, bartering, sniffing, archaeology and structure loot categories *(off by default)*; hides the smithing table category *(off by default)*                                                                                                                                                                                                                                                                         |
| [Entity Model Features](https://modrinth.com/mod/entity-model-features)                                                                    | Tiny Takeover Backport babies use vanilla baby models                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| [Environmental](https://modrinth.com/mod/environmental)                                                                                    | Restores the old wisteria tree leaves *(off by default)*; pinecones on trees *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| F3 Backport                                                                                                                                | Adds a Distant Terrain line to the debug screen                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| [Farmer's Delight](https://modrinth.com/mod/farmers-delight)                                                                               | With Infernal Expansion, adds a Luminous Fungus Colony                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| [Iceberg](https://modrinth.com/mod/iceberg)                                                                                                | Fixes upside-down item lighting in tooltips                                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| [Incremental Mining](https://modrinth.com/mod/incremental-mining)                                                                          | Uses vanilla break times *(off by default)*; no swings on blocks that need a stronger tool                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| [Infernal Expansion](https://modrinth.com/mod/infernal-expansion-redux)                                                                    | Adds Polished Glowstone stairs, slabs and walls; Luminous Boats, chest, furnace and large boats (with Boatload)                                                                                                                                                                                                                                                                                                                                                                                                                     |
| Item Interactions (bundled with [Easy Shulker Boxes](https://modrinth.com/mod/easy-shulker-boxes))                                         | Pocket Jukeboxes get bundle-style tooltips and inventory interaction                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| [LambDynamicLights](https://modrinth.com/mod/lambdynamiclights)                                                                            | Dynamic lights option in the settings screen; Hand Lanterns cast a beam of light                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| [Map Atlases](https://modrinth.com/mod/map-atlases)                                                                                        | The minimap HUD uses the vanilla map background                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| [Mini Music Tweaks](https://modrinth.com/mod/mini-music-tweaks)                                                                            | Music settings in the settings screen; Pocket Jukebox works with music fading                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| [Modern World Creation](https://modrinth.com/mod/modern-world-creation)                                                                    | Adds a reroll button next to the world name field                                                                                                                                                                                                                                                                                                                                                                                                                                                                                   |
| [ModernFix](https://modrinth.com/mod/modernfix)                                                                                            | NeoContinuity works with lazy model baking (saves startup time)                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |
| [Modest Mining](https://modrinth.com/mod/modest-mining)                                                                                    | Shell blocks use NML seashell sounds; EMI recipe filling leaves the forge fuel slot alone; optional minimum forge time                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| [Modulation](https://modrinth.com/mod/modulation)                                                                                          | Distant fog blends into Modulation's sky (with Voxy)                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| [My Nether's Delight](https://modrinth.com/mod/my-nethers-delight)                                                                         | Rich Soil spreads My Nether's Delight colonies; Hoglin Hide cures into 3 Leather on the Tanning Rack                                                                                                                                                                                                                                                                                                                                                                                                                                |
| [Neapolitan](https://modrinth.com/mod/neapolitan)                                                                                          | Banana trees replace Neapolitan's banana plants in worldgen                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| [No Man's Land](https://modrinth.com/mod/no-mans-land)                                                                                     | Mournful and Cheerful Clay Statues, offered to the Friend Moon to bring rain or clear skies; taps pour resin and maple syrup into Basins; a radial carving wheel for the chisel *(off by default)*; empty witch stew pots leave a Basin *(off by default)*; options in the settings screen                                                                                                                                                                                                                                          |
| [Offgrid](https://modrinth.com/mod/offgrid)                                                                                                | Crucibles, beds and pet beds can sit on slabs and other lower surfaces, and sleepers lie at the bed's height                                                                                                                                                                                                                                                                                                                                                                                                                        |
| [Personality](https://modrinth.com/mod/personality)                                                                                        | Personality's falling snow layers step aside for Snow! Real Magic's snow gravity                                                                                                                                                                                                                                                                                                                                                                                                                                                    |
| [Piglin Proliferation](https://modrinth.com/mod/piglin-proliferation)                                                                      | Fire rings no longer absorb potions *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| [Platform](https://modrinth.com/mod/platform)                                                                                              | Reliable Recipes rules apply to Platform's generated recipes                                                                                                                                                                                                                                                                                                                                                                                                                                                                        |
| Ponder (bundled with [Create](https://modrinth.com/mod/create))                                                                            | Ponder scenes for Spiced Cider's blocks, golems, and mechanics; each scene has its own toggle                                                                                                                                                                                                                                                                                                                                                                                                                                                                      |
| [Quark](https://modrinth.com/mod/quark)                                                                                                    | Adds Bonded Hide (and Bonded Hoglin Hide with My Nether's Delight); adds waterlogging to the Redstone Randomizer; fixes jitter when showing how many of an item you have; hides Quark's recipe viewer hints *(off by default)*; prismarine chests in ocean ruins *(off by default)*                                                                                                                                                                                                                                                 |
| [Raised](https://modrinth.com/mod/raised)                                                                                                  | Small performance fix for HUD offset lookups (caching)                                                                                                                                                                                                                                                                                                                                                                                                                                                                              |
| [Reconnectible Chains](https://modrinth.com/mod/reconnectible-chains)                                                                      | Lead knots look and behave like vanilla's; hung lanterns, banners and buntings sway in the wind; hung lights get Polytone colours *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                |
| [Reliable Advancements](https://modrinth.com/mod/reliable-advancements)                                                                    | White advancement descriptions; no connector lines to root advancements                                                                                                                                                                                                                                                                                                                                                                                                                                                             |
| [Reliable Backpacks](https://modrinth.com/mod/reliable-backpacks)                                                                          | A worn backpack adds its slots to the inventory screen *(off by default)*; backpacks hold any item *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                               |
| [Reliable EMI](https://modrinth.com/mod/reliable-emi)                                                                                      | Creative tabs sit on the right edge when the tab panel is on the right *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                           |
| [Voxy](https://modrinth.com/mod/voxy) (Roxy)                                                                                               | Fog over LoD terrain, background LoD generation (`/lodgen`)                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| [Simple Voice Chat](https://modrinth.com/mod/simple-voice-chat)                                                                            | Hides the voice chat HUD in singleplayer *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                                         |
| [Slime Time](https://modrinth.com/mod/slime-time)                                                                                          | Disables merging slimeballs by clicking them together *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                            |
| [Snow! Real Magic!](https://modrinth.com/mod/snow-real-magic)                                                                              | Snowy plants sway in the wind                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| [Snowy Spirit](https://modrinth.com/mod/snowy-spirit)                                                                                      | Gingerbread cookies keep one shape in recipe viewers                                                                                                                                                                                                                                                                                                                                                                                                                                                                                |
| [Sodium](https://modrinth.com/mod/sodium)                                                                                                  | Fixes Smooth Lighting flicker near moving dynamic light sources; fixes translucent items with Continuity; options in the settings screen                                                                                                                                                                                                                                                                                                                                                                                            |
| [Spelunkery](https://modrinth.com/mod/spelunkery)                                                                                          | Stops Spelunkery's bundled datapack from overriding worldgen features; reworks the tuning fork (note copying, geode pings, golem control with C&C); EMI shows rough diamonds and emeralds polished on the regular grindstone; half of mineshaft cave spider spawners spawn Dust Bunnies *(off by default)*; spring water can act like water: it waterlogs, hardens lava and turns into water where it meets it *(off by default)* |
| [Supplementaries](https://modrinth.com/mod/supplementaries)                                                                                | Wind vanes point with the wind and give a redstone signal for its strength; soap washes off armor trims; structure maps skip disabled structures; skeleton quivers and random arrow loot skip removed potions |
| [Tide](https://modrinth.com/mod/tide)                                                                                                      | Adds Grappling Hooks, nine extra hooks, an Adamantite Fishing Rod and Grub, Minnow and Firefly baits; perfect catches grant Lure; worms are bait; geodes and Maps in a Bottle can be fished up; classic two-tone fish spawn eggs *(off by default)*; lava fishing falls back to lava junk instead of water junk |
| [Tiny Takeover Backport](https://modrinth.com/mod/F4TmfqsY)                                                                                | Sniffers dig up golden dandelions; golden dandelions give off golden specks; growing babies follow players holding one *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                           |
| [Vanilla Backport](https://modrinth.com/mod/vanillabackport)                                                                               | Reworks Sulfur Caves *(off by default)*; Thermal Calcite in sulfur pool rims; potent sulfur works under spring water; eyeblossoms open in dim light and creaking blocks glow *(off by default)*; no copper chest from building copper golems *(off by default)*; pale oak saplings grow gloomwood *(off by default)*; nicer leashes; creaking buff *(off by default)*; creaking eye particles under pale hanging moss in the dark; other players can show as their heads on the locator bar *(off by default)*                                                                                                   |
| [Vanity](https://modrinth.com/mod/vanity-core)                                                                                             | Armor and tool trims are applied at the styling table                                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| [Vista](https://modrinth.com/mod/vista)                                                                                                    | Performance fixes for Vista's mirror/TV reflections (configurable)                                                                                                                                                                                                                                                                                                                                                                                                                                                                  |
| [YUNG's Better Mineshafts](https://modrinth.com/mod/yungs-better-mineshafts)                                                               | Some spawners spawn Dust Bunnies (with Spelunkery) *(off by default)*                                                                                                                                                                                                                                                                                                                                                                                                                                                               |
| [AllTheLeaks](https://modrinth.com/mod/alltheleaks), AmbientSounds, Biolith, Exposure, Picture Mode, Presence Footsteps, Simple Voice Chat | Fixes memory leaks that kept the old world loaded after leaving                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |

## Modifying the Core Mod

If you need to compile against a specific mod's API, add a compile-only dependency to `mod/build.gradle`:

```groovy
compileOnly "maven.modrinth:create:${create_version}"
```

## License

[![Asset license (Unlicensed)](https://img.shields.io/badge/assets%20license-All%20Rights%20Reserved-red.svg?style=flat-square)](https://en.wikipedia.org/wiki/All_rights_reserved)
[![Code license (MIT)](https://img.shields.io/badge/code%20license-MIT-green.svg?style=flat-square)](https://github.com/cassiancc/Raspberry-Core/blob/main/LICENSE.txt)

If you are thinking about using the code or assets from Spiced Cider, please note the project's
licensing. **All assets of this project are unlicensed and all rights are reserved to them by their respective
authors.** The source code of the Spiced Cider mod for Minecraft 1.21.1 is available under the MIT license.

**Exception:** the Straw Golem is ported from RE-Strawgolem and stays under its
[AGPLv3 license](https://github.com/HeroBrianMack/RE-Strawgolem/blob/master/LICENSE.txt) (included at
`META-INF/licenses/strawgolem-LICENSE.txt`). This covers the source in `entities/strawgolem/`,
`client/models/strawgolem/`, `client/renderer/strawgolem/`, `mixin/strawgolem/` and
`content/handler/StrawGolemEvents.java`, the sounds in `assets/spicedcider/sounds/entity/straw_golem/` and the
Straw Hat item texture.

**Exception:** the leaded glass window textures, blockstates and models are from Medieval Glass by elwood612
and stay under the [CC BY 4.0 license](https://creativecommons.org/licenses/by/4.0/) (included at
`META-INF/licenses/medievalglass-ASSETS-LICENSE.txt`).

## Credits

The Smoldering Basalt textures are by @bagels. The White Strawberry Tart and Cherry Clafoutis sprites are based on
tart art by @alice.

The Comfort effect icon and the Jug model and textures are
from [Farmer's Delight](https://github.com/vectorwing/FarmersDelight) by vectorwing, used
under its MIT license.

Spiced Cider contains code from [Better Log4j Config](https://modrinth.com/mod/better-log4j-config), used under
its [Apache License 2.0](https://github.com/BigWingBeat/better_log4j_config/blob/fabric/LICENSE).

The Musket is based on [Musket Mod](https://github.com/ewewukek/mc-musketmod) by ewewukek, used under its MIT license
(included at `META-INF/licenses/musketmod-LICENSE.txt`). Its sounds and models are from that mod; the textures were
recoloured, and the ammo, recipes and rubber balls are new.

Randomized world names are from [Naming Unconvention](https://github.com/QinomeD/Naming-Unconvention/), used under
its [LGPLv3 license](https://github.com/QinomeD/Naming-Unconvention/blob/master/LICENSE).

Fluids spilling into the void are ported from [Void Water](https://modrinth.com/mod/void-water) by NormallyNormal, used
under its MIT license (included at `META-INF/licenses/void_water-LICENSE.txt`).

Pale pumpkins, pale roses and bushes, tall flower pots, creaking-eye particles, the creaking buff, sulfur fire and the
golden dandelion tweaks are ported from [InstantFeedback](https://github.com/DrexHD/InstantFeedback) by Drex and
Cassian, used under
its MIT license (included at `META-INF/licenses/instantfeedback-LICENSE.txt`).

The Sporal is ported with permission from [Adapted Mobs](https://modrinth.com/mod/H5xbZtYP), used under its MIT license
(included at `META-INF/licenses/adapted_mobs-LICENSE.txt`).

Sputters are ported from [Nock Enough Arrows](https://www.curseforge.com/minecraft/mc-mods/nock-enough-arrows) by
itayfeder, used under its MIT license (included at `META-INF/licenses/nock_enough_arrows-LICENSE.txt`).

Straw Golems are ported from [RE-Strawgolem](https://github.com/HeroBrianMack/RE-Strawgolem) by HeroBrianMack
(model by Fr3nderman), used under its AGPLv3 license, with delivery fixes from max-champlin's pull request #5.

Wraiths and Wildfires are ported from [Dungeons Mobs](https://github.com/cassiancc/Dungeons-Mobs) (cassiancc's
1.21 port of the original by Infamous and Patrigan), including their models, animations, textures and sounds, used
under its MIT license (included at `META-INF/licenses/dungeons_mobs-LICENSE.txt`). The Wildfire texture is the
retexture from the [Raspberry Flavoured](https://github.com/raspmary/Raspberry-Flavoured) modpack.

Platforms (Catwalks in Create Deco), Shipping Containers and Decals are ported from [Create Deco](https://github.com/talrey/CreateDeco) by talrey
and contributors, used under its CC0 license, with the artist's permission for the textures.

The Puffball Mushroom Crate is ported from [Abundant Delight](https://modrinth.com/mod/abundant-delight) by Magafin,
used under its MIT license (included at `META-INF/licenses/abundant_delight-LICENSE.txt`).

Turtle shell air bubbles are ported from [EquipMisc](https://github.com/ThePotatoArchivist/EquipMisc) by
ThePotatoArchivist, used under its MIT license (included at `META-INF/licenses/equipmisc-LICENSE.txt`).

Player heads on the locator bar are ported from [Locator Heads](https://github.com/Haage001/locator-heads) by Haage001, used
under its LGPL-3.0-only license (included at `META-INF/licenses/locatorheads-LICENSE.txt`, with the GPL-3.0 text it
references at `META-INF/licenses/locatorheads-GPL-3.0.txt`). This covers the source in
`compat/vanillabackport/locatorheads/`, which stays under that license.

Sparks for hitting unmineable blocks ported from Valcon by [Ivqry](https://github.com/ivqrydev).

Nether effects are inspired by Jaden's Nether Expansion.

The Item Drawer and Item Drawer Distributor models and textures are created by Kobber and are from the
[Raspberry Flavoured](https://github.com/raspmary/Raspberry-Flavoured) modpack and their behaviour
follows [Storage Drawers](https://github.com/jaquadro/StorageDrawers) by jaquadro, used under its MIT license.

Grappling Hooks are modified from [Bigger Fish](https://modrinth.com/mod/always-a-bigger-fish), created by Cassian and
implemented by Kobber (originally ported from Raspberry Core).

Fine Wood Walls are modified from Raspberry Core and created by Kobber.

The Fish Trap is adapted from [Bigger Fish](https://modrinth.com/mod/always-a-bigger-fish) by Cassian, used under its
MIT code license (included at `META-INF/licenses/bigger_fish-LICENSE.txt`). Its model, textures and GUI are from
[Fisherman's Trap](https://modrinth.com/mod/fishermens-trap) by Uraneptus (assets by toomanykitkats), used under its MIT
license (included at `META-INF/licenses/fishermens_trap-LICENSE.txt`).

Leaded glass windows are ported from [Medieval Glass](https://www.curseforge.com/minecraft/mc-mods/medievalglass)
([source](https://github.com/elwood612/MedievalGlass)) by elwood612. The code is used under its MIT license (included
at `META-INF/licenses/medievalglass-LICENSE.txt`) and the textures, blockstates and models under its
[CC BY 4.0 license](https://creativecommons.org/licenses/by/4.0/) (included at
`META-INF/licenses/medievalglass-ASSETS-LICENSE.txt`). Changes: the models and blockstates were moved to the
`spicedcider` namespace, the item models are 3D panes instead of flat icons, the windows were renamed, the connection
logic was rewritten for 1.21.1, the recipes use lead instead of iron, and the wood-framed glass windows and the Emerald window were not ported.

---

[![discord-plural](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/social/discord-plural_vector.svg)](https://discord.com/invite/JcGRdT6Pbx) [![github-plural](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/social/github-plural_vector.svg)](https://github.com/evanbones/Spiced-Cider)
