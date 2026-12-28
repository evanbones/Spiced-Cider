# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [5.6.0] - 2026-12-28

### Added

- Plows can hold a Hoe, Shovel, or Shears, shown on a new front bar.
    - Hoes till, Shovels make paths, and Shears harvest and replant grown crops.
- A chest on a Plow collects what it clears and plants the seeds inside it on farmland.
- Config options for the fixed health of Horses, Donkeys and Mules.
- Silk Glove charm: everything you mine gets Silk Touch.
- Tweezers charm: pull out stuck arrows without getting hurt, and automatically while worn.
- Mind's Eye charm: burning, poison, drowning and other lasting damage hurts half as often.
- Stuffed Tiger charm: Comfort from sleeping lasts twice as long, and campfires give it from twice as far away.
- Optional `parryEffects`: parrying with a shield plays a deflect sound and throws sparks. Requires Shield Expansion.
- `blast_reduction` for armor in `tool_stats.json`.
- `spicedcider:continuous` damage type tag for damage the Mind's Eye slows down.

### Changed

- Plows are crafted without a Hoe and start empty.
- The Flint Mattock also works as a shovel. Requires Modest Mining.
- Option for Mortars to only mix dry ingredients and not catch drips.
- Wagons are longer and wider, and carry up to four players and mobs.
- The Energy Drink charm is now the Stamina Vessel.
- Muskets and Handcannons take 3.5 seconds to reload.
- Charms stack to 16, with one worn per slot.
- Light Hooks are made with Polished Rose Quartz.

### Fixed

- Recipe viewer flooding the log with errors when leaving a server while it loads.
- Horses, Donkeys and Mules having random health, so bred animals had different stats.
- Horses, Donkeys and Mules showing random speed and jump stats when looked at with Jade.
- Unbreaking being allowed on tools that are already unbreakable.
- Plows not clearing No Man's Land and Environmental grasses.

### Removed

- Mischief armor and Blast-Proof Plating.
- Steel Shield.
- Rose Gold Hammer, pet armor, sheet, and molten metal.

## [5.5.0] - 2026-12-27

### Added

- A hand icon by the crosshair shows when you can pick up and carry a chest, barrel or crate, including ones on Carts,
  Plows, Boats, and Minecarts.
- Brick Oven: cooks Oven, Kiln and Smoker recipes with a recipe filter, joins into bigger ovens that bake more at once,
  and connects to Hoppers and Funnels.
- Tin Silo: an upright Item Vault.
- Sticky Hand charm: place and break blocks 2 blocks further away.
- Destiny Knot charm: 80% chance of an extra baby when breeding.
- Bronze Halberd: a slow, heavy polearm with 1.5 blocks of extra reach. Requires Modest Mining.
- Handcannon: a steel gun that fires explosive Fire Charges. Wear Mischief armor to blast yourself into the air safely.
  Requires Amendments.
- Option for a new bronze armor model, based on designs by Bagels.
- Energy Drink charm: adds 10 bolts of max stamina. Requires Modest Meals.
- Ooze and Slime Coating in every slime color, spread by slimes of that color. Requires Slime Time and Slime Minibiome.
- Crystallized Slime block sets in every slime color. Requires Slime Time and Slime Minibiome.
- Option for Braziers and Pyres to be placed unlit.

### Changed

- The Off setting for Volumetric Fog is now called Simple, and a new Off hides fog and morning mist completely.
- Endgame tools and armor (Infernite, Necromium, Prismarite and Valkyrium), the Trident, and the Infernite Cleaver are
  all Rare.
- Plows are made with Iron instead of Steel, and have lighter blades to match.
- Smelteries are built block by block, up to 3x3x3, with bigger ones holding more and melting faster. Existing ones
  convert on their own.
- Pipes and Hoppers connect to every side of a Smeltery but the front and top. Use a Wrench to limit a side to input or
  output.
- Clicking an Item Vault while holding one places it instead of opening the menu.
- Lava and molten metal in a Create Basin burn anything standing in them.
- The fan category option also hides fan smoking.
- Renamed Lead, Silver and Rubber Balls to Lead, Silver and Rubber Cartridges.
- Lead, Silver and Rubber Cartridges have new textures.
- Piglins no longer ignore players wearing Mischief armor.
- Soul Campfire Haunting and Bulk Haunting have separate pages in the recipe viewer.
- Shorter Grappling Hook and Sticky Grappling Hook tooltips.
- The third and fourth rows of stamina are purple and violet.
- Slime splatters on you and on mobs match the color of the slime. Requires Slime Time and Supplementaries.
- Option to stop Copper Golems from spinning their arm around when putting an item in a chest. Off by default. Requires
  Vanilla Backport.
- Support for Offgrid 2.0 and Big Water 1.3.
- Support for Modest Meals 3.11 and Optimized Block Entities 2.0.
- Retextured Banana Logs, Stripped Banana Logs, and their bundled versions.

### Fixed

- Drawing a bow or Crude Bow on a horse or cart stopping your sprint.
- Cart riders pushing their own horse around when turning.
- Carts bouncing up and down when stopped on a slope.
- Carts sinking under a swimming horse and jumping back to the surface.
- Carts jittering up and down when hanging over a cliff.
- Missing "As Potion Ingredient" tooltip on Gunpowder and Creeper Spores.
- Fluids and items in a Create Basin vanishing from 16 blocks away.
- Standing in lava or molten metal in a Create Basin now acts like standing in regular lava, including setting you on
  fire.
- Worlds failing to delete after playing them, when Voxy is installed.
- Turning off Fog and Morning Mist leaving mist and rain haze on.
- Crash when rendering blocks with ConnectedTexturesMod textures, such as Malum's Brilliant Stone.
- Dedicated servers crashing on first launch.
- Chests on naturally spawned Sleds not opening when Lootr is installed.
- Cursor not changing over buttons in Settings when Minecraft Cursor is installed.
- Dirt Doors sounding like iron when Abundant Atmosphere is installed.
- Lanterns shrinking when a Vanilla Backport Copper Golem puts them in a chest.
- Right-clicking armor out of Vanity's Styling Table duplicating it when Quark is installed.
- Grappling Hook rope changing color when it's in your offhand.
- Bobbing up and down on top of a constant geyser instead of floating.
- Dark lighting on Vintage Beams placed in corners.
- Dispensed colored slimeballs turning green.
- Thrown colored slimeballs always looking lime when Amendments is installed.
- Steel Fishing Rods looking cast whenever any other rod is cast when Modefite is installed.
- Thrown Ice Cubes giving a Freezing effect that never ends when Embers and Icicles is installed.
- Pet icons staying on the locator bar after the pet dies.
- Crash on startup with Quark and Optimized Block Entities 2.0.
- Vista Viewfinders showing less detail when zoomed in.

### Removed

- The No Overeating and Meals Keep Ingredient Health options.
- The Disable Dynamic Meals and Nourishment Duration options. Modest Meals has its own now.

## [5.4.0] - 2026-12-24

### Added

- Small Zebra Herds option: Environmental zebra herds spawn 4-8 instead of 18-24 (off by default).
- The Ammo Pouch shows as a 3D pouch on the player's leg while carried, opposite the Quiver.
- Fog and Morning Mist option: occasional foggy weather that settles in low ground, misty mornings after rainy nights,
  and /weather fog (off by default).
- Accurate Block Placement compatibility for the Quark Trowel and reacharound placement.
- Soapy Water fluid and bucket: use Soap on water or a Basin of water, or drop Soap into either, to make it; it washes
  dye off blocks and trims off armor.
    - Used Soapy Water turns back into water.
- Echo Chest compatibility: hides the experience bottle slot and bar and gives the chest deepslate sounds.
- Mechanical Mixer shown as a workstation for brewing recipes in EMI.
- Wallpaper and skirting boards, ported from Wallpapers Continued, applied to faces of planks.
- Flower clusters: small flowers stack up to four to a block and generate in clusters (off by default).
- Fireflies can be released as a swarm that glows and chirps at night, shown while holding fireflies, and Firefly Jars
  with Supplementaries.
