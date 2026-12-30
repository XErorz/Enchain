# Enchain build guide

These are combinations to try in this Fabric port. Each entry describes the intended game behavior. Visual timing and interactions still need in-world verification.

| Build | Enchantments | Interaction |
| --- | --- | --- |
| Slam boots | Density on armor | Land after a fall to damage nearby living entities. A successful stomp cancels the fall. |
| Burst boots | Wind Burst on armor | Sneak while airborne for a gust and upward launch. |
| Riptide trident | Riptide + Wind Burst | Charge the trident in water or rain. A spinning collision triggers a gust. |
| Falling mace | Density + Wind Burst | Falling hits gain smash damage and launch you upward for another attempt. |
| Riptide mace | Riptide + Density + Wind Burst | Right-click to launch when not burning, then aim for a falling smash. |
| Burst bow | Efficiency + Flame + Fire Aspect | Efficiency queues extra shots. Both fire enchants extend burning on a hit. |
| Explosive arrows | Blast Protection + Channeling + Wind Burst | Projectile impacts can cause explosions, lightning and gusts. Explosions may damage terrain. |
| Returning item | Loyalty + Power + Punch | Throw a supported non-block item and recover it. Power and Punch affect the hit. |
| Throwing spread | Multishot + Wind Burst on snowballs | Throw copies in a spread, with gusts on impact. |
| 1.8-style PvP | Efficiency I + Quick Charge I on the same held item | Every melee hit uses full attack strength immediately. Armor can also supply either enchant. Vanilla target damage immunity still applies. |
| Health gear | Protection on armor or offhand | Adds two health points per enchantment level. |
| Infinite supplies | Infinity on consumables or totems | Supported consumption hooks retain the item. Container blocks have exceptions. |

## Research references

- Original recreation's effect descriptions: https://modrinth.com/mod/enchain-smp
- Minecraft's mace and Wind Burst behavior: https://feedback.minecraft.net/hc/en-us/articles/27547857163917-Minecraft-Java-Edition-1-21-Tricky-Trials
- Video descriptions showing example concepts: https://www.youtube.com/watch?v=OpvD_L-Vh30 and https://www.youtube.com/watch?v=KhdE4QWxDsA

Video descriptions are insufficient to establish exact mechanics. The supplied plugin's source and configuration were used for implementation details.


## Multi Use

Put Multi Use on a held item. X activates the selected mode. Shift+X cycles Riptide, Throw and Spear Charge. The key is configurable in Controls. In-world behavior remains untested.

