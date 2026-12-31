import shutil
import sys
import tempfile
import threading
import time
import traceback

from client import Bot
from serveur import Serveur

BASE = {'rouge': 0, 'bleu': 20}


def vrai(condition, message):
    if not condition:
        raise AssertionError(message)


class Scenario:
    port = 0

    def __init__(self):
        self.dossier = tempfile.mkdtemp(prefix='fk-test-')
        self.s = Serveur(self.dossier + '/srv', self.port)
        self.sortie = []

    def connecter(self):
        self.admin, self.r1, self.r2, self.b1 = [Bot(n, self.port) for n in ('Admin', 'Rouge1', 'Rouge2', 'Bleu1')]
        self.s.cmd('op Admin', 'Opped|op')
        self.s.cmd('minecraft:gamemode 1 Admin', 'game mode|gamemode|Set')
        self.s.cmd('setworldspawn 15 4 15')
        for bot in (self.admin, self.r1, self.r2, self.b1):
            self.tp(bot, 15.5, 4, 15.5)
        time.sleep(1)

    def tp(self, bot, x, y, z):
        self.s.cmd(f'minecraft:tp {bot.nom} {x} {y} {z}')
        bot.attendre(lambda: abs(bot.pos[0] - x) < .1 and abs(bot.pos[1] - y) < .1 and abs(bot.pos[2] - z) < .1,
                     f'tp en {x} {y} {z}')
        time.sleep(.15)

    def au_spawn_du_monde(self, bot):
        return bot.dimension == 0 and abs(bot.pos[0] - 15.5) < 1 and abs(bot.pos[2] - 15.5) < 1

    def donner(self, bot, objet, nombre=1, degats=0, nbt=''):
        self.s.cmd(f'minecraft:clear {bot.nom}')
        bot.attendre(lambda: not bot.inventaire.get(36), 'main vide')
        self.s.cmd(f'replaceitem entity {bot.nom} slot.hotbar.0 {objet} {nombre} {degats} {nbt}')
        bot.attendre(lambda: bot.inventaire.get(36), f'recevoir {objet}')

    def poser(self, bot, x, y, z, objet, degats=0, nbt=''):
        self.donner(bot, objet, 1, degats, nbt)
        bot.oublier()
        bot.cliquer(x, y - 1, z)

    def vider_seau(self, bot, seau):
        self.donner(bot, seau)
        bot.regarder(0, 90)
        bot.oublier()
        bot.utiliser()

    def jour(self, n):
        self.s.cmd(f'fk setday {n}', f'Jour {n}')

    def preparer_equipes(self):
        for joueur, equipe in (('Rouge1', 'rouge'), ('Rouge2', 'rouge'), ('Bleu1', 'bleu')):
            self.s.cmd(f'fk team set {joueur} {equipe}', "rejoint l'équipe")

    def preparer_bases(self):
        for equipe, x in BASE.items():
            self.s.cmd(f'setblock {x + 10} 20 10 stone')
            self.donner(self.admin, 'wooden_axe')
            self.tp(self.admin, x + 2.5, 4, 2.5)
            self.admin.oublier()
            self.admin.casser(x, 1, 0)
            self.admin.attend_chat(f'Coin 1 : {x} 1 0')
            self.tp(self.admin, x + 8.5, 19, 8.5)
            self.admin.cliquer(x + 10, 20, 10)
            self.admin.attend_chat(f'Coin 2 : {x + 10} 20 10')
            self.admin.dire(f'/fk setbase {equipe}', f'x {x} à {x + 10}, z 0 à 10')
            self.tp(self.admin, x + 5.5, 4, 5.5)
            self.admin.dire(f'/fk setspawn {equipe}', 'défini ici')

    def lancer(self):
        debut = time.time()
        try:
            self.s.demarrer()
            self.connecter()
            for nom in [n for n in dir(self) if n.startswith('test_')]:
                getattr(self, nom)()
                self.sortie.append(f'  ok  {nom}')
            vrai(not self.s.erreurs(), f'erreurs en console : {self.s.erreurs()[:5]}')
            ok = True
        except Exception:
            self.sortie.append(f'  KO  {nom if "nom" in locals() else "demarrage"}\n{traceback.format_exc()}')
            self.sortie += self.s.lignes[-15:]
            ok = False
        finally:
            self.s.arreter()
            shutil.rmtree(self.dossier, ignore_errors=True)
        self.sortie.insert(0, f'{type(self).__name__} : {"OK" if ok else "ECHEC"} en {time.time() - debut:.0f}s')
        self.ok = ok