- Trimmed plank stairs and slabs for every wood with No Man's Land.
- Shift-right-click a Create Toolbox to pick it up, and an option to show placed Toolboxes on the locator bar.
- EMI world interaction recipes for shearing Abundant Atmosphere moss clumps off mossy blocks.
- Powdery Rafts, with chest, furnace and wide variants (needs My Nether's Delight and Boatload).
- Supplementaries cannon boats for Boatload Crimson and Warped boats and the Twisted, Luminous and Powdery boats.
- A Hand Lantern worn in the Curios belt slot shows on your hip.
- Option to open the Armor Statues posing screen by using an armor stand with an empty hand, without sneaking.
- Controller support for the Reliable Advancements screen.
- Drying Rack recipes can damage or keep their agent instead of consuming it, and several recipes can share an input.
- JEI support for Drying Rack recipes.
- Golem heads tag: modded carved pumpkins and jack o'lanterns work for iron, snow, copper, and Cider Core golems.
- Options to show lodestones of carried bound compasses and Redomesticate pets with Collar Tags on the Vanilla Backport
  locator bar (off by default).
- Volumetric Fog setting: from Off to High in the graphics presets.
- tool_stats.json "mining_speed" section for per-block-tag mining speed multipliers.
- Bone Meal Sack, when Quark is installed.
- Adamantite Sheet, used by the Adamantite Fishing Rod and Pet Armor upgrades.
- Wayward Lantern Fog Radius option: placed Wayward Lanterns (Redomesticate) clear fog around them.
- Carts, Wagons, and Plows in every wood, pulled by a horse, donkey, or mule.
    - Carts haul two chests, or one double chest: right-click with a carried chest, or sneak and right-click with one in
      hand.
    - Wagons seat two, and mobs can climb in like they do with boats.
    - Plows till a strip three blocks wide and hold one chest or barrel.
    - Ponder scenes for all three.
- Ponder scenes for Item Drawers, the Item Drawer Distributor, Lead Weights, Fish Traps, Thermal Calcite, and Smoldering
  Basalt.
- Realistic Horses option: ridden horses are steered with left and right instead of the camera, turn gradually, trot by
  default, and gallop while you sprint.
- Realistic Horses: riders stay facing forward and turn only their head, up to a limit.
- Not Enough Animations rein movement matches the horse gaits.
- Horse Gait Animations option: new walk, trot, gallop, jump and turning animations.
- Chests can be carried into and out of Boats and Minecarts.
- Personality: hold or toggle Crawl option in the Controls settings.
- No Christmas Chests option: chests keep their normal look around Christmas (off by default).

### Changed

- Charred Log sounds like Caverns & Chasms charcoal.
- Smelting Netherite Tools: Netherite pickaxes and hammers smelt raw ore drops from ores, one ingot per raw ore.
- Improved Fog is on by default, and the Medium graphics preset and below turn it off.
- Feldspar Lanterns give off light level 12.
- Create Basins hold stacks of up to 256 and wash items thrown into Soapy Water.
- Removed Field Guide item tooltip.
- Item Vault search (Quark) hides items that do not match instead of greying them out.
- The Hand Lantern lights up the area around you like a held lantern.
- The Controlify radial menu greys out the Field Guide and Map Atlases minimap when they can't open.
- The Controlify keyboard for EMI search opens beside the search results instead of over them.
- Faster startup times.
- Vista compatibility updated for Vista 7.1.4.
- Trim patterns on armor icons and trims on tools are now two options (off by default).
- Haste speeds up Manual Labour mortars and basin stirring by 50% per level, with faster animations to match.
- Pathfinders only make ambient noise while trading.
- Retextured the Pocket Jukebox to be bronze.
- Prismarite and Valkyrium hammer and horse armor smithing take sheets instead of ingots.
- Snow Golems keep and drop whichever pumpkin or jack o'lantern they were built with.
- The video settings preset is a slider, and reset buttons follow the current preset.
- Move Recipe Book Button makes the button small, places it next to the Quark sort button, and gives it a tooltip.
- Block tag "harvestable_by_hand": blocks that drop their loot without the right tool.
- Hid the Farmer's Delight "Placeable when sneaking" tooltip.
- Creaking Heart fog and greyscale are now an option (off by default).
- Voxy is no longer patched by a bundled Roxy. Instead Cider Core applies patches directly to official Roxy/Voxy.
- Now requires NeoForge 21.1.206 or newer.
- Retextured the Valkyrium Lance.
- Retextured the Tin Can (@noodlescript).

### Fixed

- Atmospheric Rain's rain tint no longer vanishes while scoping with a Monocle.
- Field Guide scan overlay sways with wind-blown plants and leaves.
- Quark sorting on an Item Vault could wipe its contents if sorting failed partway.
- No Man's Land Silt, Coarse Silt and Silt Path showing almost black on maps.
- Overlays on leaves, like flowers, no longer sink into the block in wind on Fast graphics or Fast leaves.
- Graphics presets also set Sodium's leaves and weather quality, so High no longer keeps Fast leaves.
- EMI structure loot listing structures disabled in Structurify.
- Particular rainbows showing at full strength through fog and mist.
- Log errors about loot tables and a recipe for blocks from mods that aren't installed.
- Shift-clicking crafting results not overflowing into a worn Reliable Backpack.
- Rope and chain knots not fitting thick posts.
- Composter worms dropping on the ground instead of into a chute or hopper below.
- Shutter Up shutters placed in Offgrid overlays not toggling with their neighbours.
- Standing on soul sand or other short blocks beside lava setting you on fire (vanilla issue).
- Inline mod icons showing beside item names that match their mod's name.
- Shutter Up shutters in Offgrid overlays never folding flat when open.
- Dripstone under flowing lava or water filling containers with a separate flowing fluid which can break Create pipes.
- Big Water fluids drawing squashed in EMI.
- Crash creating or loading worlds with Moonlight older than 3.9.0.
- Straw Golems not harvesting hanging Pears, Avocados and Bananas.
- Straw Golems getting stuck holding an item when their container was far away, raised, or blocked off.
- Vanilla Backport: chests getting stuck open after Copper Golems use them.
- Crash on launch with Shutter Up 2.0.
- Chests on Blueprint rafts sit on the deck instead of sinking into it.
- D-pad navigation in the Settings screen wrapping to the top instead of scrolling the list.
- Controlify pause menu hints only switching to the confirm button on Save & Quit.
- Startup error with Every Compat 2.11.65+.
- Water Depth Fog and Water Caustics still running while both were turned off.
- Accurate Block Placement placing a block after a click that opened a door or used another block.
- Wind streaks rarely appearing near the ground.
- The Vanilla Backport locator bar ignoring HUD offsets in Creative.
- Crates and sacks missing the storage block tags.
- Snow! Real Magic plants ignoring the held tool when broken, so knives and shears did nothing.
- Brewing ingredient tooltip showing blank on foods that give the same effect.
- Bountiful Fares "When animals nearby" tooltip not being indented.
- Field Guide inventory tab missing when the guide is in a worn backpack.
- Leaded Glass Panes excessive memory.
- Carry On: being able to swing while carrying something.

### Removed

- Golden crit particle texture.
- Server cooldown fix for Sage Brush mob brushing, now fixed in Sage Brush.

## [5.3.0] - 2026-12-17

### Added

- Hemp, Straw, Grass and Rice Thatch, with stairs and slabs.
- Optional Hunger Bar for Modest Meals
    - Food fills it, it heals you out of combat, and a fuller bar refills stamina faster.
- Holding food previews how far it would fill the Hunger Bar.
- Food tooltips name the food's tier; hold Shift for how much of the Hunger Bar it can fill.
- Optional `eat_on_the_move_seconds` in `food_tiers.json`: foods that eat at least that fast do not slow you down.
- Optional `health_by_item` in `food_tiers.json` sets the value of single foods.
- Optional `mobsKeepSpawnedGear`: mobs never drop the gear they spawned with, only items they picked up.
- Every Ponder scene has its own toggle in the config.
- Lumberjack Dwarf: a carved pumpkin on a log; give it an axe and it fells nearby trees, and it looks like its log.
- Optional `forgottenMuskets`: Quark's Forgotten spawn with a Musket instead of a bow.
- `forgottenSword` option to pick the sword Quark's Forgotten carry.
- Waxed Citrine Stairs, Slab and Wall with Infernal Expansion.
- Map markers for crypts, dungeons, bunkers, shrines, ruins, conduit ruins, underground houses, monuments, menhirs,
  wells, bell sanctuaries, cabins, igloos and nether towers.
- Panning: glimmering spots in shallow water can be sifted with a Copper Pan, toggled by `panning`.
- Mining Helmet: a steel helmet whose lantern casts the Hand Lantern's beam while worn.
- Fish breeding (port of Let Fish Love Reborn): bait-fed fish lay roe that hatches, for vanilla, Tide, Upgrade Aquatic,
  Environmental, No Man's Land and Caverns & Chasms fish, toggled by `fishBreeding`.
- Tide's End fish breathe, swim and stay submerged in Dimensional Tears.
- Toggle Worn Light keybind (H) for a worn Mining Helmet or a Hand Lantern in the Curios belt slot.
- Optional `plainChatFormat`: chat shows as "Name: message" with a grey message.
- Optional `curiosInventorySlots`: Curios charm and belt slots shown in the inventory above the offhand slot.
- Charms, toggled by `charms`: Skyward Flask, Lucky Horseshoe, Swiftfoot Anklet, Life Charm and Thorns Charm, craftable
  and found in structure chests.
- `spicedcider:ticks_in_charm_slots` item tag for items that tick while worn in a Curios slot.
- Ammo Pouch with Supplementaries, toggled by `ammoPouch`: a quiver-style pouch for Musket ammo that can be worn on the
  belt.
- Optional `inventoryTabs`: tabs above the inventory for advancements, the Field Guide and Map Atlases.
- Optional `bookshelvesDropThemselves`: bookshelves and chiseled bookshelves drop themselves instead of Books.
- Hand Lanterns can be worn in the Curios belt slot and light from there.
- Optional `nirvanaHighCreepers`: creepers given Peace turn into Reefers.
- Optional `nirvanaLongBrownieHigh`: Weed Brownies give 8 minutes of Peace.
- Stripped Creaking Heart with Vanilla Backport: axe-stripped hearts never spawn Creaking.
- Stone beams with Vintage Beams for vanilla and modded stones.
- `quarkAutoRestock` client setting.
- Cherry posts with Valhelsia Structures: post, stripped, cut, cut stripped and bundled versions.
- `spicedcider:panned` advancement trigger for finding something while panning.
- Optional `thermalCalcite` feature: when off, plain Calcite generates instead of Thermal Calcite.
- Improved Fog setting under Video > Visuals with Modulation.
- Optional `itemWheels`: Lunch Baskets, Quivers and Create Toolboxes pick from a radial wheel.
- EMI recipes for stripping or shearing Spongekin into a Wet Sponge.
- Models for Clutter No More thatch steps and vertical slabs.
- Open Item Wheel keybind (Left Alt): hold it to open the Lunch Basket, Quiver or Toolbox wheel.
- Tide fishing lines can be dyed, and some names give the cast line pride flag colours.
- Dyed Tide fishing lines show their colour on the item icon.
- Cut Lead, Cut Lead Stairs and Cut Lead Slab.
- `controllerSupport` client option: when off, Controlify never detects controllers.
- Luminous boats show in the creative tab.
- Twisted Boat with Furnace and Large Twisted Boat with Boatload.
- Optional `noCushionHopping`: seated players can't hop onto another Vanilla Backport cushion.
- Optional `brightGlowLights`: Snowy Spirit glow lights give light level 10.
- Optional `concretePowderItemsHarden`: dropped Concrete Powder turns into Concrete in water, with EMI support.
- Opening the inventory from the bed screen.
- EMI sidebar subpanels such as favorites scroll with the mouse wheel.
- Compost values for brambles, bushes, Mint Seeds and the Luminous Fungus Colony.
- Slice of Coconut Cake and Slice of Sponge Cake for Bountiful Fares cakes, with Cutting Board and knife cutting.
- Optional `magneticFishing`: fished-up items fly to the player, for vanilla and Tide fishing.
- Optional `saplingsReplant`: saplings dropped by leaves have a 1% chance to plant themselves where they land.
- Optional `wrenchConnections`: the Supplementaries Builder's Wrench toggles fence, wall, pane and bar connections.
- Optional `keyLockContainers`: Supplementaries keys lock chests and Create Item Vaults against opening by hand.
- `spicedcider:safe` Item Interactions provider: Supplementaries Safes open from the inventory when unlocked or with the
  key.
- `spicedcider:vehicle_unloading` crafting recipe: vehicles with a Farmer's Delight salvaging recipe can be emptied in
  the crafting grid.
- Stairs and slabs for every bundled log and bundled post, including Every Compat woods.
- Map Atlases minimap rotation setting.
- Grappling hooks: sneak while swinging to slide down the line, jump to pull back in.
- Mechanical Saws give Farmer's Delight Tree Bark when sawing a log into a stripped log.
- Framed Fluid Pipes with Supplementaries: use a Timber or Metal Frame, Brace or Cross Brace on a Create Fluid Pipe to
  frame it, then fill the frame with a block to hide the pipe.
- Fine Wood Palisade and Spiked Fine Wood Palisade with Supplementaries and BlockBox.
- Colored adobe bricks, stairs, slabs and walls with Modest Masonry.
- Vertical Fine Wood Slab with Supplementaries and Clutter No More.
- Optional `tapsPlaceClosed`: No Man's Land taps are placed closed.
- Optional `gliderClutch`: with Modest Meals, Jump or switching back to the glider reopens a Reliable Glider once after
  running out of stamina.
- Optional `hideArmorStandHint` client setting: hides Armor Statues' usage hint on Armor Stands.
- Optional `bronzeMenuIcons` client setting: Bronze gear icons in the gamemode switcher and armor stand menu.
- Snowy Spirit Gingerbread Cookies properly store their shape.

### Changed

- Compatibility with Vista 6.0.5.
- Spoons, the Basin and the Mortar show as workstations on Create's Mixing recipes instead of a separate Stirring
  category.
- Mining Charge recipe takes 4 TNT instead of 1.
- Retextured the Firefly.
- Retextured the Musket.
- Retextured Banana Logs, Stripped Banana Logs and Banana Saplings.
- Retextured Netherrack Tiles, Polished Permafrost, Dimstone Bricks, Dullstone Bricks and their mossy versions.
- Distant terrain generates faster with Biolith and Bountiful Fares.
- Distant terrain shows a quick preview of the land shape before full generation, toggled by `lodGenerationPreview`.
- Tool stats apply their mining speed and tier to unbreakable tools, leaving their durability alone.
- `/lodgen status` shows how many chunks were sent and their size.
- `moveRecipeBookButton` centers the recipe book button under the crafting grid instead of beside it.
- Creaking Heart fog also comes from deactivated hearts (greyscale filter only comes from awake ones).
- Water caustics animate at 10 fps.
- Moonlight's wind now comes from Cider's wind, so Supplementaries flags and buntings and Reconnectible Chains buntings
  follow it.
- Thermal Calcite generates much less densely around sulfur pools.
- The Nether heat haze is no longer scaled by the Distortion Effects setting.
- Render Scale can go down to 10%.
- EMI loot displays show drops limited to a dimension.
- The EMI sluicing category now uses a stone sluice for hot fluids like Lava.
- Bites of placed cakes and pies with a Cutting Board slice recipe now use the slice's food and effects.
- Tiered foods no longer also apply Farmer's Delight Nourishment on top of their tier's Nourishment.
- Glider wind only pushes along a tailwind and never slows the glider.
- Beam placement ignores non-occluding blocks such as glass, panes, leaves and ladders.
- `skeletonHorsesBurn` no longer wears down horse armor.
- Supplementaries Safes no longer list their contents as tooltip text.

### Fixed

- Crash with Big Water on Sodium older than 0.8.14.
- Clutter No More steps of Supplementaries Fine Wood Stairs using the grain texture on every face.
- Status effect icons overlapping Immersive Overlays widgets when no minimap is shown.
- Explorer maps from Cartographer's Quills pick their item icon from the target structure.
- Explorer maps from Cartographer's Quills are named after their target structure.
- Leads tied to a lead knot on a wall breaking after a few seconds.
- Grappling hooks wiping out fall damage the moment they hooked.
- Casting a grappling hook from a Tide fishing rod not showing the rod as cast, and other fishing rods in the inventory
  showing as cast instead.
- Feature placement order changing between launches.
- LoD chunks no longer stop sending to a player when an acknowledgement is missed.
- The structure loot stalling the game just after joining.
- Tide fishing falling back to junk when the chosen catch rolled nothing.
- Musket inventory icon rendering darker than other items.
- Crucibles seated on a fire pit not targetable through their lower half.
- Fog inside honey, chocolate, molten metals and other modded fluids being overridden by No Man's Land, Cirrus and
  distant-terrain fog.
- Using one Cartographer's Quill from a stack turning the whole stack into a single map.
- Musket, bows, crossbows and the Crude Bow not using ammo from a worn Reliable Backpack.
- Musket briefly switching to its unloaded pose for a frame just after loading.
- Reduced LOD memory usage.
- Crash in repair tooltips when a tool's repair material is not a valid ingredient.
- Vault Interface not working on Design n Decor containers.
- Water caustics jittering on servers.
- Packed mud stairs, slabs and walls not mineable with a shovel.
- My Nether's Delight Powdery Cane only swaying at its bottom block.
- Podzol not spreading under Drying Racks with No Man's Land.
- Panes and bars not connecting to the sides of stairs.
- Quark simple harvest with a hoe tilling under every modded grass and wild crop in range.
- Milky Way milking cooldowns being ignored on dedicated servers.
- My Nether's Delight Bullet Peppers swaying separately from the Powdery Cane below them.
- Block changes in loaded but non-ticking chunks never reaching players on servers with ServerCore and C2ME.
- Crash on startup with Reconnectible Chains 2.7.0.
- Copper, Netherite and Steel horse armor not being enchantable.
- Luminous Boats with Furnace and Large Luminous Boats spawning as oak boats, with Boatload 6.1.3.
- No Man's Land mob patterns and antlers showing the wrong variant with Mixed Litter 1.2.3.
- Cider pizzas not showing their food per slice in Modest Meals tooltips.
- Bountiful Fares Maple Mead listing its cleansed effects twice.
- The bottom half of two-block plants in water not swaying with the top half.
- Cirrus stars showing in front of the moon.
- Paintings popping off over carpets, with or without Offgrid.
- Lanterns and hanging signs not hanging from Offgrid fences and chains inside other blocks.
- Locator bar disappearing for everyone when another player sneaks.
- Slime Time slimy boots not preventing fall damage in shallow water with Break My Fall.
- Emptying stacked buckets into a busy Smeltery desyncing or losing buckets on servers.
- Hand Lantern beams of culled entities (Entity Culling) flickering.
- Sign hitboxes not matching Amendments pixel-consistent sign models.
- Shift-clicking from a worn Reliable Backpack into menus like Quark's Feeding Troughs.
- The hat layer missing from player heads in the tab list and Chat Heads when the player is out of range (vanilla bug).
- Thermal steam particles hiding water behind them.
- Crucibles on Offgrid campfires not working properly.
- Farmers Delight canvas signs looking weird with Amendments' pixel consistent signs.
- Items compostable only through the NeoForge data map missing from the EMI Composting category.
- Z-fighting fluid in the EMI Sluicing scene.
- Cakes and Bountiful Fares pies not showing their food per slice in Modest Meals tooltips.
- Bountiful Fares Coconut Milk listing its effect clearing twice.
- Autumnity turkey blocks not showing their food per serving, with bites now using the Cutting Board result.
- Foods listing effect attribute modifiers without a header.
- Basin casting letting taps drain a cast in progress.
- Sprint flickering on and off while eating quick foods with Vanilla Backport.
- Iron Golems snapping upright when they stop walking instead of settling.
- Unbreakable tools losing durability as crafting remainders.
- Catwalk railing corners z-fighting.
- Quark's reacharound indicator showing over the Clutter No More shape wheel.
- Armor Statues tabs overlapping EMI panels.
- Worldgen mushrooms placing in the open with Embers & Icicles.
- Gingerbread Cookies changing shape when moved.

### Removed

- Copper, Rose Gold, Silver and Necromium Javelins.
- Fine Wood Wall (replaced with Fine Wood Palisades).
- Sporals and the Sporal Speed and Sporal Strength effects.
- Rich Gravel and its `richGravel` option.
- The Soulbound enchantment.
- Boatload's recipe viewer fix, now fixed in Boatload.
- `slimeTimeDisableItemMerging` option.

## [5.2.1] - 2026-12-10

### Added

- Beam Placement Restrictions option, split out of Solid Beams.
- Sharpened gear shows its bonus durability in gold on the durability bar.
- Skeletons visibly pull back the bowstring while drawing.
- Turnip Crate.
- Goose Egg Crate.
- Mince Pie slices.
- Twig and Hay Goose Nests, for putting Goose Eggs in nests.
- Pet Tamed Animals option: shift-right-click your tamed pets with an empty hand to pet them.
- Molten Wax fluid and bucket.
- Items in the head_wearable tag can be worn on the head.
- Musket Skeletons option: 1% of skeletons spawn with a Musket and shoot it, and never drop it.
- Wither Skeleton Hatchets option: wither skeletons hold a Flint Hatchet instead of stone weapons.
- Rotten Tomatoes blind the mobs they hit.

### Changed

- Mining Charge recipe makes 4.
- Mining Charges blast deeper through weaker blocks, up to 28 blocks through soft rock like netherrack.
- Slight musket ammo retexture.
- Muskets have a 3D model in hand.
- Javelins, spears, and Tridents can be sharpened on a grindstone.
- Mining Charges flash when lit.
- Bountiful Fares support now needs Bountiful Fares 3.1.0 or newer.
- Sulfur Torches burn as fuel.

### Fixed

- Durability bar overflowing on sharpened gear.
- Player resource packs loading under hidden packs and mod resources.
- Buttons over the inventory player model (like Curios) not being clickable with inventory model rotation on.
- Immersive Overlays panels overlapping the clock when it shows weather or the moon.
- Hand Lantern light pulsing on and off when shining into deep caves.
- Lunch Baskets and Quivers handing out their first item instead of the selected one.
- Hand Lantern light lagging behind and lighting different blocks depending on the exact angle.
- Duplicate shapeless recipes with wrong outputs showing in EMI when Boatload is installed.
- No Man's Land Icicles generating on any ceiling, in biomes they don't belong in.
- Emptying a stacked bucket into a channel using up the whole stack.
- Pouring a stacked water bucket into a dyed basin using up the whole stack.
- Immersive Overlays panels drifting away from the minimap when you have a status effect.
- Skeletons holding modded bows not raising them to aim.
- Immersive Overlays biome panel not lining up with the clock's spot when the clock is hidden.
- Crash on startup with Bountiful Fares 3.1.0 and mods that load item renderers early.
- Geese follow players holding Pumpkin Seeds.
- Modded shears not carving Pale Pumpkins.
- Skeletons holding a knife raising both arms like zombies.
- Skeletons holding an axe raising both arms like zombies.
- Clayworks Kiln showing nothing in the EMI craftables sidebar and not supporting EMI recipe filling.
- Sulfur and Glowlight Candle Holders not placeable as Offgrid overlays.
- Plants still being pushed around with Foliage Sway off.
- Ropes hanging below a bell not ringing it when clicked.
- Bells snapping back to rest when rung again mid-swing; ringing in time with the swing builds it up.

## [5.2.0] - 2026-12-09

### Added

- Advancement trigger for attribute base values.
- Packing Containers can place the blocks they hold.
- Cloud height offset setting.
- Block tag for blocks swords can harvest when axes are required.
- Shift-clicking from worn backpack slots into workstation menus.
- Walnut and Pine Nut Sacks.
- Honey Super Glue setting for honey-coloured Super Glue outlines.
- Structures disabled in Structurify are skipped by explorer maps, Pathfinder Quills, locate and loot displays.
- Graphics presets (Potato, Low, Medium, High) in Video settings and on the first launch screen.
- Grindstone sharpening: one-time +20% max durability, shown as "Sharpened" in the tooltip.
- Shift tooltip listing an item's repair materials and whether it can be sharpened (off by default).
- Option to stop the grindstone combining damaged tools (off by default).
- spicedcider:slabfish_rave_discs item tag for discs that make Slabfish drop Slabrave.
- Tidal Prismarite option: Prismarite tools work best wet, armor gives air and underwater sight (off by default).
- Placeable Sluice Grates option, with a Ponder scene (off by default).
- Meteor Wand: one-use item that calls down a meteor.
- Musket with Lead Ball, Silver Ball and Rubber Ball ammo (based on Musket Mod by ewewukek, MIT).
- `spicedcider:no_structures` biome tag that stops structures generating, with a
  `spicedcider:ignores_no_structure_biomes` structure tag for exceptions.
- Channels Hold Water option: Spelunkery channels and sluices properly hold water, lava, or spring water.
- Ponder scenes for Spelunkery channels and channel sluices.
- Gentle Water Currents option: loose items drift slowly down the middle of flowing water (off by default).
- Diamond Plating and Incomplete Diamond Plating, made by sequenced assembly from a steel plate and a diamond.
    - Diamond Sheet is replaced by Diamond Plating.
- `spicedcider:unplaceable` item tag: block items in it cannot be placed.
- Supplementaries Jars work with pipes and pumps.
- Polytone particles spawned by a block in an Offgrid overlay follow that block instead of the host block.
- Pie slice items for Bountiful Fares' Melon, Orange, Lemon, Plum and Hoary Pies, cut with a knife from the placed pie
  or on a cutting board.
- Create fans speed up blocks in the bellows_tickable tag they blow into.
- Mining Charge: a shaped explosive that blasts a wide cone in one direction and drops every block it breaks.
- Goose Egg: laid by No Man's Land geese, thrown to hatch goslings (needs No Man's Land and Upgrade Aquatic).
- Bundled Logs and Bundled Stripped Logs for Cacao, Pear, Avocado and Banana, plus Bountiful Fares Apple, Golden Apple,
  Orange, Lemon, Plum and Palm.
