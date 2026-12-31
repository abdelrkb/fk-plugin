# Plan de test en local

Durée : environ 45 minutes. Il faut 2 joueurs (3 pour le tir ami). Le serveur de test accepte
n'importe quel pseudo, donc une 2e instance de Minecraft 1.8.9 sur le même PC suffit
(avec Prism Launcher par exemple).

Dans ce document : **Admin** est toi (op), **Rouge1** et **Bleu1** sont les joueurs.
Tu peux être Admin et Rouge1 avec le même compte.

> **Important** : un op en **créatif** ignore toutes les règles, pour pouvoir construire.
> Pour tester une interdiction, passe toujours en survie : `/gamemode 0`.

## 0. Préparation

1. Si le serveur tourne, tape `stop` dans sa fenêtre.
2. Supprime `server/plugins/FK/config.yml` pour récupérer la nouvelle version commentée.
3. Double-clique sur `build.bat`, attends `Done`, connecte-toi à `localhost`.
4. Dans la console : `op TonPseudo`.

- [ ] `/plugins` : FK en vert
- [ ] `/fk` : la liste de toutes les commandes s'affiche

## 1. Équipes

- [ ] `/fk team set Rouge1 rouge` puis `/fk team set Bleu1 bleu`
- [ ] Pseudo rouge / bleu au-dessus de la tête et dans le tab
- [ ] `/fk team list` : les joueurs sont dans la bonne équipe

## 2. Bases et spawns

En créatif, avec une **hache en bois** :

- [ ] Clic gauche sur un coin de la base : « Coin 1 »
- [ ] Clic droit sur le coin opposé : « Coin 2 »
- [ ] `/fk setbase rouge` : la zone s'affiche, des flammes dessinent son contour pendant 10 secondes
- [ ] Va au centre de la base, `/fk setspawn rouge`
- [ ] Recommence pour `bleu`
- [ ] `/fk base list` : les coordonnées des deux bases

La hauteur des 2 coins ne compte pas : la base va du fond du monde au ciel.

- [ ] En survie, Rouge1 pose un bloc tout en haut d'une tour et sous terre dans sa base : autorisé

## 3. Lancement et jours

- [ ] `/fk start` : chacun arrive dans sa base, le soleil se lève, titre « Jour 1 »
- [ ] Le tableau à droite montre le jour, l'équipe, la phase et le prochain événement
- [ ] `/time add 24000` : passage au jour 2 avec titre et son
- [ ] `/fk infos` : le planning

## 4. PvP

- [ ] `/fk setday 2` : frapper un joueur ne fait rien, message « Le PvP commence au jour 3 »
- [ ] `/fk setday 3` : les coups portent
- [ ] Deux joueurs de la même équipe peuvent se blesser

## 5. Protections (Rouge1 en survie)

| Action de Rouge1 | Sa base | Terrain neutre | Base bleue |
|---|---|---|---|
| Casser un bloc | [ ] oui | [ ] oui | [ ] refusé |
| Poser de la terre | [ ] oui | [ ] refusé | [ ] refusé |
| Poser de la TNT au jour 5 | [ ] oui | [ ] refusé | [ ] refusé |
| Poser de la TNT au jour 6 | [ ] oui | [ ] oui | [ ] oui |
| Briquet, seau de lave | [ ] oui | [ ] oui | [ ] oui |
| Seau d'eau | [ ] oui | [ ] refusé | [ ] refusé |
| Ouvrir un coffre | [ ] oui | [ ] oui | [ ] oui |
| Porte, levier, four, établi | [ ] oui | [ ] oui | [ ] oui |
| Dormir dans un lit | [ ] oui | [ ] oui | [ ] refusé |

- [ ] Jour 6 : TNT posée contre le mur bleu puis allumée au briquet, le mur est troué et on entre
- [ ] Un mur en bois de la base bleue ne part pas en fumée quand on y met le feu

## 6. Nether et End

- [ ] `/fk setday 4` : le portail du Nether repousse avec un message
- [ ] `/fk setday 5` : on passe
- [ ] Dans le Nether, on peut poser des blocs librement
- [ ] Toujours dans le Nether, `/fk setday 4` : retour automatique à ton lit, sinon au spawn du monde
- [ ] `/fk setday 7` puis `/fk setday 8` : même test avec un portail de l'End

## 7. Nerfs

- [ ] Enclume : plastron en diamant + livre Protection III, le résultat ne peut pas être pris
- [ ] Enclume : plastron en fer + livre Protection III, accepté
- [ ] Table : une épée en diamant ne dépasse jamais Tranchant III et n'a jamais Fire Aspect
- [ ] `/give TonPseudo potion 1 8201` (Force) : impossible à boire
- [ ] `/give TonPseudo potion 1 8194` (Vitesse I) : fonctionne
- [ ] Alambic : poudre de glowstone, le brassage n'aboutit jamais
- [ ] Établi : 8 blocs d'or + 1 pomme, aucun résultat

## 8. Mort et lit

- [ ] Mourir sans lit : réapparition au spawn du monde, le stuff est tombé
- [ ] Dormir dans un lit puis mourir : réapparition au lit

## 9. Pause et changement d'équipe

- [ ] `/fk pause` : les joueurs non op sont figés, le soleil aussi
- [ ] `/fk team set Bleu1 rouge` : la couleur change
- [ ] `/fk resume` : tout repart

## 10. Redémarrage

- [ ] `stop`, puis `server/start.bat` : jour, équipes et bases sont conservés
- [ ] `/fk stop` : la partie repasse en attente

## Tests automatiques

- Règles du jeu (lancés à chaque `build.bat`) : 40 tests Java
- En jeu, sur deux serveurs temporaires avec de faux joueurs : `python tests/test_jeu.py` (environ 80 secondes)
