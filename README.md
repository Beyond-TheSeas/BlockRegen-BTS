# BlockRegen - BTS (Beyond the Seas Edition)

This is a customized version of the BlockRegen Spigot plugin, specifically modified for the **Beyond the Seas** Minecraft server.

## Key Modifications

* **Legacy MMOItems Support**: Backported and adapted to be compatible with MMOItems v4.7.3 (Minecraft 1.12.2) by removing modern MythicLib integrations and leveraging legacy NBT tag lookups.
* **Robust Crop Regrowth (Minecraft 1.12.2)**:
  * Replaced unstable class-based crop state checks with direct metadata retrieval (`block.getData()`), ensuring stable matching of fully grown wheat/carrots/potatoes/beetroots.
  * Added mandatory Spigot `state.update(true)` calls to ensure crop age (e.g., reverting to seeds) and block orientations are correctly persisted in the world.
* **Java 8 Targeting**: Configured to compile and target Java 8 runtimes.

---

## Original Wiki & Documentation

For general setup and configuration options, please refer to the [original BlockRegen wiki](https://github.com/Wertik/BlockRegen/wiki).