- Food tiers can scale heal amount by the food ingredients per item (`health_by_ingredients`).

### Changed

- Hand Lanterns cast a smooth lantern-coloured cone of light up to 30 blocks long.
- Creaking Heart fog works outside Pale Gardens too.
- Backpack contents follow Reliable Requiem keep rules on death.
- Water depth fog and caustics apply to Spring Water.
- Render Scale uses nearest-neighbour upscaling below 100%.
- Ledge climbing grabs a ledge at any point in the jump, and only costs stamina once you make it up.
- Sulfur, Glowlight and Cupric Fire Rings are made of Calcite, Dimstone and Dripstone (old IDs carry over).
- Super Glue particles are honey when Super Glue is made with honey.
- Sticky Grappling Hook hits use honey particles and sounds.
- Thermal Calcite gives off gentle steam instead of a smoke pillar.
- Adjusted Calcite and Sulfur geyser particles.
- Adjusted Smoldering Basalt eruptions.
- Tool stats with 1 attack damage remove the item's attack damage and speed bonuses.
- Grindstone sharpening no longer repairs tools to 70%.
- With the Dots locator bar style, holding the player list key shows player heads.
- Soul Campfire Haunting in EMI option now keeps the encased fan in the haunting category and still shows fan smoking.
- Sluicing recipes in EMI show the item drifting along the channel.
- Players hooked by a grappling hook can sneak to break free.
- Create milling recipes can have up to 5 outputs (instead of 4).
- Added per-fluid perfect catch rewards.
- New Smoldering Basalt textures, and new White Strawberry Tart and Cherry Clafoutis sprites.
- Retextured Rose Gold, Silver, and Necromium Javelin sprites.
- Changed Sandpaper polishing third-person animation.
- Bellows speed up Crucibles and the Smeltery.
- Sulfur Jack o'Lanterns use Autumnity's jack o'lantern data map instead of a mixin (needs Autumnity 6.1+).
- Loot displays reuse rolls for identical loot entries, halving their build time on join.
- Wind shelter refresh uses an expiry queue instead of scanning every cell each tick.
- Cloud cover checks for a sky dimension once per frame instead of per cloud texel.
- A 2x2 of fruit logs makes Bundled Logs instead of Fruit Wood.

### Fixed

- Spelunkery channels and sluices being made waterloggable.
- Spelunkery channel walls not coming back when a neighbouring channel is removed.
- Spelunkery channel hitboxes not matching their models.
- Clear Residue missing as a Clear Potion ingredient in the recipe viewer.
- Vault search lagging with the recipe viewer search sync.
- Scrolling over a selectable container in a non-player container spilling its contents.
- Minimap overlapping overlays when status effects are shown.
- Instant Dimensional Tears teleports rifting a second time.
- Bows, crossbows and other non-edged tools being sharpenable on a grindstone.
- Map Atlases pin names not accepting typing, and shift-click pin deletion not working.
- Moonlight resources loading under mod resources after changing resource packs, hiding Amendments signs.
- Packing Container tooltip showing the wrong item count and capacity.
- Slabfish backpack advancement not triggering when the chest is put in through the Slabfish's inventory.
- Crash when interactive foliage is disabled.
- Glass Wind Bells snapping between their ring and wind sway animations.
- Crash with Modest Meals older than 3.8.0.
- Thrown Sticky Grappling Hook using the slime texture.
- Recipe viewer Effects tab listing food effects that differ from what Modest Meals gives.
- Structurify, Vanity and Beams keeping the last world in memory after leaving it.
- No Man's Land crag rocks generating through structures.
- Rare crash when resizing the window with Ixeris and Minecraft Cursor.
- Particular waterfall particles on fully submerged flowing water.
- Sage Brush mob brushing cooldowns never running out on dedicated servers.
- Drying Rack refusing more of the same item when item components differ only by their defaults.
- Exploration maps generating for structures that are disabled by Structurify.
- Medium and High graphics presets turning off foliage wind.
- Water spilling into spots it wouldn't normally flow to after breaking a block next to it.
- Big Water crashing with Sodium 0.8.14.
- The Wolf of Haul Street not granting when the chest is added to the sled after the puller is leashed.
- Jade harvest tool icons showing removed vanilla tools instead of flint, copper and steel ones.
- Client crash from block entities in old chunks still ticking after a long-distance respawn or teleport.
- Shields from other mods not stopping axes from stripping logs when held in the other hand.
- Horse armor z-fighting with the horse's neck.
- Lava-filled Spelunkery channels and sluices not emitting coloured light.
- The Creaking Heart grey screen effect only showing inside a Pale Garden biome.
- Fishing line (vanilla, Tide and grappling hook) jumping when the player crouches.
- Infernite Cleaver repairing with iron ingots instead of infernite.
- The other hand still drawing its item while polishing with Create Sandpaper.
- Manual Labour pestles still drawing in the hand in third person while grinding.
- Player-placed Banana Crowns sprouting bananas.
- Gravestones putting backpack items spilled on death back into the worn backpack instead of the main inventory.

