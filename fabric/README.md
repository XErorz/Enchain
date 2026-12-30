# EnchainSMP Fabric port

Minecraft Java Edition 1.21.11, Fabric Loader 0.18.1+, Fabric API 0.141.1+1.21.11 and Java 21.

## Install

1. Install Fabric for Minecraft 1.21.11.
2. Put the Enchain JAR and Fabric API JAR in the mods folder. For multiplayer, install on the server and on each modded client.
3. Start the game or server using the Fabric profile.

Efficiency and Quick Charge together give immediate full-strength melee attacks, including when both are on the same held item. Vanilla target damage immunity still applies.

Use an anvil to put enchantments on any item and combine matching levels. Different items may carry identical enchantments. Enchanting tables are disabled. Hold a dragon egg in the main hand and an item in the offhand, then right-click to choose an enchantment.

`/roll` or `/roll 1` costs 1 XP level and puts a random level I enchantment on the item in your main hand. `/roll 2` to `/roll 5` cost that many levels and apply that level. Curses are left out, and a level only rolls enchantments that normally reach it. Creative players roll free.

Lure on a fishing rod is a grapple hook: cast at a block, then reel in to fly there. Lure on another held item is a magnet: it draws in dropped items, and pulls players and mobs while you sneak.

There are no timed rolls, global enchant claims, or deathbans. Custom ability cooldowns have been removed. Infinity preserves totems and items consumed through the normal item-consumption hook, including food and most placed blocks. Shulker boxes remain excluded to avoid duplicating inventories.

## Implemented

Unrestricted anvil combinations, same-enchantment upgrades up to the item format's 255 limit, the dragon egg selector, off-slot passive attributes, extra Protection health, attack speed, custom combat and projectile effects, Infinity totems and consumption, Infinity crossbow ammunition, Efficiency ranged bursts, Riptide, Loyalty throwing, Lunge, native Wind Burst particles, sound and knockback for armor and Riptide collisions, mace landing feedback, shield Piercing, fishing-rod Knockback, boat Frost Walker, Lure, shared Mending, Binding, Density stomps, Multishot TNT and mob-drop bonuses, and PvP held-item enchant splitting.

## Known differences

This is a source-level reimplementation of the supplied Paper plugin. It has not been playtested in a running world. Some edge cases and effects still differ. Throwable Multishot now creates spread copies for standard throwable-item projectiles. Other projectile types can still differ from the original. Fishing-rod effects use the rod currently held when the hook lands. Some vanilla item behavior and cooldowns still apply. Wind Burst armor and Riptide behavior have passed class-loading checks, but still need in-world visual testing. The original Paper configuration and commands are not supported. The v8 changes (/roll, Wind Burst launch, egg picker, Lure) have not been compiled or playtested yet.

## Multi Use

Choose Multi Use from the dragon-egg enchant menu and put it on an item. Hold that item in your main hand.

- **X** activates the selected ability.
- **Shift + X** cycles Riptide, Throw and Spear Charge.
- Change the key under Controls → Enchain.

Riptide launches you with a spin attack and refuses activation while burning. Throw launches the held item and uses Loyalty-style return. Spear Charge uses the native spear hit calculation for a short charge while preserving the held item. Modes reset when you disconnect. Install this mod on both the client and server.

The custom enchantment definition passed Minecraft's data parser. The key controls and abilities still need in-world testing.

## Example combinations

See BUILD_GUIDE.md for example combinations and their intended behavior.

## Build

Install Java 21. Run `gradlew.bat build` on Windows or `./gradlew build` on macOS/Linux. The remapped mod is in `build/libs`. The first build downloads Minecraft and Fabric development dependencies.

Original plugin author as listed in plugin.yml: SWKGAMING_.





