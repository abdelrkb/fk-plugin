# Fallen Kingdoms

Plugin Minecraft pour Spigot 1.8.8 (Java 8).

Fallen Kingdoms est un mode de jeu par équipes. Chaque équipe construit et fortifie sa base, puis
cherche la salle des coffres cachée dans la base ennemie. Les possibilités s'ouvrent au fil des
jours : d'abord la préparation, puis le PvP, le Nether, l'assaut à la TNT et enfin l'End.

Le plugin gère les équipes, les bases protégées, le compteur de jours et les limites d'équipement.
La carte et la désignation du vainqueur restent à la charge des organisateurs.

## Commandes

Tout passe par `/fk`. La touche Tab complète les commandes, les joueurs et les équipes.
`<...>` est à remplacer : `/fk setbase <equipe>` devient `/fk setbase rouge`.
Équipes par défaut : `rouge`, `bleu`, `vert`, `jaune`.

### Pour tous les joueurs

| Commande | Effet |
|---|---|
| `/fk` ou `/fk aide` | Liste les commandes auxquelles tu as accès |
| `/fk infos` | Jour actuel, phase et planning |

### Pour les admins

Il faut être op ou avoir la permission `fk.admin`.

**Équipes**

| Commande | Effet |
|---|---|
| `/fk team list` | Liste les équipes et leurs joueurs |
| `/fk team set <joueur> <equipe>` | Met un joueur dans une équipe, ou l'en change |
| `/fk team retirer <joueur>` | Retire un joueur de son équipe |

Le joueur doit s'être connecté au serveur au moins une fois.

**Bases**

| Commande | Effet |
|---|---|
| `/fk setbase <equipe>` | Définit la base avec les 2 coins sélectionnés (en jeu) |
| `/fk setspawn <equipe>` | Place à ta position le point de départ de l'équipe pour `/fk start` (en jeu) |
| `/fk base list` | Coordonnées des bases et des spawns |
| `/fk base voir <equipe>` | Montre le contour de la base en flammes pendant 10 secondes (en jeu) |
| `/fk base tp <equipe>` | Te téléporte au spawn de l'équipe (en jeu) |

Pour sélectionner les 2 coins : en créatif, une hache en bois en main, clic gauche sur un coin
et clic droit sur le coin opposé. La hauteur ne compte pas, la base va du fond du monde au ciel.

**Partie**

| Commande | Effet |
|---|---|
| `/fk start` | Lance la partie : jour 1, chaque joueur connecté est téléporté à son spawn |
| `/fk pause` | Fige les joueurs et le temps |
| `/fk resume` | Reprend après une pause |
| `/fk stop` | Arrête la partie et revient au jour 1. Les équipes et les bases sont gardées |
| `/fk setday <jour>` | Force le jour, de 1 à 1000 |
| `/fk reload` | Recharge `plugins/FK/config.yml` |

`/fk start` exige une base et un spawn pour chaque équipe qui a des joueurs.

Après une mort, la réapparition est celle de Minecraft : au lit, sinon au spawn du monde
(`/setworldspawn` pour le déplacer).

## Préparer une partie

```
/fk team set Steve rouge
/fk team set Alex bleu
/fk setbase rouge
/fk setspawn rouge
/fk setbase bleu
/fk setspawn bleu
/fk base list
/fk start
```

Avant chaque `/fk setbase`, sélectionne les 2 coins de la base. Avant chaque `/fk setspawn`,
place-toi à l'endroit voulu.

## Planning par défaut

| Jour | Débloque |
|---|---|
| 3 | PvP |
| 5 | Nether |
| 6 | Assaut : TNT autorisée hors de sa base |
| 8 | End |

Les jours, les équipes, les limites d'enchantements et de potions et les messages se règlent dans
`plugins/FK/config.yml`.

Un admin en créatif ignore les protections. Pour les tester, passe en survie.