class Partie(Scenario):
    port = 25601

    def test_01_equipes(self):
        self.s.cmd('fk start', "Aucun joueur connecté n'a d'équipe")
        self.s.cmd('fk team set Rouge1 rose', 'Équipe inconnue : rose')
        self.s.cmd('fk team set Fantome rouge', 'Joueur inconnu : Fantome')
        self.s.cmd('fk team set Rouge1', 'Utilisation')
        self.r1.dire('/fk team set Rouge1 bleu', 'pas la permission')
        self.preparer_equipes()
        for vu_par in (self.b1, self.r1):
            vu_par.attendre(lambda: vu_par.couleur('Rouge1') == '§c' and vu_par.couleur('Bleu1') == '§9', 'couleurs')
        vrai(all(e['tir_ami'] for e in self.b1.equipes.values()), 'tir ami inactif')
        self.s.cmd('fk team list', r'Rouge \(2\) : Rouge1, Rouge2')
        self.s.cmd('fk team retirer Rouge2', "n'a plus d'équipe")
        self.b1.attendre(lambda: self.b1.couleur('Rouge2') is None, 'couleur retirée')
        self.s.cmd('fk team set Rouge2 rouge', 'rejoint')

    def test_02_bases(self):
        self.s.cmd('fk start', 'Base ou spawn manquant pour : Rouge, Bleu')
        self.s.cmd('fk setbase rouge', 'tapée en jeu')
        self.admin.dire('/fk setbase rouge', "Sélectionne d'abord 2 coins")
        self.preparer_bases()
        self.admin.dire('/fk setbase rouge', 'chevauche la base Bleu')
        self.s.cmd('fk base list', 'x 0 à 10, z 0 à 10')
        self.admin.particules = 0
        self.admin.dire('/fk base voir bleu')
        self.admin.attendre(lambda: self.admin.particules > 50, 'particules')
        self.admin.dire('/fk base tp rouge')
        self.admin.attendre(lambda: abs(self.admin.pos[0] - 5.5) < .1, 'base tp')
        self.s.bloc(0, 1, 0, 'dirt')

    def test_03_lancement(self):
        self.s.cmd('fk pause', "n'est pas en cours")
        self.s.cmd('time set 15000')
        for bot in (self.r1, self.b1):
            self.tp(bot, 50.5, 4, 50.5)
            bot.oublier()
        self.s.cmd('fk start', 'La partie commence')
        self.r1.attendre(lambda: abs(self.r1.pos[0] - 5.5) < .1, 'tp base rouge')
        self.b1.attendre(lambda: abs(self.b1.pos[0] - 25.5) < .1, 'tp base bleue')
        self.r1.attendre(lambda: 'Jour 1' in self.r1.titres, 'titre jour 1')
        vrai(int(self.s.cmd('time query daytime', r'Time is \d+').split()[-1]) < 200, 'le temps devrait être à 0')
        self.s.cmd('fk start', 'déjà lancée')

    def test_04_tableau_et_jours(self):
        self.r1.attendre(lambda: 'Jour : 1' in self.r1.tableau(), 'tableau')
        t = self.r1.tableau()
        vrai('Équipe : Rouge' in t and 'Phase : Préparation' in t and 'PvP (jour 3)' in t, t)
        vrai('Équipe : Bleu' in self.b1.tableau(), self.b1.tableau())
        self.r1.oublier()
        self.s.cmd('time add 24000')
        self.r1.attendre(lambda: 'Jour 2' in self.r1.titres, 'titre jour 2')
        self.r1.attendre(lambda: 'Jour : 2' in self.r1.tableau(), 'tableau jour 2')
        vrai('Jour : 1' not in self.r1.tableau(), 'ancienne ligne restée')
        self.r1.attendre(lambda: 'Jour 2' in self.r1.pied_de_tab, 'pied du tab')
        self.s.cmd('time set 1000')
        time.sleep(1.5)
        self.s.cmd('fk infos', 'Jour 2 - ')
        heure = int(self.s.cmd('time query daytime', r'Time is \d+').split()[-1])
        vrai(1000 <= heure % 24000 < 1200, f"l'heure demandée n'est pas respectée : {heure}")
        self.s.cmd('fk setday abc', 'nombre entre')
        self.s.cmd('fk setday 0', 'nombre entre')
        self.r1.dire('/fk infos', 'Jour 6 : Assaut')

    def test_05_pvp(self):
        self.tp(self.r1, 5.5, 4, 5.5)
        self.tp(self.r2, 6.5, 4, 5.5)
        self.tp(self.b1, 5.5, 4, 6.5)
        time.sleep(3.5)
        self.b1.oublier()
        self.b1.frapper(self.r1)
        self.b1.attend_chat('PvP commence au jour 3')
        time.sleep(.3)
        vrai(self.r1.vie == 20, 'dégâts avant le jour 3')
        self.r1.oublier()
        self.jour(3)
        self.r1.attend_chat('PvP est activé')
        self.b1.frapper(self.r1)
        self.r1.attendre(lambda: self.r1.vie < 20, 'dégâts ennemis au jour 3')
        self.r2.frapper(self.b1)
        self.b1.attendre(lambda: self.b1.vie < 20, 'dégâts sur bleu')
        self.r1.frapper(self.r2)
        self.r2.attendre(lambda: self.r2.vie < 20, 'tir ami')

    def test_06_casser(self):
        for x in (3, 23, 15):
            self.s.cmd(f'setblock {x} 4 3 slime')
        self.tp(self.r1, 4.5, 4, 5.5)
        self.r1.casser(3, 4, 3)
        self.s.bloc(3, 4, 3, 'air')
        self.tp(self.r1, 15.5, 4, 5.5)
        self.r1.casser(15, 4, 3)
        self.s.bloc(15, 4, 3, 'air')
        self.tp(self.r1, 24.5, 4, 5.5)
        self.r1.oublier()
        self.r1.casser(23, 4, 3)
        self.r1.attend_chat('casser de blocs dans la base Bleu')
        self.s.bloc(23, 4, 3, 'slime')

    def test_07_poser(self):
        self.tp(self.r1, 4.5, 4, 5.5)
        self.poser(self.r1, 2, 4, 5, 'dirt')
        self.s.bloc(2, 4, 5, 'dirt')
        self.tp(self.r1, 15.5, 4, 5.5)
        self.poser(self.r1, 13, 4, 5, 'dirt')
        self.r1.attend_chat('hors de ta base')
        self.s.bloc(13, 4, 5, 'air')
        self.vider_seau(self.r1, 'water_bucket')
        self.r1.attend_chat('hors de ta base')
        self.s.bloc(15, 4, 5, 'air')
        self.tp(self.r1, 24.5, 4, 5.5)
        self.poser(self.r1, 22, 4, 5, 'dirt')
        self.r1.attend_chat('poser ça dans la base Bleu')
        self.s.bloc(22, 4, 5, 'air')
        self.vider_seau(self.r1, 'water_bucket')
        self.r1.attend_chat('poser ça dans la base Bleu')
        self.s.bloc(24, 4, 5, 'air')

    def test_07b_base_sans_limite_de_hauteur(self):
        self.s.cmd('fill 3 60 3 7 60 7 stone')
        self.s.cmd('fill 23 60 3 27 60 7 stone')
        self.tp(self.r1, 5.5, 61, 5.5)
        self.poser(self.r1, 4, 61, 5, 'dirt')
        self.s.bloc(4, 61, 5, 'dirt')
        self.tp(self.r1, 25.5, 61, 5.5)
        self.poser(self.r1, 24, 61, 5, 'dirt')
        self.r1.attend_chat('poser ça dans la base Bleu')
        self.s.bloc(24, 61, 5, 'air')
        self.s.cmd('setblock 26 60 5 slime')
        self.r1.oublier()
        self.r1.casser(26, 60, 5)
        self.r1.attend_chat('casser de blocs dans la base Bleu')
        self.s.bloc(26, 60, 5, 'slime')

    def test_08_tnt(self):
        self.jour(5)
        for x in (13, 22):
            self.tp(self.r1, x + 2.5, 4, 5.5)
            self.poser(self.r1, x, 4, 5, 'tnt')
            self.r1.attend_chat('partir du jour 6')
            self.s.bloc(x, 4, 5, 'air')
        self.r1.oublier()
        self.jour(6)
        self.r1.attend_chat("L'assaut commence")
        for x in (13, 22):
            self.tp(self.r1, x + 2.5, 4, 5.5)
            self.poser(self.r1, x, 4, 5, 'tnt')
            self.s.bloc(x, 4, 5, 'tnt')
        self.poser(self.r1, 24, 4, 7, 'dirt')
        self.r1.attend_chat('poser ça dans la base Bleu')

    def test_09_briquet_et_explosion(self):
        self.s.cmd('setblock 22 4 4 planks')
        self.donner(self.r1, 'flint_and_steel')
        self.r1.cliquer(22, 4, 5)
        self.s.bloc(22, 4, 5, 'air')
        self.tp(self.r1, 15.5, 4, 25.5)
        time.sleep(4)
        self.s.bloc(22, 4, 4, 'air')
        self.s.cmd('setblock 13 4 5 air')
        self.s.cmd('fill 11 1 0 30 3 10 dirt')

    def test_10_feu_et_lave(self):
        self.s.cmd('minecraft:effect Rouge1 6 1 10')
        self.s.cmd('minecraft:effect Rouge1 12 60 1')
        self.r1.attendre(lambda: self.r1.vie == 20, 'soigné')
        self.s.cmd('setblock 23 3 8 stone')
        self.s.cmd('setblock 25 3 8 stone')
        self.tp(self.r1, 24.5, 4, 9.5)
        self.donner(self.r1, 'flint_and_steel')
        self.r1.cliquer(23, 3, 8)
        self.s.bloc(23, 4, 8, 'fire')
        self.s.cmd('setblock 23 4 8 air')
        self.tp(self.r1, 25.5, 4, 8.5)
        self.vider_seau(self.r1, 'lava_bucket')
        self.r1.attendre(lambda: self.r1.objet()[:2] == b'\x01\x45', 'seau vidé')
        self.tp(self.r1, 24.5, 4, 14.5)
        ligne = self.s.cmd('testforblock 25 4 8 lava', 'Successfully|The block')
        vrai('Successfully' in ligne or 'Lava' in ligne, ligne)
        self.s.cmd('fill 21 4 1 29 8 9 air')

    def test_11_interactions(self):
        self.s.cmd('minecraft:kill @e[type=Item]')
        self.s.cmd('setblock 24 4 3 chest')
        self.s.cmd('setblock 26 4 3 lever 5')
        self.s.cmd('setblock 27 4 3 crafting_table')
        self.s.cmd('setblock 28 4 3 furnace')
        self.s.bloc(26, 4, 3, 'lever')
        self.s.cmd('minecraft:clear Rouge1')
        self.tp(self.r1, 25.5, 4, 4.5)
        self.r1.oublier()
        self.r1.cliquer(26, 4, 3)
        time.sleep(.3)
        self.s.cmd('testforblock 26 4 3 lever 13', 'Successfully')
        for x in (24, 27, 28):
            self.r1.ouvrir(x, 4, 3)
            self.r1.fermer()
        self.s.cmd('setblock 23 4 5 wooden_door 0')
        self.s.cmd('setblock 23 5 5 wooden_door 8')
        self.s.bloc(23, 5, 5, 'wooden_door')
        self.r1.cliquer(23, 4, 5)
        time.sleep(.3)
        self.s.cmd('testforblock 23 4 5 wooden_door 4', 'Successfully')
        self.s.cmd('setblock 27 4 6 bed 0')
        self.s.cmd('setblock 27 4 7 bed 8')
        self.s.bloc(27, 4, 7, 'bed')
        vrai(not self.r1.inventaire.get(36), 'la main devrait être vide')
        self.r1.oublier()
        self.r1.cliquer(27, 4, 6)
        self.r1.attend_chat('utiliser ça dans la base Bleu')
        self.tp(self.b1, 26.5, 4, 5.5)
        self.s.cmd('minecraft:clear Bleu1')
        self.b1.cliquer(26, 4, 3)
        time.sleep(.3)
        self.s.cmd('testforblock 26 4 3 lever 5', 'Successfully')

    def test_12_pause(self):
        self.tp(self.r1, 5.5, 4, 5.5)
        self.r1.attendre(lambda: self.r1.vie > 0, 'vivant')
        self.s.cmd('fk pause', 'en pause')
        t1 = int(self.s.cmd('time query daytime', r'Time is \d+').split()[-1])
        self.r1.pos = (6.0, 4, 5.5)
        self.r1.attendre(lambda: self.r1.pos[0] == 5.5, 'mouvement bloqué')
        self.s.cmd('setblock 3 4 3 slime')
        self.r1.casser(3, 4, 3)
        self.tp(self.b1, 5.5, 4, 6.5)
        vie = self.r1.vie
        self.b1.frapper(self.r1)
        time.sleep(.5)
        vrai(self.r1.vie >= vie, 'dégâts pendant la pause')
        self.s.bloc(3, 4, 3, 'slime')
        self.r1.attendre(lambda: 'Pause' in self.r1.tableau(), 'tableau en pause')
        t2 = int(self.s.cmd('time query daytime', r'Time is \d+').split()[-1])
        vrai(t1 == t2, f'le temps avance en pause : {t1} {t2}')
        self.s.cmd('fk pause', "n'est pas en cours")
        self.s.cmd('fk resume', 'reprend')
        self.s.cmd('fk resume', "n'est pas en pause")
        self.r1.pos = (6.0, 4, 5.5)
        time.sleep(.5)
        vrai(self.r1.pos[0] == 6.0, 'toujours bloqué après la pause')
        t3 = int(self.s.cmd('time query daytime', r'Time is \d+').split()[-1])
        vrai(t3 > t2, 'le temps ne repart pas')

    def test_13_mort(self):
        self.tp(self.r1, 15.5, 4, 5.5)
        self.b1.oublier()
        self.s.cmd('minecraft:kill Rouge1')
        self.b1.attend_chat('Rouge1 est mort')
        self.r1.attendre(lambda: self.r1.vie <= 0, 'mort')
        self.r1.reapparaitre()
        self.r1.attendre(lambda: self.r1.vie == 20 and self.au_spawn_du_monde(self.r1), 'réapparition naturelle')
        self.tp(self.r1, 5.5, 4, 5.5)
        self.tp(self.b1, 6.5, 4, 5.5)
        self.donner(self.b1, 'diamond_sword', 1, 0, '{ench:[{id:16s,lvl:200s}]}')
        time.sleep(3)
        self.b1.oublier()
        self.b1.frapper(self.r1)
        self.b1.attend_chat('Rouge1 a été lapidé par Bleu1')
        self.r1.attendre(lambda: self.r1.vie <= 0, 'tué')
        self.r1.reapparaitre()
        self.r1.attendre(lambda: self.r1.vie == 20, 'réapparition')

    def test_14_lit(self):
        self.s.cmd('time set 14000')
        self.s.cmd('setblock 2 4 7 bed 0')
        self.s.cmd('setblock 2 4 8 bed 8')
        self.tp(self.r1, 3.5, 4, 7.5)
        self.s.cmd('minecraft:clear Rouge1')
        self.r1.cliquer(2, 4, 8)
        time.sleep(.5)
        self.r1.envoyer(0x0B, bytes([self.r1.eid & 127 | 128, self.r1.eid >> 7 & 127]) + b'\2\0'
                        if 128 <= self.r1.eid < 16384 else bytes([self.r1.eid]) + b'\2\0')
        time.sleep(.5)
        self.tp(self.r1, 15.5, 4, 5.5)
        self.s.cmd('minecraft:kill Rouge1')
        self.r1.attendre(lambda: self.r1.vie <= 0, 'mort')
        self.r1.reapparaitre()
        self.r1.attendre(lambda: self.r1.vie == 20 and self.r1.pos[0] < 4.6 and self.r1.pos[2] > 5.9,
                         'réapparition au lit')

    def test_15_config(self):
        config = self.s.dossier / 'plugins/FK/config.yml'
        origine = config.read_text('utf-8')
        config.write_text(origine.replace('assaut: 6', 'assaut: 7'), 'utf-8')
        self.s.cmd('fk reload', 'rechargée')
        self.r1.dire('/fk infos', 'Jour 7 : Assaut')
        config.write_text(origine.replace('couleur: RED', 'couleur: ROUGE'), 'utf-8')
        self.s.cmd('fk reload', 'contient une erreur')
        self.r1.dire('/fk infos', 'Jour 7 : Assaut')
        config.write_text('prefixe: "&6[FK] &r"\njours:\n  pvp: 4\n', 'utf-8')
        self.s.cmd('fk reload', 'rechargée')
        self.s.cmd('fk infos', 'Jour 4 : PvP')
        self.s.cmd('fk team list', r'Rouge \(2\)')
        config.write_text(origine, 'utf-8')
        self.s.cmd('fk reload', 'rechargée')

    def test_15b_autocompletion(self):
        vrai(self.r1.completer('/fk ') == {'aide', 'infos'}, self.r1.suggestions)
        vrai({'start', 'restart', 'setbase', 'team', 'setday'} <= self.admin.completer('/fk '), self.admin.suggestions)
        vrai(self.admin.completer('/fk team set Rouge1 ') == {'rouge', 'bleu', 'vert', 'jaune'}, self.admin.suggestions)
        vrai(self.admin.completer('/fk setbase b') == {'bleu'}, self.admin.suggestions)

    def test_15c_restart(self):
        vide = '{Inventory:[],EnderItems:[],XpLevel:0}'
        self.r1.dire('/fk restart confirmer', 'pas la permission')
        self.s.cmd('minecraft:clear Rouge1')
        self.s.cmd('replaceitem entity Rouge1 slot.hotbar.0 dirt 5')
        self.s.cmd('replaceitem entity Rouge1 slot.armor.chest iron_chestplate')
        self.s.cmd('replaceitem entity Rouge1 slot.enderchest.0 diamond 3')
        self.s.cmd('minecraft:xp 10L Rouge1')
        self.s.cmd('minecraft:effect Rouge1 1 600 0')
        self.s.cmd('replaceitem entity Rouge2 slot.hotbar.0 dirt 5')
        self.s.cmd('testfor Rouge2 {Inventory:[{Slot:0b}]}', 'Found Rouge2')
        self.r2.quitter()
        self.tp(self.r1, 15.5, 4, 15.5)

        self.s.cmd('fk restart', '/fk restart confirmer')
        self.s.cmd('testfor Rouge1 {XpLevel:10,Inventory:[{Slot:0b},{Slot:102b}],EnderItems:[{Slot:0b}]}', 'Found Rouge1')
        self.s.cmd('fk infos', 'Jour 6 - Assaut')

        self.s.cmd('fk restart confirmer', 'La partie commence')
        self.r1.attendre(lambda: abs(self.r1.pos[0] - 5.5) < .1, 'tp base rouge')
        self.s.cmd('fk infos', 'Jour 1 - ')
        self.s.cmd(f'testfor Rouge1 {vide}', 'Found Rouge1')
        self.s.cmd('testfor Rouge1 {ActiveEffects:[{Id:1b}]}', 'did not match')
        self.s.cmd('fk team list', r'Rouge \(2\) : Rouge1, Rouge2')
        self.s.cmd('fk base list', 'x 20 à 30, z 0 à 10')

        self.r2 = Bot('Rouge2', self.port)
        self.r2.attendre(lambda: abs(self.r2.pos[0] - 5.5) < .1, 'tp au retour')
        self.s.cmd(f'testfor Rouge2 {vide}', 'Found Rouge2')

        self.s.cmd('minecraft:kill Rouge1')
        self.r1.attendre(lambda: self.r1.vie <= 0, 'mort')
        self.s.cmd('fk restart confirmer', 'La partie commence')
        self.r1.attendre(lambda: self.r1.vie == 20 and abs(self.r1.pos[0] - 5.5) < .1, 'mort relancé')
        self.s.cmd('minecraft:kill Rouge1')
        self.r1.attendre(lambda: self.r1.vie <= 0, 'mort')
        self.r1.reapparaitre()
        self.r1.attendre(lambda: self.r1.vie == 20 and self.au_spawn_du_monde(self.r1), 'lit oublié')
        self.jour(6)

    def test_16_redemarrage(self):
        erreurs = self.s.erreurs()
        self.s.arreter()
        self.s.demarrer()
        self.s.cmd('fk team list', r'Rouge \(2\) : Rouge1, Rouge2')
        self.s.cmd('fk base list', 'x 20 à 30, z 0 à 10')
        self.s.cmd('fk infos', 'Jour 6 - Assaut')
        r1 = Bot('Rouge1', self.port)
        r1.attendre(lambda: r1.couleur('Rouge1') == '§c' and 'Jour : 6' in r1.tableau(), 'état retrouvé')
        self.s.cmd('fk stop', 'arrêtée')
        self.s.cmd('fk infos', 'Jour 1 - En attente')
        vrai(not erreurs, erreurs[:5])


