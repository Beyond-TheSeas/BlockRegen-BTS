# BlockRegen

Fork de BlockRegen (Aurorion, Wertik1206) pour Beyond the Seas. Dépôt : https://github.com/Beyond-TheSeas/BlockRegen-BTS Le plugin fait réapparaître les blocs minés selon des presets et des régions, avec des drops et des événements configurables.

Adaptations de cette copie :

- compatibilité MMOItems 4.7.3 sur Minecraft 1.12.2, sans MythicLib ;
- repousse des cultures 1.12.2 via les métadonnées de bloc ;
- compilation en Java 8.

La note d'origine en anglais est dans `README.upstream.md`. Le wiki amont reste [BlockRegen](https://github.com/Wertik/BlockRegen/wiki).

## Version

3.32.1-SNAPSHOT (`pom.xml`).

## Dépendances

Aucune dépendance obligatoire. Dépendances souples : Multiverse-Core, Residence, Vault, WorldEdit, Towny, Jobs, GriefPrevention, PlaceholderAPI, WorldGuard, Nexo, ItemsAdder, Oraxen, MythicMobs, MMOItems, EcoItems.

La compilation Maven vise Spigot `1.21.11-R0.1-SNAPSHOT` dans le pom parent, avec des modules de version séparés (ancient, legacy, modern, pink). Le comportement 1.12.2 passe par le module legacy.
