# FK — Plugin Fallen Kingdoms (Minecraft 1.8)

Contexte de reprise de session. Toutes les etapes sont faites. Ce fichier contient les regles
decidees avec l'utilisateur et le plan de construction.

## Contraintes techniques

- Serveur cible : **Spigot 1.8.8**
- Machine : **Windows 11**. Zulu JDK 8 et Maven sont en version portable dans `tools/` (rien d'installe dans Windows)
- Dossier projet : `plugin/` = code, `server/` = serveur de test (hors git)
- `build.bat` : compile, installe le jar et relance le serveur. `server/start.bat` : lance le serveur seul
- `spigot-api` 1.8.8 : utiliser le depot `nexus/content/groups/public/`, `bungeecord-chat` manque dans `snapshots`
- Le serveur n'ecoute que sur ce PC (`server-ip=127.0.0.1`) ; vider cette valeur pour jouer depuis un autre PC
- L'utilisateur est debutant en developpement de plugins : chaque etape doit etre accompagnee
  d'une procedure de test en jeu.

## Regles du FK (validees)

### Equipes
- 4 equipes (couleurs)
- **Friendly fire ACTIVE**
- Pas de chat d'equipe
- Pas de glowing / vision a travers les murs
- Seule distinction visuelle : couleur du pseudo (tete + tab)

### Map
- Map **custom deja construite**, le plugin ne genere rien
- Les bases sont definies par commande : selection de 2 coins -> `/fk setbase <equipe>`
- Une base est delimitee en X et Z seulement, sur toute la hauteur du monde
- Spawn par equipe : `/fk setspawn <equipe>`

### Protections

| Zone              | Casser | Poser                                  |
|-------------------|--------|----------------------------------------|
| Sa propre base    | oui    | oui                                    |
| Base ennemie      | non    | **TNT uniquement**, a partir du jour 6  |
| Terrain neutre    | oui    | **TNT uniquement**, a partir du jour 6  |
| Nether / End      | oui    | oui                                     |

- Les **explosions TNT/creeper cassent les blocs normalement** -> seule maniere d'entrer chez l'ennemi
- **Briquet et seau de lave autorises** (pour allumer la TNT)
- Pas de muraille generee par le plugin, pas de chute de murs : les joueurs construisent la leur
- Coffres, portes, leviers, fours, etc. utilisables par tout le monde. Seul le lit ennemi est refuse

### Objectif
- Trouver la **salle des coffres** ennemie (coffres caches librement dans la base)
- Pas de nexus, pas de coeur, pas de bloc-objectif
- Quand une equipe est tombee : l'equipe victorieuse **choisit un joueur** a recuperer,
  le reste des joueurs s'arrange. **Geste manuel de l'admin** (`/fk pause` + reaffectation)

### Mort
- Respawn normal de Minecraft : au lit, sinon au spawn du monde. Le spawn d'equipe ne sert qu'au `/fk start`
- Mort Minecraft classique, le stuff drop
- Pas de mort definitive

### Nerfs
- Enchantements :
  - Protection III max sur **fer**, Protection II max sur **diamant**
  - Tranchant IV max sur **fer**, Tranchant III max sur **diamant**
  - **Fire Aspect interdit**
  - A appliquer a la table, a l'enclume et aux livres
- Potions : **toutes interdites sauf Speed I** (craft, brassage et consommation)
- **Pomme de Notch desactivee** (craft retire)
- **Pas de nerf de minerais** (map custom)

### Calendrier
- **1 jour FK = 1 jour Minecraft** (compteur incremente au lever du soleil)
- `/fk start` : teleporte tout le monde a sa base + met le temps a 0
- Jour 3 : **PvP**
- Jour 5 : **Nether**
- Jour 6 : **Assaut**
- Jour 8 : **End**

### Format
- **Une seule partie** supportee par le plugin (pas d'enchainement)

## Decisions prises

1. Terrain neutre : pose interdite, sauf TNT a partir du jour 6. Pose libre dans le Nether et l'End.
2. Coffres d'equipe : le plugin ne fait rien, les joueurs annoncent.
3. Avant le jour 3, les joueurs sortent librement de leur base.
4. Jour 6 : debloque uniquement la pose de TNT hors de sa base.
5. Un op en creatif ignore les regles, pour construire et administrer.
6. Le feu ne detruit pas les blocs d'une base : seules les explosions ouvrent un mur.
7. Table d'enchantement : le niveau est reduit au maximum autorise. Enclume : le resultat est refuse.
8. Le compteur de jours ne recule jamais tout seul, meme apres un `/time set`.

## Building plan

Chaque etape est compilable, testable en jeu, et ne depend que des precedentes.

### Etape 0 — Environnement
Installer Zulu JDK 8 et Maven. Monter :
- `fk-mc/plugin/` — projet Maven, dependance `spigot-api:1.8.8-R0.1-SNAPSHOT`
- `fk-mc/server/` — serveur de test (`eula.txt`, `online-mode=false`)
- `build.sh` — compile, copie le jar dans `server/plugins/`, relance le serveur

**Test :** le serveur demarre, connexion en 1.8.9 sur `localhost`, `/plugins` affiche `FK` en vert.

> Pour tester a plusieurs : `online-mode=false` permet de se connecter avec n'importe quel pseudo
> depuis une 2e instance (MultiMC/Prism) ou un autre PC.

### Etape 1 — Socle
Classe principale, `config.yml` (tous les jours/limites), systeme de messages prefixes,
commande `/fk` avec sous-commandes et autocompletion, sauvegarde de l'etat sur disque.

**Test :** `/fk` affiche l'aide, `/fk reload` recharge, une valeur modifiee dans `config.yml` se voit en jeu.

### Etape 2 — Equipes
4 equipes configurables, `/fk team set <joueur> <equipe>`, `/fk team list`, couleur du pseudo
(tete + tab), friendly fire actif, persistance.

**Test :** s'assigner a Rouge -> pseudo rouge dans le tab et au-dessus de la tete. Reboot -> toujours Rouge.

### Etape 3 — Regions de base
Outil de selection (hache en bois, clic gauche/droit = coin 1/2), `/fk setbase <equipe>`,
`/fk base list`, `/fk base tp <equipe>`, persistance des zones, affichage des limites en particules.

**Test :** selectionner une zone, `/fk setbase rouge`, `/fk base list` montre les coordonnees,
les particules dessinent le contour.

### Etape 4 — Spawns & lancement
`/fk setspawn <equipe>`, `/fk start` (tp chacun chez soi + temps a 0 + etat EN_COURS), `/fk stop`.

**Test :** 2 joueurs dans 2 equipes, `/fk start` -> chacun a sa base, le soleil se leve.

### Etape 5 — Compteur de jours & scoreboard
Jour FK = jour Minecraft. Scoreboard lateral : jour, equipe, phase, prochain evenement.
Titre + son a chaque nouveau jour.

**Test :** `/time add 24000` -> le compteur passe de 1 a 2 avec le titre. `/fk setday 5` force un jour.

### Etape 6 — Phases
Jour 3 PvP, jour 5 Nether, jour 6 Assaut, jour 8 End. Annonces automatiques.
`/fk pause` / `/fk resume` (fige le temps et la partie, pour que l'admin refasse les equipes).

**Test :** `/fk setday 2` -> impossible de frapper un adversaire. `/fk setday 3` -> ca tape.
Idem pour chaque palier.

### Etape 7 — Protections (gros morceau)
Appliquer la table de verite ci-dessus. Les explosions cassent partout. Briquet et seau de lave
autorises. Interactions libres chez l'ennemi, sauf le lit.

**Test :** joueur rouge dans la base bleue — casser : refuse avec message ; poser de la terre : refuse ;
poser de la TNT au jour 5 : refuse ; au jour 6 : accepte ; l'allumer au briquet : explosion,
le mur est troue, on entre par le trou.

### Etape 8 — Nether / End
Portails inutilisables avant le jour 5 / 8 (message + joueur repousse), y compris pour ceux deja dedans.

**Test :** portail au jour 4 -> bloque. `/fk setday 5` -> ca passe.

### Etape 9 — Nerfs
Caps d'enchantement, potions (sauf Speed I), pomme de Notch.

**Test :** enchanter un plastron diamant en Protection III -> refuse. Boire une potion de force ->
aucun effet + message. Craft pomme de Notch -> impossible.

### Etape 10 — Finitions
Respawn normal de Minecraft, messages de mort, `/fk infos` (planning des jours), tab list,
outils admin.

**Test :** mourir sans lit -> spawn du monde. Avec lit -> au lit.

## Etat d'avancement

- [x] Etape 0 — Environnement
- [x] Etape 1 — Socle
- [x] Etape 2 — Equipes
- [x] Etape 3 — Regions de base
- [x] Etape 4 — Spawns & lancement
- [x] Etape 5 — Compteur de jours & scoreboard
- [x] Etape 6 — Phases
- [x] Etape 7 — Protections
- [x] Etape 8 — Nether / End
- [x] Etape 9 — Nerfs
- [x] Etape 10 — Finitions