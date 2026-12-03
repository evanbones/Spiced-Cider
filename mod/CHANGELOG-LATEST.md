### Added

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
- Cartographer's Quills search a whole structure family (any abandoned camp, any shrine tier, etc.) and pick the nearest.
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

### Changed

- Map in a Bottle gives a random Overworld Cartographer's Quill from the generated list, plus `#spicedcider:map_in_a_bottle_extras` (mineshafts) and `#spicedcider:map_in_a_bottle_common` (buried treasure, ruined portals, weight 3); No Man's Land meeting point is in `pathfinder_excluded`.
- Catwalks renamed to Platforms.
- Ledge climbing costs half a stamina bolt.
- Explosions put out No Man's Land torches again.
- Dragging the inventory player model turns it the way you drag.
- Skeleton Tactics no longer speeds up skeletons' shots up close.
- Pulled-out arrows go into a quiver first.
- All hanging lanterns sway with Where Winds Blow.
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

### Fixed

- Generated per-structure Cartographer's Quills appear in the Tools & Utilities creative tab and are named "<Structure> Explorer Map".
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

### Removed

- Non-suffocating leaves, no leaf spawns, localized boss sounds, private advancement messages, hidden own effect
  particles, and the chest-while-targeted reach check moved to Modulation.
