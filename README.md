# Citizen Interface

HUD médiéval pour le serveur Citizen — NeoForge 21.1.215 / Minecraft 1.21.1 / Java 21.

Remplace : barre d'objets, vie, faim (ou vie de la monture), armure, air, barre et niveau d'XP,
saut à cheval, nom de l'objet tenu. Ajoute une boussole avec la date du royaume en haut de l'écran.

Depuis la 1.2.0, tout suit le design system **Citizen HUD** (couleurs, mesures en pixels GUI, textures) :
- couleurs : `CitizenCouleurs.java` (mêmes noms que les tokens : `NUIT_950`, `OR_300`…) ;
- textures : `outils/generer_hud.py` → `assets/citizeninterface/textures/gui/sprites/hud/`
  (cadres et boutons en 9-slice, cases, jauge, icônes cœur/viande/bouclier/goutte, pièces, objets, sorts) ;
- liste des textures en Java : `HudSprites.java`.

Les autres mods Citizen peuvent réutiliser ces textures sans les copier (citizeninterface est obligatoire) :
`g.blitSprite(ResourceLocation.fromNamespaceAndPath("citizeninterface", "hud/cadre"), x, y, largeur, hauteur);`

Écrans d'inventaire au même style (parchemin, bois sombre, or) : inventaire, créatif (fonds, onglets, curseur),
coffres (1 à 6 rangées, tonneaux), boîte de Shulker, établi, four, haut fourneau, fumoir, distributeur/dropper, entonnoir.
Textures générées par `outils/generer_textures.py` (Pillow) dans `assets/minecraft/textures/gui`. Le reste (effets, chat, Tab, boss, autres mods) n'est pas touché.

- **Obligatoire** : le .jar va dans le dossier mods du serveur ET chez les joueurs (via Citizen Updater). Un joueur PC sans le mod est expulsé avec un message. Pas de retour au HUD classique.
- Les joueurs console (Geyser) gardent leur HUD Bedrock.

## Commandes (côté joueur)
`/interface chiffres` · `/interface romains` · `/interface degats` · `/interface boussole`

Réglages aussi dans Mods → Citizen Interface → Config, et dans `config/citizeninterface-client.toml`.

## Compilation
GitHub Actions (`.github/workflows/build.yml`) : chaque push sur `main` publie le .jar en Release.
Dépôt privé : Actions consomme des minutes GitHub payantes ; si le compte est bloqué (facturation), les builds
échouent sans démarrer. Rendre le dépôt public les rend gratuits. Sinon : `COMPILER.bat` sur PC.