class DimensionsEtNerfs(Scenario):
    port = 25602

    def test_01_preparation(self):
        self.preparer_equipes()
        self.preparer_bases()
        self.s.cmd('fk start', 'commence')

    def portail(self, bot):
        self.tp(bot, 40.5, 5, 44.5)
        time.sleep(1)
        bot.oublier()
        self.s.cmd(f'minecraft:tp {bot.nom} 40.5 5 40.5')

    def test_02_nether_ferme(self):
        self.s.cmd('fill 39 4 40 42 8 40 obsidian')
        self.s.cmd('fill 40 5 40 41 7 40 air')
        self.s.cmd('setblock 40 5 40 fire')
        self.s.bloc(40, 5, 40, 'portal')
        self.jour(4)
        self.portail(self.r1)
        self.r1.attend_chat('Nether ouvre au jour 5')
        time.sleep(5)
        vrai(self.r1.dimension == 0, 'entré dans le Nether au jour 4')

    def test_03_nether_ouvert(self):
        self.r1.oublier()
        self.jour(5)
        self.r1.attend_chat('Nether est ouvert')
        self.portail(self.r1)
        self.r1.attendre(lambda: self.r1.dimension == -1, 'entrer dans le Nether', 25)

    def test_04_pose_libre_dans_le_nether(self):
        time.sleep(1)
        self.s.cmd('execute Rouge1 ~ ~ ~ fill ~1 ~-1 ~1 ~3 ~2 ~3 air')
        self.s.cmd('execute Rouge1 ~ ~ ~ fill ~1 ~-1 ~1 ~3 ~-1 ~3 stone')
        self.s.cmd('execute Rouge1 ~ ~ ~ tp Rouge1 ~2 ~ ~2')
        time.sleep(.5)
        self.donner(self.r1, 'cobblestone')
        x, y, z = [int(v // 1) for v in self.r1.pos]
        self.r1.blocs.clear()
        self.r1.cliquer(x + 1, y - 1, z)
        self.r1.attendre(lambda: self.r1.blocs.get((x + 1, y, z)) == 4, 'poser dans le Nether')

    def test_05_expulsion(self):
        self.jour(4)
        self.r1.attendre(lambda: self.au_spawn_du_monde(self.r1), 'retour au spawn du monde')

    def test_06_end(self):
        self.jour(7)
        self.s.cmd('setblock 45 5 45 end_portal')
        self.tp(self.r1, 45.5, 4, 48.5)
        self.r1.oublier()
        self.s.cmd('minecraft:tp Rouge1 45.5 5.2 45.5')
        self.r1.attend_chat('End ouvre au jour 8')
        time.sleep(1)
        vrai(self.r1.dimension == 0, "entré dans l'End au jour 7")
        self.tp(self.r1, 45.5, 4, 48.5)
        self.jour(8)
        self.s.cmd('minecraft:tp Rouge1 45.5 5.2 45.5')
        self.r1.attendre(lambda: self.r1.dimension == 1, "entrer dans l'End", 20)
        self.jour(7)
        self.r1.attendre(lambda: self.au_spawn_du_monde(self.r1), "retour de l'End")

    def enclume(self, objet, livre):
        self.s.cmd('setblock 7 4 7 anvil')
        self.s.cmd('minecraft:clear Rouge2')
        self.s.cmd('minecraft:xp 100L Rouge2')
        self.tp(self.r2, 5.5, 4, 5.5)
        time.sleep(.2)
        self.s.cmd(f'minecraft:give Rouge2 {objet}')
        self.s.cmd(f'minecraft:give Rouge2 enchanted_book 1 0 {{StoredEnchantments:[{livre}]}}')
        self.r2.attendre(lambda: self.r2.inventaire.get(37), 'objets')
        self.r2.oublier()
        self.r2.ouvrir(7, 4, 7)
        for source, cible in ((30, 0), (31, 1)):
            self.r2.fenetre_clic(source)
            self.r2.fenetre_clic(cible)
        self.r2.attendre(lambda: self.r2.contenu.get(2), "résultat d'enclume")
        self.r2.fenetre_clic(2)
        time.sleep(.3)

    def test_07_enclume(self):
        for x, ingredient in ((12, 'glowstone_dust'), (13, 'sugar'), (14, 'blaze_powder')):
            self.s.cmd(f'setblock {x} 4 2 brewing_stand 0 replace {{Items:['
                       f'{{Slot:0b,id:potion,Count:1b,Damage:16s}},{{Slot:3b,id:{ingredient},Count:1b,Damage:0s}}]}}')
        self.brassage = time.time()
        for objet, livre in (('diamond_chestplate', '{id:0s,lvl:3s}'), ('iron_sword', '{id:16s,lvl:5s}'),
                             ('golden_sword', '{id:20s,lvl:1s}')):
            self.enclume(objet, livre)
            self.r2.attend_chat('dépasse la limite')
            vrai(self.r2.contenu.get(0), f'{objet} : objet pris malgré le refus')
            self.r2.fermer()
        for objet, livre in (('diamond_chestplate', '{id:0s,lvl:2s}'), ('iron_sword', '{id:16s,lvl:4s}')):
            self.enclume(objet, livre)
            self.r2.attendre(lambda: not self.r2.contenu.get(0), f'{objet} : enchantement autorisé refusé')
            vrai(not any('limite' in c for c in self.r2.chat), 'message de refus en trop')
            self.r2.fermer()

    def test_08_table(self):
        self.s.cmd('fill 1 4 1 9 6 9 air')
        self.s.cmd('fill 3 4 3 7 5 7 bookshelf')
        self.s.cmd('fill 4 4 4 6 5 6 air')
        self.s.cmd('setblock 5 4 5 enchanting_table')
        self.s.cmd('setblock 5 4 7 air')
        self.s.cmd('setblock 5 5 7 air')
        self.tp(self.r2, 5.5, 4, 6.5)
        vus = 0
        for objet, limites in (('diamond_chestplate', {0: 2, 20: 0}), ('diamond_sword', {16: 3, 20: 0}),
                               ('iron_sword', {16: 4, 20: 0})):
            for _ in range(6):
                self.s.cmd('minecraft:clear Rouge2')
                self.s.cmd('minecraft:xp 100L Rouge2')
                time.sleep(.1)
                self.s.cmd(f'minecraft:give Rouge2 {objet}')
                self.s.cmd('minecraft:give Rouge2 dye 3 4')
                self.r2.attendre(lambda: self.r2.inventaire.get(37), 'objets')
                self.r2.ouvrir(5, 4, 5)
                self.r2.fenetre_clic(29)
                self.r2.fenetre_clic(0)
                self.r2.fenetre_clic(30)
                self.r2.fenetre_clic(1)
                self.r2.envoyer(0x11, bytes([self.r2.fenetre[0], 2]))
                self.r2.attendre(lambda: self.r2.contenu.get(0) and self.r2.contenu[0].enchantements(), 'enchanté')
                enchantements = self.r2.contenu[0].enchantements()
                for e, maximum in limites.items():
                    vrai(enchantements.get(e, 0) <= maximum, f'{objet} : {enchantements}')
                vus += 1
                self.r2.fermer()
        vrai(vus == 18, vus)

    def test_09_potions(self):
        self.s.cmd('fill 1 4 1 9 8 9 air')
        self.tp(self.r2, 5.5, 4, 5.5)
        self.r2.effets.clear()
        self.donner(self.r2, 'potion', 1, 8201)
        self.r2.oublier()
        self.r2.utiliser()
        self.r2.attend_chat('potion est interdite')
        time.sleep(.3)
        vrai(not self.r2.effets, self.r2.effets)
        self.donner(self.r2, 'potion', 1, 8226)
        self.r2.oublier()
        self.r2.utiliser()
        self.r2.attend_chat('potion est interdite')
        self.donner(self.r2, 'potion', 1, 8194)
        self.r2.utiliser()
        self.r2.attendre(lambda: (1, 1) in self.r2.effets, 'Speed I')
        self.donner(self.r2, 'potion', 1, 16393)
        self.r2.oublier()
        self.r2.utiliser()
        self.r2.attend_chat('potion est interdite')
        time.sleep(.3)
        vrai(self.r2.inventaire.get(36), 'potion jetable perdue')
        vrai(all(e[0] == 1 for e in self.r2.effets), self.r2.effets)

    def test_10_alambic(self):
        time.sleep(max(0, self.brassage + 21 - time.time()))
        self.s.bloc(13, 4, 2, 'brewing_stand', '{Items:[{Slot:0b,Damage:8194s}]}')
        for x in (12, 14):
            self.s.bloc(x, 4, 2, 'brewing_stand', '{Items:[{Slot:0b,Damage:16s}]}')

    def test_11_pomme_de_notch(self):
        self.s.cmd('setblock 7 4 7 crafting_table')
        for objet, nombre, attendu in (('gold_block', 8, False), ('gold_ingot', 8, True)):
            self.s.cmd('minecraft:clear Rouge2')
            time.sleep(.1)
            self.s.cmd(f'minecraft:give Rouge2 {objet} {nombre}')
            self.s.cmd('minecraft:give Rouge2 apple 1')
            self.r2.attendre(lambda: self.r2.inventaire.get(37), 'objets')
            self.r2.oublier()
            self.r2.ouvrir(7, 4, 7)
            self.r2.fenetre_clic(38)
            self.r2.fenetre_clic(5)
            self.r2.fenetre_clic(37)
            for case in (1, 2, 3, 4, 6, 7, 8, 9):
                self.r2.fenetre_clic(case, 1)
            time.sleep(.3)
            vrai(bool(self.r2.contenu.get(0)) == attendu, f'{objet} : résultat {self.r2.contenu.get(0)}')
            self.r2.fermer()
        self.donner(self.r2, 'golden_apple', 1, 1)
        self.r2.oublier()
        self.r2.utiliser()
        self.r2.attend_chat('Notch est désactivée')
        vrai(self.r2.inventaire[36].nombre == 1, 'pomme mangée')


if __name__ == '__main__':
    scenarios = [c() for c in (Partie, DimensionsEtNerfs) if len(sys.argv) < 2 or c.__name__ in sys.argv[1:]]
    fils = [threading.Thread(target=s.lancer) for s in scenarios]
    for f in fils:
        f.start()
    for f in fils:
        f.join()
    for s in scenarios:
        print('\n'.join(s.sortie))
    sys.exit(not all(s.ok for s in scenarios))