### Removed

- Manual Labour mortar goggle, millstone goggle, workstone deployer and dispenser mixins (now in Manual Labour; needs
  Manual Labour 2.7.0+).
- Glass Wind Bell "Customizable" tooltip line.
- Mineshaft entrances' own structure overlap check (Structurify's overlap prevention covers it).
- Encased fan hiding in the EMI haunting category.
- Diamond Sheet and its pressing and workstone recipes.

## [5.1.0] - 2026-12-03

### Added

- A trophy item and Polyscrap in the anvil make a copy and keep the original (items in the spicedcider:
  polyscrap_duplicable tag).
- Wind effects groundwork: wind clock, biome wind profiles, foliage profiles and direction-aware wind shelter.
- Wind streaks: faint lines of moving air outdoors, never in water or in mirror and TV feeds.
- Wind-swayed hanging lanterns and their chains (any chain); still in water.
- Banners that lift and flutter in the wind; still in water.
- Wind-swayed plants and leaves, also under snow, and snow on leaves sways with them; no wind sway in water.
- Wind sheen on grass tips.
- Subtle grass colour variation.
- Plants pushed aside by players, mobs, explosions, sweep attacks and lightning.
- Banana trees for Neapolitan, replacing its banana plants in worldgen.
- Wraiths and Wildfires, ported from Dungeons Mobs (off by default).
- Basin Dyeing: dye water in Create Basins, with EMI category.
- Render Scale setting.
- First Launch Screen with Quality and Fast graphics presets.
- Water Caustics option (Sodium).
- Extinguished Sulfur, Glowlight and Cupric Torches.
- Sulfur, Glowlight and Cupric Fire Rings and Pyres.
- Burlap Carpets for Nirvana.
- Scroll over a quiver to pick its arrow.
- Glass bottles milk cows, goats and yaks into Milk Bottles.
- The Spoon stirs a Manual Labour Mortar.
- Options: Pets Avoid Creepers, Slimes Spawn in the Dark, Skeletons Use Crude Bows, Teal Second Stamina Bar, Minimum
  Forge Time, Song Names Only When Paused, Fell Trees Only While Sneaking.
- Minimap and EMI panel settings in the Settings screen.
- Fishing Crate EMI category.
- Jade shows panda personalities.
- Engineer's Goggles show Mortar contents.
- Tube worm hide and pop-out sounds.
- Thermal Calcite: steamy water, Comfort, geysers over magma or lava.
- Smoldering Basalt: smokes, erupts in fire pillars or blinding smoke plumes underwater; generates in the Abyss and
  basalt deltas.
- Spring Water Comfort option, replacing its Regeneration.
- Monsters Avoid Pale Gardens option.
- Drowned Retrieve Tridents option: drowned throw their own trident and must fetch it.
- EMI anvil repairs for gear whose repair ingot was removed.
- Players show as heads on the locator bar (port of Locator Heads), with a Locator Bar Players option to switch back to
  dots.
- `spicedcider:sluice_sift` advancement trigger.
- `spicedcider:chassis_glue` item tag.
- Field Guide Notes loot function: fills a page with a random entry the player hasn't unlocked.
- Picking up or scanning only unlocks Field Guide entries while carrying a Field Guide (incl. bundles and backpacks).
- Pathfinder: hooded trader (summoning only) selling structure and biome quills for plants; new map trades every day.
- EMI lists a quill for every structure and biome the Pathfinder can sell.
- Cartographer's Quills search a whole structure family (any abandoned camp, any shrine tier, etc.) and pick the
  nearest.
- Maps in a Bottle can lead to dungeons, ruins and other structures.
- Luminous boat, chest boat, furnace boat, and large boat (with Boatload and Infernal Expansion).
- Sprinting Strikes option: tagged weapons deal 2 extra damage while sprinting.
- Margherita, Mushroom, Meat Lover's and Veggie Pizzas: placeable, sliced with a knife or eaten off the block.
- Jams and marmalades, Seafood Chowder, Truffle Risotto, Cherry Clafoutis, White Strawberry Tart and Cloud Meringue.
- Fish Sandwich, Ham and Cheese Sandwich, Grilled Cheese and Jam Toast.
- Pizzas use new art and block models.
- Options: Disable Dynamic Meals, Standard Food Tiers (data-driven `food_tiers.json`), No Overeating.
- `food_tiers.json`: `keep_health` tiers and fixed-length `bonuses` overrides.
- Tool stats armor entries take `movement_speed` (per piece).
- Hand Lanterns: a shuttered cast iron lantern that casts a beam of dynamic light where you look (needs
  LambDynamicLights).
- Red Bamboo Wind Chimes and Carved Red Bamboo Wind Chimes (with Chimes and Abundant Atmosphere).
- Turtle Helmet Air option: turtle shells give 30 extra air bubbles instead of Water Breathing, shown as green bubbles (
  ported from EquipMisc by ThePotatoArchivist).
- Empty air bubbles and the bubble pop sound from newer versions.
- Low Durability Warning option: action bar message and chime when equipment drops below 10% durability.
- Spring Water Acts Like Water option: Spelunkery spring water waterlogs blocks, hardens lava and turns into water where
  it meets it.
- Frequent Valley Ghasts option: ghasts spawn more often in Soul Sand Valleys.
- Slimes summoned with a `spicedcider.slime_color.<colour>` tag take that colour, also in the EMI summoning preview.
- Caverns & Chasms roller doors move with Create contraptions, roll open at elevator floors and train stations, and
  animate on contraptions.
- Contraptions turning on a horizontal axis swap slabs and Clutter No More vertical slabs.
- Onion Onion obsidian weeping awards nearby players the `spicedcider:nether/crying_obsidian` advancement, if a datapack
  adds it.

### Changed

- Worn backpack rows also show in furnaces, stonecutters, anvils, looms and other workstations.
- Map in a Bottle gives an explorer map to a random Overworld structure (plus `#spicedcider:map_in_a_bottle_extras` and
  `#spicedcider:map_in_a_bottle_common`).
- Catwalks renamed to Platforms.
- Ledge climbing costs half a stamina bolt.
- Explosions put out No Man's Land torches again.
- Dragging the inventory player model turns it the way you drag.
- Skeleton Tactics no longer speeds up skeletons' shots up close.
- Pulled-out arrows go into a quiver first.
- Bountiful Fares hanging fruit has no collision.
- Bone meal works on plain fruit leaves.
- Quark chest search syncs with EMI's search.
- Modulation's looting rule ignores mobs that can't see or reach you.
- New Cobbled Dimstone, Dullstone and Jasper textures.
- Shorter settings tooltips.
- Spring pools and sulfur pool rims include Thermal Calcite.
- Potent sulfur works under spring water.
- Vent smoke visible from much further away.
- Deep blue Abyss underwater fog that ends closer.
- Pale garden fog and greyscale only gather around creaking hearts.
- More geodes in blackstone deposits.
- Rose quartz tile slabs and stairs renamed to Rose Gold.
- Field Guide Notes only work while carrying a Field Guide.
- No Man's Land Clear Residue is no longer edible.
- The Sticky Grappling Hook is made with a Honey Bottle and looks like honey.
- EMI brewing groups ingredients that brew the same.

### Fixed

- No Man's Land pots honour Silk Touch properly, and player-placed pots lose their dungeon effects and never re-form.
- Removed a click at the end of two Dried Deepsilt sounds.
- No Man's Land icicles can be placed on any sturdy face.
- Repeat-use on usable blocks works with Accurate Block Placement and a block item in either hand.
- Mineshaft entrances skip themselves where they would cut into another structure.
- Two-block wind chimes sway both halves from the same wind.
- Generated per-structure Cartographer's Quills appear in the Tools & Utilities creative tab and are named "<Structure>
  Explorer Map".
- No Diamond Grindstones option stops Spelunkery gem shards turning grindstones into diamond grindstones.
- Distant lava in the Nether better matches nearby lava.
- Added resource packs now load above the modpack's built-in packs.
- Gravestones kept in a backpack or bundle on death now make a grave.
- Server freeze from Slime Time bounciness.
- Startup crash with Miner's Delight.
- Crash loading JEI with Get Creative!.
- Voxy turns itself off on incompatible Intel graphics.
- Compatibility with Entity Model Features 3.3.15.
- Many beam fixes: ghost beams, snapping to thin blocks, clicking, previews, waterlogged anchors.
- Basin and Mortar fixes: items visible under water, Spoon clipping, unfed Blaze Burners counting as heat, cast metal
  accessible to taps and pipes.
- Smeltery and Crucible fixes: small amounts clickable, offhand pickup, crushed ores alloy.
- Valhelsia tent fixes: overlap, sleep direction, disappearing after reload.
- No Man's Land fixes: icicles only hurt when falling, extinguished torches drop and wash away, gravel paths, bees and
  taps.
- Amendments water jumping from short blocks and shallow flowing water.
- Hair showing through hats on the inventory model.
- Quark's usage ticker counts quiver arrows.
- Mouse Tweaks emptying quivers on scroll.
- Vines swaying into walls.
- Fire Striker turning into Flint and Steel in item-holding blocks.
- Composter worms from hoppers go into the container below.
- Duplicate anvil repair recipes in EMI.
- EMI filling the Modest Mining Forge pulling out fuel.
- Ledge climbing charging stamina twice.
- Hanging blocks under fence and wall ends (Offgrid).
- Baby squids growing up in buckets.
- Perfect-catch crates dropping empty.
- Horse armor flickering.
- Straw Golems' held block position.
- Godrays and vignette off greying distant leaves.
- Modest Magic altar bucket dupe.
- Snowy plants only dropping items with a shovel.
- Jade not loading data for mobs past 24 blocks.
- Worn backpack items missing from EMI's craftable list.
- Legs frozen mid-walk while sleeping.
- Filling your last container not stacking with matching items.
- Mushrooms generating on ice.
- PolyLight torch glow on Offgrid-shifted torches.
- Eyeblossom eye not swaying.
- EMI missing the Clear Potion brewing step.
- Tide rods sometimes ignoring the cast click.
- Engineer's Goggles stress on the Manual Labour Millstone.
- Horseman dropping an extra lead after reload.
- Missing EMI name for `spicedcider:thatch_fronds`.
- Buzzier Bees flower duplication not using up bone meal.
- Tide lava fish listing Fire Resistance twice.
- Startup crash with Reliable Backpacks.
- Personality sitting back down after walking off until the sit key was pressed again.
- Vista viewfinder zoom jumping to max and showing the crosshair, spyglass overlay and Jade.
- Valhelsia posts missing from EMI and its Craftables list.
- Field Guide hotkey not finding the guide inside a backpack.
- Igloos getting two stacked sleds near LoD-generated terrain.
- Armadillos showing a fully cracked shell in the Field Guide and after breeding.
- Every Compat Boatload boats of raft woods not using raft models.
- Dispensers no longer put tools onto an empty Workstone.
- Lunch Basket open/closed tooltip line is white instead of grey.
- Pick-block on Bountiful Fares walnuts gives No Man's Land walnuts.
- Monsters in pale gardens walk out.
- Worn backpacks kept on death (Reliable Requiem) spill their contents.
- Slime Time slime blocks, balls and boots showing duplicate crafting recipes in EMI; dyed slime balls get an EMI info
  page.
- Broken tools working in Valhelsia post recipes, and tools that break there being destroyed instead of left broken.
- Supplementaries quiver skeletons and random arrow loot using removed or blacklisted potions.
- Tide lava fishing falling back to water junk.
- Amendments torch fire using the last-used hand instead of the attacking hand.
- Offgrid mixed slabs not rotating with Create contraptions and turntables.
- EMI recipes and slime boot repairs that take slime balls show every Slime Time colour.
- Vintage Beams anchors being skipped by contraptions; both ends of a beam now move together and rotate on disassembly.
- Supplementaries wrench crashing on blocks without an item, like roller doors.

### Removed

- Where Winds Blow compatibility (some of its effects are recreated in Cider Core now).
- Non-suffocating leaves, no leaf spawns, localized boss sounds, private advancement messages, hidden own effect
  particles, and the chest-while-targeted reach check moved to Modulation.
- Maize Batter, Bread Stairs and Rose Quartz Tile Wall.
- Dimensional Tears' crying obsidian tooltip line.

## [5.0.1] - 2026-11-26

### Added

- Saws Only Process Items: Mechanical Saws don't cut down trees or break blocks, on the ground or on contraptions
  (off by default).

### Fixed

