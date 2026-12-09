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
- `spicedcider:no_structures` biome tag that stops structures generating, with a `spicedcider:ignores_no_structure_biomes` structure tag for exceptions.
- Channels Hold Water option: Spelunkery channels and sluices properly hold water, lava, or spring water.
- Ponder scenes for Spelunkery channels and channel sluices.
- Gentle Water Currents option: loose items drift slowly down the middle of flowing water (off by default).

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
- Iceberg and Big Water crashing with Sodium 0.8.14.
- The Wolf of Haul Street not granting when the chest is added to the sled after the puller is leashed.
- Jade harvest tool icons showing removed vanilla tools instead of flint, copper and steel ones.
- Client crash from block entities in old chunks still ticking after a long-distance respawn or teleport.

### Removed

- Manual Labour mortar goggle, millstone goggle, workstone deployer and dispenser mixins (now in Manual Labour; needs Manual Labour 2.7.0+).
- Glass Wind Bell "Customizable" tooltip line.
- Mineshaft entrances' own structure overlap check (Structurify's overlap prevention covers it).
- Encased fan hiding in the EMI haunting category.
