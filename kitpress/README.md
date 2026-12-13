# KitPress — Fabric 26.2

Press **V** to grant the configured kit.

## Requirements

- Minecraft Java Edition 26.2
- Fabric Loader 0.19.5+
- Fabric API 0.161.1+26.2
- Java 25
- Your stack-size mod, to support the 128 / 256 / 512 counts

## Install

1. Put `kitpress-1.0.0.jar` in your Fabric instance's `mods` folder.
2. Launch Fabric 26.2 and load a singleplayer world.
3. Press **V**. The key can be changed at Options → Controls → Key Binds → KitPress.

## Notes

- The inventory change is applied by the integrated server. It works in singleplayer and as a LAN host; it cannot grant items on a remote multiplayer server without server-side authorization.
- The Blast Protection IV helmet, leggings, and boots are equipped. The Elytra (Mending + Unbreaking III) is equipped in the chest slot.
- The Protection IV armor set remains in main inventory row 2. The Blast Protection IV chestplate is exclusively in hotbar slot 8; no duplicate chestplate is created.
- Main inventory row 2, slot 9 is intentionally empty because the Elytra is equipped rather than stored in the inventory. An Elytra and a chestplate cannot be equipped simultaneously.
- Before replacing the visible inventory, existing inventory, offhand, and worn armor are moved into empty Ender Chest slots; any overflow is dropped at your feet rather than silently deleted. Existing Ender Chest contents are never overwritten.
- Helmet extras: Respiration III and Aqua Affinity I. Boots extras: Feather Falling IV and Depth Strider III. All armor also receives Unbreaking III and Mending.
- Quick Charge V is written onto the bow as requested; in vanilla, Quick Charge is normally a crossbow enchantment and does not make a bow function as a crossbow.
- Both Wind Charge stacks are 512, matching the stack cap specified. The enlarged screenshot seems to show 512 and 544, but 544 conflicts with the stated 512 cap.
- All large counts rely on your stack-limit mod. The mod sets counts directly after constructing each ItemStack.

## Layout

Hotbar: 16 TNT Minecarts; Flint and Steel (Unbreaking III); Netherite Sword (Sharpness V, Mending, Unbreaking III); 256 Rails; Bow (Flame, Quick Charge V, Mending, Unbreaking III); Netherite Spear (Mending, Lunge III, Unbreaking III); 141 Firework Rockets; Blast Protection IV Netherite Chestplate (Unbreaking III, Mending); 128 regular Golden Apples.

Main row 1: Totems in slots 1–4 and 7–9; 512 Wind Charges in slots 5–6.

Main row 2: Protection IV Netherite Helmet, Chestplate, Leggings, Boots; 16 TNT Minecarts in slots 5–6; 61 Ender Pearls; 128 regular Golden Apples; Elytra (Unbreaking III, Mending).

Main row 3: 512 Arrows; Netherite Mace (Wind Burst I, Unbreaking III, Mending); 64 Ender Pearls; 16 TNT Minecarts in slots 4–6; 512 Firework Rockets; 296 Experience Bottles; last slot empty.