- Mechanical Saws cut down trees and break blocks again.
- Crash when mobs spawn without Upgrade Aquatic installed.
- Leads are invisible when Vanilla Backport's modern leashes and Sable are both installed.
- Crash when joining a world with Amendments 2.3.1.

## [5.0.0] - 2026-11-26

### Added

- Drying Rack recipes can leave out their rack textures (the item then hangs from a rope on the rack while it dries).
- The Drying Rack's selection outline covers both of its blocks.
- Bone Meal grows a Dead Bush on sand into a dead tree (part of Dead Trees).
- Water Depth Fog: looking into water from above, deep water is darker and murkier while shallows are clear (off by
  default). Requires Sodium.
- Prismarine Rods can be placed like sticks and blaze rods. Requires Supplementaries and Upgrade Aquatic.
- Shield Expansion's Griefer Shield is registered without Savage & Ravage (if you don't like it, use Reliable Remover).
- Fuller Basin Fluids: fluids in a Create Basin look full at one bucket instead of two (off by default).
- Molten Glass: sand, glass and glass panes melt into it in a Crucible or Smeltery.
- Basin Casting: molten glass and molten metals poured into a Create Basin cool into a block of Glass or a block of
  that metal that fills the Basin, shown in EMI.
- Fill and Drain Fluid Tanks by Hand: buckets and bottles work on Create Fluid Tanks in Survival (off by default).
- Mobs Sit in Block Box Seats, like Create seats (off by default).
- Tameable Skeleton Horses: feed and ride them to tame them like horses (off by default).
- Localized Boss Sounds: the wither spawning, the ender dragon dying and the end portal opening are only heard nearby,
  not by every player on the server (off by default).
- Unbreakable Items and Break Remainders startup/common lists for removing durability and leaving an item behind
  when one breaks.
- Step Up Only While Sprinting control setting (on by default).
- Ledge Climbing control setting to turn Get Over It climbing off (on by default).
- Smooth Camera Steps is on the Video settings page and on by default.
- Gravestones, spyglass zoom, Map Atlases lookup and items that tick in a backpack (like the Item Magnet) work from
  inside bundles, sacks and backpacks.
- Item Drawer: holds up to 80 stacks of one item, shows the item, count and fill level on its front, keeps its
  contents when broken, and locks to its item with a Supplementaries Key (any item in `spicedcider:drawer_keys`).
  Hoppers, chutes and comparators work with it.
- Item Drawer Distributor: sends items into Item Drawers connected to it (touching it or each other, up to 50
  blocks away), and lets automation pull from any of them.
- Stone Generation recipes (`spicedcider:stone_generation`): a lava generator can form a different stone depending on
  the block under it or on the block the lava touches (like Blue Ice), with optional height limits. Shown in EMI.
- Tent Respawn Choice: setting up or resting in a Valhelsia Structures tent or sleeping bag saves it as a camp without
  replacing the bed spawn, and the death screen offers Respawn at Bed and Respawn at Tent (off by default).
