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
- Fireflies can be released as a swarm that glows and chirps at night, shown while holding fireflies, and Firefly Jars with Supplementaries.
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
- Options to show lodestones of carried bound compasses and Redomesticate pets with Collar Tags on the Vanilla Backport locator bar (off by default).
- Volumetric Fog setting: from Off to High in the graphics presets.
- tool_stats.json "mining_speed" section for per-block-tag mining speed multipliers.
- Bone Meal Sack, when Quark is installed.
- Adamantite Sheet, used by the Adamantite Fishing Rod and Pet Armor upgrades.
- Wayward Lantern Fog Radius option: placed Wayward Lanterns (Redomesticate) clear fog around them.
- Carts, Wagons, and Plows in every wood, pulled by a horse, donkey, or mule.
  - Carts haul two chests, or one double chest: right-click with a carried chest, or sneak and right-click with one in hand.
  - Wagons seat two, and mobs can climb in like they do with boats.
  - Plows till a strip three blocks wide and hold one chest or barrel.
  - Ponder scenes for all three.
- Ponder scenes for Item Drawers, the Item Drawer Distributor, Lead Weights, Fish Traps, Thermal Calcite, and Smoldering Basalt.
- Realistic Horses option: ridden horses are steered with left and right instead of the camera, turn gradually, trot by default, and gallop while you sprint.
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
