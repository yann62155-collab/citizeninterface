# Citizen Interface

HUD médiéval pour le serveur Citizen — NeoForge 21.1.215 / Minecraft 1.21.1 / Java 21.

Remplace : barre d'objets, vie, faim (ou vie de la monture), armure, air, barre et niveau d'XP,
saut à cheval, nom de l'objet tenu. Le reste (effets, chat, Tab, boss, autres mods) n'est pas touché.

- Mod **client** : le serveur ne l'exige pas (displayTest IGNORE_ALL_VERSION), il peut être distribué par Citizen Updater.
- Les joueurs console (Geyser) gardent leur HUD Bedrock.

## Commandes (côté joueur)
`/interface medieval` · `/interface classique` · `/interface chiffres` · `/interface romains` · `/interface degats`

Réglages aussi dans Mods → Citizen Interface → Config, et dans `config/citizeninterface-client.toml`.

## Compilation
GitHub Actions (`.github/workflows/build.yml`) : chaque push sur `main` publie le .jar en Release.