- Tent Rugs: Offgrid carpets (Farmer's Delight Canvas Rugs included) can be laid inside a Valhelsia Structures tent as
  its floor, by placing one in the tent or setting the tent up on one (off by default).
- Tent Hitbox: Valhelsia Structures tents can be targeted anywhere on their canvas, with an angled outline that follows
  the tent instead of a single block (off by default).
- Separate Crushing and Milling: Create Crushing Wheels stop running millstone recipes, and EMI's Crushing category
  stops listing them (off by default).
- Valkyrium Lance.
- Leaded glass windows in many patterns, colours and pictures, with 3D item icons. Matching windows join into larger
  ones. Ported from Medieval Glass by elwood612.
- Catwalks, catwalk stairs and railings in iron, copper, tin, bronze, steel and cast iron, Shipping Containers
  in sixteen colours that work like Create Item Vaults (both need Create), and twenty hazard and arrow Decals. Ported
  from Create Deco.
- Item Vault Interface: right-clicking a Create Item Vault opens a scrollable inventory of the whole vault, with
  Quark's sort, transfer and search buttons, and its Ponder scene shows how (off by default).
- Descriptions in Tooltips setting on the Interface settings page for Item Descriptions: off, always, or while holding
  Shift, Ctrl or Alt.
- Thrasher Struggling: mash Jump to break free of an Upgrade Aquatic Thrasher's jaws, stunning it (off by default).
- Thrasher Spawn Limit: caps how many Thrashers can spawn naturally within 64 blocks (no limit by default).
- No Cave Biomes Under Open Sky: cave biomes like Lush Caves and Dripstone Caves no longer show up on ground open to the
  sky, such as the floors of cave entrances (off by default).
- No Border Strip Biomes: No Man's Land's Boreal Forest, Prairie, Dark Swamp, Bayou, Maple Grove and Bog only grow in
  their own patches instead of also lining biome borders in thin strips, and Maple Forests no longer scatter small
  specks through Forests (off by default).
- Solid Beams: Vintage Beams have collision, mobs path around them, blocks can't be placed through them, and beams
  can't be placed through blocks, with the preview turning red (off by default).
- Beam Grid Snapping: beam ends snap to a 3x3 grid on the block face, shown while holding a beam (off by default).
- Natural Regeneration Limit: players slowly heal on their own up to a set amount of health (off by default).
- Mineshaft Entrances: mineshafts get a ladder shaft up to the surface, opening onto a hillside tunnel or under a
  wooden headframe (off by default).
- Worn backpack rows also show in the crafting table screen and in horse, donkey, mule and llama inventories.
- Quark's inventory sort button sorts the worn backpack's rows too.
- Straw Golems harvest Atmospheric passion fruit, aloe vera, hanging currants, dragon fruit, oranges, blood oranges
  and yucca bundles.
- Lead blocks: Chiseled Lead, Lead Pillar, Lead Grate, Lead Bars, Lead Chain, Lead Bulb and Lead Weight. Requires Modest
  Mining for the building blocks and recipes.
- Blocks in `spicedcider:blast_resistant_lead` have at least 17 blast resistance.
- `spicedcider:lead_weight_impacts` block data map: what a block turns into when a Lead Weight lands on it from 3+
  blocks up (grass, podzol and mycelium become dirt by default).
- Items in `spicedcider:universal_repair_materials` repair anything with durability in an Easy Anvils anvil (Modest
  Magic Stardust by default).
- Grindstone Sharpening: using a damaged tool (`spicedcider:grindstone_sharpenable`) on a grindstone restores it to
  70% durability, except Broken tools (off by default).

### Changed

- EMI's Sluicing page uses green world interaction style tooltips, and Spelunkery's incomplete sluicing recipes are
  hidden while it's on. Loot pages share the new tooltip style.
- With Jade Needs a Spyglass or Monocle on, Jade reaches as far as Field Guide can scan while you look through a
  spyglass or monocle.
- Stone generation tooltips in EMI are green and worded like EMI's own world interaction tooltips.
- Soul Campfire Haunting in EMI shows a soul campfire in place of soul fire, and as its icon.
- Wind-Driven Windmills only changes how fast the sails look like they turn; the generated speed stays the same.
- Supplementaries jars smoothly fill and drain.
- Jug-Shaped Jars: Supplementaries jars use a jug's outline and collision (off by default).
- Cast iron melts twice as fast in a Crucible.
- Ledge Climbing Rework keeps Get Over It's own climb and only adds rules: ledges taller than a jump, and only while
  jump is held or was just pressed.
- Crude Bow Skeletons is replaced by Weaker Skeleton Arrows: skeletons keep the Bow and their arrows deal 70% damage.
- The custom Controls screen hides and unbinds Accurate Block Placement's placement and breaking mode toggles.
- Straw Golems open containers much more quietly.
- Straw Golems open chest lids and barrels while putting items in them.
- Dust Bunny Spawners also works on cave spider spawners in vanilla mineshafts.
- Retextured the Cast Iron Beam.
- Cast Iron Beams mine like a Block of Cast Iron: just as slow, and they only drop when mined with a pickaxe that can
  harvest one.
- Step up reaches blocks with a carpet or other thin layer on top.
- Video settings colour-code graphics, particle and post-processing options by quality, like Dynamic Lights.

### Fixed

- Breaking a Drying Rack shows cracks and break particles on both of its blocks, not just the half being mined.
- No Man's Land taps drain the last few millibuckets out of a tank behind them instead of leaving them stuck.
- Water no longer turns see-through when the camera is right at its surface (MC-206561).
- Slime Slings show their recipe in EMI for each slime colour, and EMI tells coloured slimeballs, Slime Slings and Slime
  Boots apart.
- With No Man's Land torch extinguishing turned off, explosions no longer put out torches either.
- Stripping a Block Box palisade whose wood has no stripped log no longer crashes the game.
- Overflowing Bars hearts, armor, and toughness rise with the rest of the HUD while Quark's hotbar switcher is open.
- Breaking a block underwater fills it with water straight away instead of flashing an air pocket first.
- Molten metal poured out into water hardens into Stone instead of a block of that metal, which let a bucket of metal be
  turned into more than a bucket's worth.
- Sprinting while charging a Vanilla Backport spear or Lance uses stamina instead of refilling it.
- Comfort no longer flickers in the HUD while lying in bed.
- Raw ores and other smeltery-only melts no longer show twice in EMI's Smeltery category.
- Tamed pets that aren't sitting, and Redomesticate pets set to follow, keep walking after their owner instead of
  freezing once they fall more than 16 blocks behind with ServerCore installed.
- Sleeping players no longer sink into their bed, or through beds offset by Offgrid.
- Fished crates that can't land as a block now drop with their loot inside instead of empty, and crates still in the
  air when the world saves keep their loot.
- Crash on startup with Offgrid and Sable.
- Mounts no longer jump into view when Smooth Camera Steps glides over a step.
- Fluid tanks in Ponder scenes no longer have missing faces with Stone Zone installed.
- Vintage Beams makes beams for modded woods in the `minecraft` namespace (like Pale Oak), and beam names use the
  wood's translated name.
- Mobs set to the `NONE` Presence Footsteps stance play their own step sounds again in singleplayer.
- The Reliable Advancements screen pauses the game again, except in edit mode.
- A potion's basin brewing recipe stays in EMI when one of its ingredients is removed; only that ingredient is hidden.
- Crash on startup in place of NeoForge's mod loading error screen when another mod fails to load.
- Crash on startup with Miner's Delight and other mods that read food effects before effects are registered.
- Placing the first end of a beam shows it straight away instead of after you look away.
- Straw Golems shear grown Bountiful Fares tea shrubs and pick their berries from beside the bush, instead of standing
  inside it and resetting it to a sapling.
- Moss Needs a Hoe lets shears and Silk Touch tools collect moss too.
- Composter Worms also pop out when a hopper or other automation empties a composter.
- Beam placement previews no longer jitter while jumping or falling.
- Being held in an Upgrade Aquatic Thrasher's jaws no longer shows its health bar or a "Press Shift to dismount" hint
  that doesn't work.
- Beams show cracks while being mined, and hitting or breaking one gives off particles of its own material instead of
  oak.
- Create chutes, funnels and other automation reach both halves of a modded double chest, like Every Compat's, instead
  of only the half they touch.
- Slime Time recipes keep the slime's colour when the pattern has empty slots or uses coloured Slime Blocks, like
  Slime Boots.
- Every block of a lit Smeltery gives off light.
- Moulds sink onto slabs with Offgrid like the Crucible (`spicedcider:offgrid_sinks_onto_surfaces`).

### Removed

- Block Box wood variants (`blockBoxWoodVariants`): Every Compat now adds them itself.
- Lead Pipe.
- Electrum: tools, armor, shield, javelin, hammer, sheet, molten electrum, and its trim material. The Electrum Lance
  is now the Valkyrium Lance.
- Tool Repair Costs setting (`toolRepairMaterialCounts`).

## [4.0.0] - 2026-11-23

### Added

- Fixed Horse Stats: donkeys and mules get their own speed and jump strength settings.
- EMI shows Horseman's component-transferring crafting recipes (like the Copper Horn), one per goat horn sound.
- EMI shows anvil repairs added through `spicedcider:repair_materials` tags.
- `spicedcider:repair_materials/<namespace>/<item>` item tags give any item without its own repair material one for
  anvil repairs.
- Wild Cats Stay: naturally spawned cats don't despawn (off by default).
- Fish Trap: catches fish from its biome while underwater with bait in it (uses Tide fish data when Tide is installed).
    - More surrounding water raises the catch chance, and stronger bait catches more fish at once.
    - `spicedcider:fish_trap_catch` advancement trigger and `spicedcider:fish_trap_bait` item tag.
- Ledge Climbing Rework: Get Over It only climbs ledges taller than a jump that you face and walk into, climbs faster
  and lands you on top (off by default).
- Ledge Climbing Stamina: climbing a ledge costs Modest Meals stamina (off by default).
- Smooth Steps: the camera glides up and down steps instead of snapping, in first and third person and while riding
  (off by default).
- Tool Repair Costs: fully repairing a tool in an Easy Anvils anvil takes one material for shovels, two for swords and
  hoes and three for pickaxes and axes (off by default).
- Reveal Threatening Monsters: monsters that stop you from sleeping, or from opening loot chests with Modulation's
  targeted-loot rule, glow for 3 seconds (off by default).
- Settings screen: Cloud Shadows toggle and Cloud Shadow Strength slider on the Video page (Better Cloud Shadows).
- Settings screen: video setting tooltips show their performance impact, using Sodium's rating where there is one.
- Hide Sack Contents: Supplementaries sack tooltips no longer list their contents as text (off by default).
- Tin Lantern: a lantern block crafted from 8 tin nuggets around a torch (makes 8).
- Copper Screws melt into 50 mB of molten copper (Modest Mining).
- Cast Iron Sheets can be pressed (Create) or hammered on a Workstone (Manual Labour).
- Smeltery melting for every metal's storage block (2250 mB) and raw ore block (3375 mB), when those tags have entries.
- Fall Damage Reduction: every fall deals a set amount less damage to players (off by default).
- No Bundles in Bundles: bundles can't be put inside other bundles (off by default).
- Offgrid: Crucibles, beds, and pet beds can be placed on slabs and other lower surfaces, and sleepers lie at the bed's
  height.
- Unfired Moulds can be fired in a Clayworks Kiln.
- Crucibles sit down inside Block Box braziers (`spicedcider:crucible_shallow_seats`) with flames around them, and
  clicking a brazier's side with a Crucible drops it into the bowl.
- `spicedcider:crafting_shapeless_keeping` recipe type: a shapeless recipe that hands back its `keep` ingredient.
- Glass bottles fill from Basins, Fluid Tanks and other Create fluid containers using any `create:filling` recipe
  for a glass bottle.
- Crude Bow: a weak early bow (96 durability). Arrows leave at 70% speed, fall with double gravity and never crit, and
  it plays its own shoot sound. Takes every bow enchantment.
- Skeleton Tactics: skeletons in `spicedcider:ranged_skeletons` that hold a bow don't strafe, shoot faster at close
  range, and swap to a Farmer's Delight flint knife when a target is within 3 blocks (off by default).
- Cast Iron Beam for Vintage Beams, crafted from a Cast Iron Sheet and an Iron Nugget (makes 4).
- Bronze Ladder: crafted from a Bronze Ingot and six Bronze Nuggets (makes 3) or cut from a Bronze Ingot in the
  Stonecutter (makes 2).
- `spicedcider:drying` recipe type: Drying Rack recipes set the input, how many to hang one at a time, an optional
  agent, the
  result, the time and the rack textures.
- Fine Wood Wall for Supplementaries: a thick, full-height wall made from Fine Wood, in its Clutter No More shape group.
    - Ported from Raspberry Core, thanks @Kobber!
- Descriptions for the Sporal Speed and Sporal Strength effects.
- Unfinished Bow: an in-progress item for Create sequenced assembly (registered when Create is installed).
- Dark Forest Evokers: at night, Evokers come for players on the surface of Dark Forests every few minutes, outside the
  monster cap (`spicedcider:evoker_night_spawns`, off by default).
- Single Blaze Fireball: blazes shoot one aimed fireball every 3.5 seconds instead of a spread of three (off by
  default).
- No Skeleton Trap Horses: lightning no longer spawns skeleton horse traps (off by default).
- Bow Fatigue, from the Combat Test snapshots: bow arrows are nearly perfectly accurate for the first 3 seconds of a
  draw, then lose accuracy and crits up to 10 seconds while the bow wobbles harder (off by default).
- Skeleton Horses Burn: skeleton horses catch fire in sunlight unless they wear horse armor, and armor with durability
  wears down instead (off by default).
- Crude Bow Skeletons: skeletons spawn holding a Crude Bow (off by default).
- `spicedcider:extinguishes_fire` and `spicedcider:hydrates` fluid tags.
- Canvas Way Signs for Supplementaries: plain and dyed way signs in Farmer's Delight canvas.
- Comfort effect: restores 1 health every 4 seconds, twice as fast while sitting, on a seat or in bed, and does nothing
  under Regeneration or Modest Meals' health-regeneration block. Configurable intervals.
    - Soups and stews (`spicedcider:comfort_foods`, minus `spicedcider:not_comfort_foods`) grant Comfort for a set
      number
      of seconds per nutrition, with a cap (off by default).
    - Sleeping through the night grants Comfort on waking, and players have it while lying in bed (off by default).
    - Replace Farmer's Delight Comfort: foods that still give Farmer's Delight's retired Comfort give this Comfort
      instead (off by default).
- Invigorated effect: Modest Meals stamina refills twice as fast while not exerting (three times at level II).
- Plum Cider and Hoary Cider: Cultural Delights-style drinks that hand back a glass bottle (with Bountiful Fares,
  Cultural Delights and Farmer's Delight).
- Meals Keep Ingredient Health: an ingredient never adds less health to a Modest Meals meal than it heals when eaten on
  its own (off by default).
- Food Doesn't Restore Stamina: eating never restores Modest Meals stamina directly, and tooltips and the HUD preview
  stop showing it (off by default).
- Nourishment Duration: shortens Farmer's Delight Nourishment when Modest Meals turns it into stamina nourishment,
  tooltips included.

### Changed

- Packed Mud and Polished Mud stairs, slabs and walls are named Packed Dirt and Polished Dirt.
- Server-side performance improvements for distant terrain handling.
- Crucibles on campfires sit a bit lower.
- Skeleton Health Nerf gives skeletons and strays 10 max health instead of 12.
- The Smeltery recipe uses a Cast Iron Ingot instead of a Cast Iron Frame.
- Crucible bronze, rose gold and electrum accept raw ore (`c:raw_materials/*`) as well as ingots.
- Crucible pouring runs as one continuous use on both sides at 25 mB a tick: the mould fill level rises smoothly, and
- the Crucible is never placed on a block with a fluid handler (or anywhere while the pour click is still held).
- Adjusted Ingot and Plate Mould models.
- Improved EMI casting pages.
- New item sprites for the fired and unfired Ingot and Plate Moulds.
- Sitting Restores Stamina Faster also works on seats, chairs, and cushions.
- Step Up only works while sprinting.
- Drink Intoxication also removes Intoxication from Cultural Delights apple cider.
- Settings screen: the Video page shows Cubes Without Borders' Fullscreen Mode option when it is installed.
- Crucible fluid rises smoothly while metal melts, and the items being melted shrink and sink.
- Every block of the Smeltery connects to pipes, so Create pumps can fill it with lava or molten metal and drain molten
  metal from any side.
- The Smeltery Ponder shows pumping lava and metal and casting with a Spout.
- Copper golem sorting and straw golem Ponder scenes use the vanilla chest.
- The Smeltery front lights up, crackles and gives off light while it melts, like a Furnace.
- New Straw Golem model and textures.
- Retextured Cobbled Limestone and the Worm Crate.
- Spider web projectiles no longer deal damage.
- Reliable Backpacks sneak-placing from your back works again when Backpack Inventory Rows is on.
- EMI washing recipes show a Basin instead of a Cauldron (Create).
- The comparator Ponder mentions Basins instead of Cauldrons.
- Mounts blocked by `spicedcider:deny_spawn` or `deny_natural_spawn` drop their riders instead of leaving them riding
  nothing.
- The Tanning Rack is now the Drying Rack, and its Hide, Small Hide, and Hoglin Hide recipes are data-driven.
- Gold Hook is now Golden Hook, and the Sulfur and Glowlight Bronze Candle Holders are now Golden Candle Holders.
- Drying recipes without an agent start drying as soon as the rack is full.

### Fixed

- Feeding a Gingerbread Golem your last gingerbread cookie no longer crashes the game (Snowy Spirit).
- Golem, basin, cooking pot, tapping and film Ponder scenes only show up when the mods they need are installed.
- Smeltery alloying prefers the alloy that uses the most ingredients and waits for it while its extra ingredients are
  in the Smeltery, so gold and silver with Meteoric Scrap make Valkyrium instead of Electrum.
- Farmer's Delight cooking pot recipes no longer give or show experience when Experience Obliterator is installed.
- Fire charges are used up when lighting campfires and candles with No Man's Land installed.
- EMI grindstone recipes no longer show inputs removed by Reliable Remover.
- Allays added to a biome's natural spawns only spawn on grass in bright light, not in caves or the dark.
- Compatible with FancyMenu 3.11: the placeholder length cap is lifted through its new `isTooLongToParse` check.
- Food no longer lists or gives effects removed by Reliable Remover.
- Fixed a memory leak in Where Winds Blow wind streaks.
- Voxy no longer reports "Deserialization was air, removed block" or "Could not decode blockstate" in chat for blocks
  that were removed from the game.
- The name tag renaming recipe no longer matches an unnamed name tag, which used it up for nothing.
- Mobs that spawn holding a plain book (Scholar) no longer get it enchanted.
- Modest Mining javelins accept the replacement ingot when their tier's repair item was removed by Reliable Remover,
  and EMI now shows anvil repair recipes for javelins.
- Ice broken by landing on it (Break My Fall) melts into water like ice broken by hand.
- Cultural Delights vat recipes give back the glass bottles from water bottles.
- Stripped Avocado and Pear Log tops show stripped wood instead of bark.
- Fruit log items are drawn at the same size as Bountiful Fares fruit logs.
- Crucibles alloy with molten metal already in their tank, e.g. 750 mB of molten copper and a tin ingot make bronze.
- Startup crash with Reconnectible Chains older than 2.6.0 or My Nether's Delight older than 1.10.4 (their compatibility
  now requires those versions).
- EMI crucible heat sources no longer list blocks under another block's item (a Lava Cauldron showed as a Cauldron).
- FancyMenu text elements show long texts instead of a "Text too long" error.
- Arrows stuck in a moving player no longer jitter between body parts.
- Molten metal in the Smeltery window and in tap streams is no longer stretched.
- Picture Mode depth filters (Silhouette, Outlines, Sketch) no longer show terrain that the fog hides.
- Where Winds Blow plants sway together in the wind instead of drifting out of step.
- Create's Stock Ticker clerk hat sits on a seated Straw Golem's head instead of floating above it.
- Quark's right-click armor swap no longer deletes a worn Reliable Backpack when the armor is in the backpack rows, and
  no longer takes off a filled backpack.
- Snowy Spirit gingerbread cookies keep one shape in tooltip item previews (bundles, Item Interactions).
- Holding attack while mining no longer misses into the air and delays mining.
- EMI loot pages are no longer hidden entirely by Reliable Remover when one drop is a removed stack (such as an
  enchanted book with a removed enchantment).
- Stripping logs that a mod strips after the axe lookup (Bountiful Fares) drops tree bark.
- Fire Strikers light Caverns & Chasms Sparklers.
- A bundle inside another bundle counts its full weight when Bundle Capacity is raised, and unstackable items fill a
  whole bundle at any capacity.
- Horseman's see-through mount no longer hides water, dropped items and block-breaking cracks behind it.
- Quark inventory sorting puts javelins and spears with tridents and bows.
- Bronze, Rose Gold, Prismarite, Valkyrium and Adamantite horse armor no longer have a flickering checkered fringe.
- Bed screen tips no longer overlap chat; chat moves up above the tip.
- Breaking a Drying Rack drops everything hanging on it, including all of the finished Leather.
- Spelunkery Spring Water puts out burning mobs and players and hydrates farmland.

### Removed

- Vessel, Frame, and Pipe Moulds (and their unfired versions), Cast Iron Vessel and Cast Iron Frame, with their mould
  shapes and recipes.
- Lead Pipes and Buckets are no longer cast.
- The Change Stance key.
- The Modulation threat-glow and Vista fog-buffer patches, which Modulation now does natively.
- The Offgrid patches that Offgrid now does natively.
- The No Personality Crawling option.

## [3.0.1] - 2026-11-20

### Removed

- ParCool integration.

## [3.0.0] - 2026-11-20

### Added

- Crucible: a fired clay pot that melts metal over heat and alloys Iron with Coal into Cast Iron. Carry it by
  sneak-using with an empty hand, and hold use on a mould to pour.
- Ingot, Plate, Vessel, Frame and Pipe Moulds: placeable blocks filled from a Crucible, tap, pipe or Spout.
- Smeltery: a 2x2x2 lava-fuelled furnace that melts eight items at once, alloys molten metals
  (`spicedcider:smeltery_alloying`) and melts metals too hot for a Crucible (`spicedcider:smeltery_melting`).
- Cast Iron Vessel, Cast Iron Frame and Lead Pipe castings. The Vessel Mould casts a bucket from 750 mB of molten tin.
- Stirring a Basin with a Manual Labour ladle runs Create mixing recipes by hand, except superheated recipes and
  `spicedcider:mixer_only`.
- Potion brewing in a Basin, by hand or with a Mechanical Mixer, including splash, lingering and tipped arrows.
- Basins of water wash dyed and labelled items like a water cauldron.
- Pointed Dripstone and Crying Obsidian drip into Basins and other fluid containers. Water dripping into a heated Basin
  leaves Salt.
- Campfires Heat Basins option (off by default).
- Bucket subclasses (such as spring water) can fill and empty Basins and tanks.
- Ponders for the Crucible, Smeltery, basin brewing and stirring, and dripstone lava and salt farms.
- EMI categories for Basin Brewing and Basin Stirring.
- Maize Batter (with Bountiful Fares).
- Spring Pools: small spring water pools on mountainsides (with Spelunkery).
- Tree bark: stripping blocks in `spicedcider:drops_bark_when_stripped` drops bark, and bark restores them.
- Dead Branches, and dead desert trees with Upgrade Aquatic (`deadTrees`).
- `spicedcider:stripped_driftwood` feature.
- Rich Gravel recipe; placed Rich Gravel drops itself.
- Straw golems harvest sugar cane, trellis and rope crops, and blocks in `spicedcider:straw_golem_crops`.
- Enchantments: Vitality, Reach, Volley, Faster Attacks, Bracewalk, Guard Break, Soulbound, Seeking, Trueshot, Quick
  Draw, Cavalier, Straight Shot and Displacement (only where a pack adds them).
- Beastly, Otherworldly, Pulling and Silent enchanting tablets (with Modest Magic).
- Tool stats can set attack damage per item (`attack_damage`).
- Stuck Arrows feature: arrows stay stuck in players and mobs until pulled out (off by default).
- Options, all off by default unless noted:
    - Fixed Horse Stats
    - Quark stools as Create seats for mobs
    - Faster stamina recovery while sitting with Personality
    - Bundle Capacity (default 64)
    - Dark Mushrooms
    - ParCool double-tap Crawl and Dodge on shared keys
    - Jade tooltips only through a spyglass or monocle
    - Disable Personality's crawl
    - Frosted Leaves (`spicedcider:whitens_in_snowfall`, tints from `assets/spicedcider/leaf_tints.json`)
    - Auto Smelting for netherite tools
    - Step Up, with a per-player toggle replacing Auto-Jump
    - Sneak Up on Rabbits
    - Turn Inventory Model
    - Bottles Return From Crafting
    - Witch Stew Pots Use Basins
    - Jack-o'-Straw Rotation
- Change Stance key (default C, with Personality).
- The spyglass key works with a spyglass in a bundle or worn backpack.
- Map Atlases and items in `spicedcider:ticks_in_worn_backpack` work inside a worn backpack.
- Cavalier also speeds up your mount.
- Immersive Overlays clock shows cloud cover.
- Names for `c:molten_*` and a few item tags; EMI hides internal Spiced Cider tags.

### Changed

- Retextured cobbled stones, and retouched mossy, cobbled brick, pillar, tile and Dimstone textures.
- Molten metal, resin, resin oil, maple syrup and latex buckets are tin coloured.
- Cast Iron Sheets are cast in a Crucible.
- Tapping and weeping obsidian scenes show a Basin.
- `fruitTrees` is split into `cacaoTrees` and `pearTrees`.
- Calmer Herd Panic also shortens Big Brain herd fear to 10 seconds.
- The Sulfur Torch recipe fits in the inventory grid.
- Picture Mode Clouds is now Picture Mode Fog.
- Anvil smithing has its own EMI category.
- Mechanical Saws no longer break blocks and also process Woodworks sawmill recipes.
    - Its tree-cutting ponders are hidden.

### Fixed

- Servers no longer kick everyone after a smithing, casting or mixing recipe's result is removed mid-session.
- Blueprint falling blocks no longer float client-side with Singleplayer Jitter Fix.
- Inline Tooltips shows percentage attribute bonuses correctly.
- Deployers on a workstone keep their tool when it runs empty.
- Plants under Snow Real Magic snow can be scanned into the Field Guide.
- Voxy no longer freezes when its renderer reloads.
- Drinking Dimensional Tears from a lunch basket no longer destroys the basket.
- Lily pads and undyed Explorer's Tents are no longer see-through in inventories.
- Resin, resin oil, maple syrup, latex and molten metal buckets are tagged `c:buckets`.
- Brushing no longer kicks players from servers with Sage Brush.
- Fixed a rare crash when an entity is removed while rendering.
- Texture sampling errors go to the log instead of the console.
- Bountiful Fares ceramic dyeing no longer blocks two-dye recipes.
- Unlit Caverns & Chasms sparklers no longer spark in hand.
- Offgrid wall signs on stairs no longer snap down and back.
- Mushroom colonies count as shears blocks.
- Dying in an explosion while carrying a gravestone leaves a grave.
- Fixed a breeding crash with Modulation and Lithium.
- Modded shears count in loot tables that check for vanilla shears.
- Bonemealing a full Environmental flower bed spreads that flower.
- Slime Time recipes no longer show air on Create pages.
- Items in a Basin show through its fluid.
- Picture Mode Fog no longer leaves a blocky edge at the loaded chunks.
- Servers no longer crash when a hit breaks a horse's armor.
- The Supplementaries ash EMI page shows a fire instead of a stretched line.

### Removed

- Create molten metal mixing and compacting recipes.
- Cast Iron forging, pressing and workstone recipes.
- Toil and Trouble integration.
- Cauldron mixing (`spicedcider:cauldron_mixing`), cauldron stirring, and the modded cauldrons.
- Dripstone farm, salt spikes and cauldron brewing ponders.
- EMI Discovery index-only mode and advancement unlocks (built into EMI Discovery 2.2.0).
- NexusLib cape save workaround (fixed in NexusLib 1.2.1).
- Lodged integration (replaced by Stuck Arrows).

## [2.2.1] - 2026-11-17

### Fixed

- Controlify: opening a profile's settings with no active controller no longer crashes.
- Non-Suffocating Leaves off now keeps each leaf block's own suffocation and view-blocking rules instead of the generic
  full-block rule.

## [2.2.0] - 2026-11-17

### Added

- Option to stop hammers mining blocks at pickaxe speed or harvesting pickaxe blocks (off by default).
- Lights hung from Reconnectible Chains chains and ropes take their Polytone coloured light (off by default).
- Lanterns, banners and buntings hung from Reconnectible Chains chains and ropes sway in the wind.
- Cobbled bricks and mossy cobbled bricks, with stairs, slabs and walls, for every Stoneworks and Cider Core cobbled
  stone, plus mossy cobbled deepslate bricks.
- Fireflies give off light when held (LambDynamicLights).
- More lanterns can hang from Reconnectible Chains chains and ropes.

### Changed

- Mossy cobbled stones use vanilla-style moss.

### Fixed

- Farmer's Delight style foods that also set a vanilla bowl return gave back two bowls when eaten from a stack.
- Smooth Animations no longer crashes on launch alongside Upgrade Aquatic.
- Fixed a crash when Simple Voice Chat reconnects while another player's name tag is on screen.
- With Raised installed, Quark's hotbar switcher only lifted Vanilla Backport's locator bar.

## [2.1.0] - 2026-11-16

### Added

- Gravestones: carry one and, when you die, your items and experience go into a grave that anyone can open.
- Option to show advancement chat messages only to the player who earned them (off by default).
- EMI Discovery index-only option, where recipe and usage pages always show every item (off by default).
- EMI Discovery advancement unlocks: `config/spicedcider/index_unlocks.json` reveals groups of items when an advancement
  is earned and can hide Reliable EMI's creative tabs until one is (off by default).
- Option to show Spelunkery's rough diamond and emerald polishing on the regular grindstone in EMI (off by default).
- `tool_stats.json` armor entries accept `defense` (per piece) and `toughness`.
- Sporals, flowering mobs that follow other monsters and give them speed and strength (off by default). Ported from
  Adapted Mobs.
- Option to show your graves on Vanilla Backport's locator bar (off by default).
- Option for Adapted Mobs Leapers to deal less explosion damage (off by default).
- Option to show Chalk's new-symbol message above the hotbar instead of in chat (off by default).
- Option to pull Lodged arrows out of tamed animals.
    - Looking at an arrow outlines it with its removal chance, and right-clicking pulls it (off by default).

### Fixed

- Respawn anchors no longer show the crying obsidian tooltip line from Dimensional Tears.
- Falling snow layers no longer lose snow or leave ghost blocks when Personality and Snow! Real Magic are both
  installed.
- The disconnect screen no longer pushes the Back button off-screen when a server sends a long message, and Esc now
  returns to the server list.
- Removed a startup error from Controlify's FancyMenu action.
- Vanilla Backport's locator bar now hides with F1.
- Held blocks that borrow another block's Polytone light colour, like the redstone lantern, now glow in that colour.
- World Host popups no longer show a raw web page when its server is down.

### Removed

- The Snowy Spirit glow light fix, now included in Snowy Spirit.

## [2.0.0] - 2026-11-16

### Added

- Rich gravel: generates in gravel patches and drops 2-3 flint (more with Fortune).
- Placed sticks:
    - Sneak and use a stick on the ground to lay it down. Sticks generate scattered on forest floors.
- `spicedcider:field_guide_scan` advancement trigger, fired by a successful Field Guide scan.
- Picture Mode clouds: everything past the loaded chunks is covered by drifting clouds while Picture Mode is open.
- Added Foliage Sway (Where Winds Blow) and Godrays (Sunbathing Godrays) toggles on the Video page.
- Added a Footsteps volume slider (Presence Footsteps) under Audio > Volume.
- Hide Armor Bar option (off by default) removes the armor bar from the HUD.
- Tree Chopping Stamina option (off by default): each Treeliable chop costs Modest Meals stamina.
- `spicedcider:workstone_process` advancement trigger, fired when an item is processed on a Manual Labour Workstone.
- Small Hides can be cured on the Tanning Rack.
- `spicedcider:campfire_lit` advancement trigger, fired when a player lights an unlit campfire by any means.
- Diamond Sheet, pressed or hammered from a Diamond.
- Calmer Herd Panic option (off by default): Big Brain herd panic runs at a normal panic speed.
- Matching Held Light Colours option (off by default): held and dropped light-giving blocks use their placed Polytone
  light colour, sized by LambDynamicLights.
- Mint Seeds and a Mint crop (with Cultural Delights): grown plants can be picked for Mint repeatedly.
- Urn Loot EMI category (off by default) showing what Supplementaries urns can hold.

### Changed

- Hanging fruit (Bountiful Fares fruits, pears, avocados) swing from their stems in the wind like lanterns (Swaying
  Hanging Fruit option, on by default; needs Wind).
- Leaves drop sticks more often, and hanging wisteria and willow leaves drop them too.
- The shape wheel now shows a mouse cursor you can point with, and it animates smoother.
- Leaves cleared by Treeliable tree felling no longer drop sticks.
- Cast Iron ingot forging now gives 4 ingots.
- The Tanning Rack cures in one minute, and a Hide gives 4 Leather (Hoglin Hide 6).
- Grappling hooks are made from iron instead of copper.
- Tide's "When Applied" tooltip line is followed by an indented effect line.
- Copper javelins are made at a crafting table instead of the Forge.

### Fixed

- Players and the world spawn no longer spawn on top of leaves (No Leaf Spawns option, on by default).
- Bowls (and other containers) left over after eating now stack with regular ones when a mod changes their stack size.
- NexusLib cape changes no longer throw errors on dedicated servers.
- Picture Mode with Sodium: terrain no longer goes missing when panning or zooming, or behind hills from the player's
  point of view, and Sunbathing's godrays, lens flare and depth of field are turned off while it's open.
- Startup no longer crashes with Ecliptic Seasons installed.
- Bundles hold at most 64 items when a mod raises stack sizes.
- Shift-clicking a crafting result in the inventory while wearing a backpack crafts the full stack again.
- Broken copper tools look fully oxidized instead of brand new.
- Copper javelins match the other copper tools.
- Coarse Dirt can be tilled into Dirt with a hoe even when a block sits on top of it.
- The Tanning Rack item model no longer shows a hide.
- Dynamic Crosshair no longer flashes the incorrect-tool marker the moment a block breaks.
- Tools and armor whose repair ingot was removed by Reliable Remover can be repaired with any ingot in the matching
  `c:ingots` tag.
- Fixed the locator bar markers drawing behind the locator/experience bar.
- Fixed a ghost crate staying behind after catching a crate while fishing (Smooth Animations).
- Polytone torch glows no longer drift in the wind.****

## [1.13.5] - 2026-11-15

### Fixed

- The game no longer crashes on macOS while the Drippy early loading screen is showing.

## [1.13.4] - 2026-11-15

### Fixed

- Mobs, items and particles now fade into the distance fog properly while far terrain is still generating, instead of
  standing out brightly.

## [1.13.3] - 2026-11-15

### Added

- Resource pack downloads on launch.
    - Packs listed in `config/spicedcider/resource_pack_downloads.json` are fetched from Modrinth during loading when
      missing or outdated.

### Fixed

- Better Cloud Shadows no longer draws cloud shadows over the distant-terrain fog while far terrain is still generating.

## [1.13.2] - 2026-11-15

### Added

- Puffball Mushroom Crate (from Abundant Delight, by Magafin), when Abundant Atmosphere is installed.

## [1.13.1] - 2026-11-14

### Fixed

- Distant terrain on servers now reappears after joining from a new install, by a different server address, or after
  clearing Voxy's cache.

## [1.13.0] - 2026-11-14

### Added

- Video settings now have a Particles group for toggling splashes, waterfalls, ripples, bubbles, falling leaves, pollen,
  embers, cold breath and other ambient particles.
- Accessibility > Motion now has a Screen Shake toggle.
- Mining an ore now also drops the stone it's in, such as deepslate, netherrack, tuff, or basalt (Stone from Ores
  option).

