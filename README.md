# DevToolPlugin – Aetherbinder Developer Weapon

DevToolPlugin introduces the **Aetherbinder**, a custom developer weapon designed as both a utility and a showcase of advanced plugin mechanics for Paper/Spigot servers.  
This tool provides players (or administrators) with a powerful blaze-rod item imbued with multiple unique abilities, each triggered through intuitive in-game actions.

---

## Overview
Upon using the `/giveDevTool` command, a player receives the **Aetherbinder**, a blaze rod forged with custom lore and a glowing name effect.  
When held, this weapon unlocks a suite of special abilities that blend movement, combat utility, visual effects, and disguise mechanics.

The plugin was created to experiment with **ability design**, **particle effects**, **event handling**, and **external API integration** (e.g., LibsDisguises and Citizens).

---

## Core Abilities

### 🌌 Astral Leap  
- Two-phase mobility skill: leap high into the air with slow falling, then slam into the ground on landing.  
- Includes optional **mid-air dash** toward a targeted location.  
- Deals knockback to nearby entities upon impact.  

### 🌪 Tornado Blast  
- Summons twin spiralling tornadoes that charge up before surging forward.  
- Knockbacks nearby entities as they move, while displaying swirling cloud/ash/crit particle effects.  

### 🎭 Disguise Mode  
- Activated by crouching while holding the Aetherbinder.  
- Uses **LibsDisguises** and **Citizens API** to:  
  - Disguise as nearby players.  
  - Disguise as Citizens NPCs.  
  - Disguise as nearby mobs.  
- Automatically strips equipment visuals to complete the transformation.  

### 🪞 Chrono Echo & Reality Stitch (conceptual abilities)  
- Echo: return instantly to a previously saved location.  
- Stitch: summon portal-like effects and sounds at a target block location.  

### ✨ Passive Trail  
- While holding the Aetherbinder, the player continuously leaves behind subtle enchanted particle trails.  

---

## Commands
| Command         | Description |
|-----------------|-------------|
| `/giveDevTool`  | Grants the Aetherbinder developer weapon. |

---

## Technical
- **Minecraft:** Spigot/Paper 1.21.1  
- **Language:** Java 21  
- **Build Tool:** Maven  
- **Dependencies:**  
  - [LibsDisguises](https://www.spigotmc.org/resources/libs-disguises.81/)  
  - [Citizens](https://www.spigotmc.org/resources/citizens.13811/)  

---

## Installation
1. Build the plugin with Maven (`mvn clean package`) or use the precompiled JAR.  
2. Place the JAR into your server’s `plugins/` directory.  
3. Install required dependencies (**LibsDisguises** and **Citizens**) if you plan to use disguise abilities.  
4. Restart the server and use `/giveDevTool` to receive the Aetherbinder.  

---

## Author
This plugin was developed by **Penta** and is shown here for demonstration purposes. Rights reserved.