### Fixed

- The No Man's Land settings now appear together in one group instead of two.

### Changed

- Underwater vents now give off thicker, taller plumes of smoke that billow, swell, and drift as they rise.

## [1.12.0] - 2026-11-13

### Added

- A built-in wind system *(off by default)*.
    - Wind direction, strength and gusts are shared by all players and follow the weather.
    - Particles drift with the wind outdoors, and specks of grass, dust, sand and snow blow off exposed ground.
    - Integration for Cirrus clouds, Where Winds Blow foliage, Amendments hanging blocks, Chimes, Particle Rain,
      Particular leaves, and Reliable Gliders.
    - Create windmill bearings turn faster in strong wind and slower in calm air.
    - Supplementaries wind vanes point with the wind and give a redstone signal for its strength.
    - Adds the `/wind` command.

### Changed

- Netherite Sheet and netherite wolf armor are netherite coloured by default instead of red.
- Hanging blocks and wind chimes no longer need Living Wind to move in the wind.
- New Tanning Rack model and textures.

### Fixed

- Both halves of a Tanning Rack now update together when a hide is put on, rubbed, or taken off.
- Drips from a curing hide on the upper half of a Tanning Rack now fall to the ground instead of stopping midair.
- The Voxy Fog Start setting now works with Cirrus or No Man's Land installed.
- Fixed recipe loading errors for the sulfur sconce and the sulfur and glowlight candle holders when Supplementaries
  isn't installed.

### Removed

- Removed Living Wind integration.

## [1.11.0] - 2026-11-13

### Added

- Molten metal fluids and buckets for Copper, Tin, Lead, Gold, Silver, Bronze, Rose Gold, Electrum, Iron, Cast Iron,
  Steel, Netherite, Necromium, Prismarite and Valkyrium.
- Create recipes for melting ingots and ores, casting ingots and mixing alloys from molten metal.
- Placed molten metal burns anything it touches and hardens into its storage block when it meets water.
- Dispensers can pour Latex, Resin, Maple Syrup, Resin Oil, and molten metal buckets.
- Cider Core now includes Roxy, so Voxy runs on NeoForge without installing Roxy separately.
    - It only turns on when Voxy is installed, and is disabled if Roxy itself is installed.

### Fixed

- Fog inside modded fluids is no longer replaced by the LoD fog.
- Falling onto Snow! Real Magic snow inside an Offgrid block no longer crashes the game.
- Crash with Connectible Chains 2.5.1.
- Clutter No More's shape indicator shows in EMI again when its config option is on.

## [1.10.0] - 2026-11-13

### Added

- Tin, Lead, Rose Gold, Silver, Electrum, Netherite, Necromium, Prismarite and Valkyrium Sheets.
- Hammering recipes for Cast Iron, Bronze and Steel Sheets.
- Copper Javelins show patina as they wear.
- Worn Create copper diving gear uses resource-pack patina textures when present.
- Taking Leather off a Tanning Rack can grant an advancement.

### Changed

- Worn copper armor only swaps to a patina texture when one exists.

### Fixed

- Tanning Racks render transparent pixels as see-through instead of solid.

## [1.9.1] - 2026-11-12

### Added

- Tanning Rack now also takes My Nether's Delight Hoglin Hide, which cures into 3 Leather at once.
- Bonded Hide and Bonded Hoglin Hide (with Quark; Hoglin also needs My Nether's Delight): storage blocks of 9 hides,
  matching Quark's Bonded Leather.

### Changed

- The Tanning Rack inventory icon is now a 3D model of the rack.

## [1.9.0] - 2026-11-12

### Added

- Hide: raw animal skin, tanned into Leather.
- Tanning Rack: a two-block-tall frame. Stretch a Hide on it, rub in Tree Bark, and it cures into Leather. Has its own
  Tanning category in EMI.
- Mournful and Cheerful Clay Statues (with No Man's Land): offer one to the Friend Moon and he makes it rain or clears
  the sky.

## [1.8.1] - 2026-11-12

### Added

- Tin Can: left behind when a Can of Bait is opened.

## [1.8.0] - 2026-11-12

### Added

- Grub, Minnow and Firefly: new fishing baits for Tide.
- Traveler's Pouch, Witch's Pouch, and Can of Bait (pretty shamelessly ripped off of Raspberry Flavoured).
- Biomes in the `spicedcider:has_thick_fog` tag are filled with close fog in the biome's fog colour. Biomes also in
  `spicedcider:has_glowing_fog` keep a visible tint in the dark.
- Field Guide shows each Slime Time slime colour dropping its own colour of slimeball.
- Softer Blindness and Darkness option: Blindness fog reaches farther and the Darkness pulse is weaker.

### Changed

- LoD edge fog only closes in toward the side where terrain is still ungenerated.

### Fixed

- EMI structure loot now includes loot placed through structure feature placeholders.
- Fire Strikers are now used up when lighting campfires, candles, and candle holders, and count for item-used-on-block
  advancements.
- Broken hoes and shovels no longer till, make paths, or harvest crops and grass in an area.

### Removed

- Fancy Menu symlink path workaround, fixed natively in Fancy Menu 3.10.0.

## [1.7.2] - 2026-11-11

### Changed

- Lowered the required NeoForge version to 21.1.166.

## [1.7.1] - 2026-11-09

### Fixed

- Fixed a crash with Offgrid 1.0.6.

### Added

- Re-added Incremental Mining integration.

## [1.7.0] - 2026-11-08

### Added

- No Man's Land taps can be opened and closed with redstone (Redstone Taps option, off by default).
- No Man's Land taps pour to and from everything a Supplementaries faucet can, such as jars, beehives and modded
  cauldrons, can hang on jars, and show a stream of liquid while pouring (Taps Pour Any Fluid option, off by default;
  needs Supplementaries).

### Removed

- Removed Incremental Mining integration.

## [1.6.3] - 2026-11-07

### Added

- Custom Window Icon option (off by default).

### Fixed

- Compatibility with Vista 5.6.5 and Offgrid 1.0.5.

### Removed

- Mirror update rate, idle rate and frame budget for Vista (now native).

## [1.6.2] - 2026-11-05

### Fixed

- Tag entries are now optional.

## [1.6.1] - 2026-11-05

### Fixed

- Fixed Netherrack block variant textures.

## [1.6.0] - 2026-11-05

### Added

- Seed Pouch, a found pouch that spills out a handful of seeds when used (needs Quark)
- Elderberry and passion fruit crates
- Copper, rose gold, silver, electrum and necromium javelins (with Modest Mining)
- Armor trim materials: cast iron, bronze, steel, rose gold, electrum, lead, prismarite, valkyrium, cinnabar and pearl
- Stairs, slabs and walls for chocolate, coarse silt, crying obsidian, citrine, molten nether bricks, rose quartz
  tiles, sanguine, turtle scute and snail shell, plus walls for lunar, solar and stellar tiles and midori
- Cacao and pear leaves can be composted
- The Farmer's Delight stove is shown as a campfire cooking workstation in EMI
- Geodes can be cracked open with a hammer on a Manual Labour workstone

### Changed

- Explorer maps are named after the area they lead to (Campsite, Deep Dark, Desert, Underground, Reef and Portal
  Explorer Maps)
- Gold candle holders are now Glowlight and Sulfur Bronze Candle Holders
- Ruined pages can be found in more chests, including mineshafts, shipwrecks, and igloos
- Ocean monument chests can hold a trim template

### Fixed

- Avocado trees now generate with Cultural Delights installed
- Hanging avocados, hanging pears and flowering avocado leaves now drop their fruit, sapling and leaves
- Avocado, pear and cacao logs and wood can be stripped with a knife on a Farmer's Delight cutting board

### Removed

- Golden brick wall
- Creaking eye particles

## [1.5.1] - 2026-11-05

### Fixed

- Broken brushes can no longer brush armadillos.
- Broken shears can no longer remove wolf armor.
- Broken flint and steel can no longer ignite creepers.

## [1.5.0] - 2026-11-04

### Added

- Cacao pods: breaking or picking a ripe pod gives a Cacao Pod, which is cut into cocoa beans on a Farmer's Delight
  cutting board (or crafted, without Farmer's Delight)
- Pale pumpkins, pale roses, pale bushes, and tall pale bushes, which grow in pale gardens (with Vanilla Backport)
- Carved pale pumpkins, and snow golems built with one keep a pale head
- Pale jack o'lanterns in every torch variant: plain, soul, redstone, sulfur, cupric (with Caverns & Chasms) and
  glowlight (with Infernal Expansion)
- Tall flowers (rose bush, peony, lilac, sunflower, pitcher plant), pale plants, and cactus flowers (with Vanilla
  Backport) can be placed in flower pots
- Sulfur fire: fire lit on sulfur burns blue. Standing in sulfur fire, or eating food cooked on a sulfur campfire,
  causes nausea
- Sulfur versions of other mods' fire blocks:
    - Supplementaries sconces and candle holders (plus Supp Squared's gold holders)
    - Caverns & Chasms braziers
    - Autumnity large jack o'lantern slices
    - Environmental dwarf spruce torches
    - Buzzier Bees candles and candle cakes
    - Amendments skull candles
- Glowlight candles and candle cakes, with candle holders and skull candles (with Infernal Expansion and Buzzier Bees).
- Option to let broken tools still cut on Farmer's Delight cutting boards *(off by default)*
- Creaking eye particles under pale hanging moss in the dark (with Vanilla Backport)
- Creakings are faster and harder-hitting (with Vanilla Backport) *(off by default)*
- With Tiny Takeover Backport:
    - Sniffers can dig up golden dandelions
    - Golden dandelions give off golden specks
    - Growing babies follow players holding a golden dandelion *(off by default)*

## [1.4.3] - 2026-11-04

### Fixed

- Broken tools can no longer be used on Farmer's Delight cutting boards, or on Manual Labour workstones, mortars, and
  basins.

## [1.4.2] - 2026-11-03

### Fixed

- Fixed fire striker not taking durability in certain actions with NML.

## [1.4.1] - 2026-11-03

### Fixed

- Bark from trees now only drops in survival.

## [1.4.0] - 2026-11-03

### Changed

- Many more Spiced Cider-specific changes are now options and off by default.
- The Compatibility page of the config screen is grouped by mod, and only shows mods that are installed.

## [1.3.0] - 2026-11-02

### Added

- Added EMI categories for sluicing, piglin bartering, sniffing, archaeology, and structure loot.
- Each extra EMI category (tree tapping, sluicing, bartering, sniffing, archaeology, structure loot) has its own option,
  off by default.
- Added the Sulfur Caves Rework option (off by default).

### Fixed

- Fixed modded chests without an item handler (such as Every Compat chests) not working with Create funnels and other
  item transfer.

## [1.2.3] - 2026-11-02

### Fixed

- Fixed Vista breaking Mini Music Tweaks pause menu music unpausing.

## [1.2.2] - 2026-11-02

### Fixed

- Fixed a startup crash when Slime Biome, Clayworks or Stoneworks loaded after Cider Core.

## [1.2.1] - 2026-11-02

### Added

- Added Clayworks Concrete slabs/stairs.

### Fixed

- Fixed Advancement Plaques crash.
- Tide spawn egg changes are now disabled by default.

### Removed

- Removed colored concrete stairs/slabs (Vanilla Backport already covers them).

## [1.2.0] - 2026-11-02

### Added

- Added config for Clutter No More shape wheel changes.
- Added various mod integrations for Dynamic Crosshair.

## [1.1.3] - 2026-11-02

### Fixed

- Fixed crash when Brick and Mortar but not Vanilla Backport is installed.

## [1.1.2] - 2026-11-02

### Fixed

- Added palisades to building blocks tab.
- Keybinds are now only removed with the custom options screen enabled.
- Fixed Tide spawn eggs turning black.

## [1.1.1] - 2026-11-02

### Fixed

- Fixed creative tab crash.

## [1.1.0] - 2026-11-02

### Changed

- Most options are now configurable.
- More invasive options are now disabled by default.

### Fixed

- Further performance improvements for Vista mirrors.
- Fixed hard dependency on EMI.
- Fixed loot tables breaking without Tide.

## [1.0.0] - 2026-11-01

- Initial release.