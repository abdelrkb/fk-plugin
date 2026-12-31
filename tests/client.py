import json
import re
import socket
import struct
import threading
import time
import zlib


def varint(n):
    n &= 0xFFFFFFFF
    out = b''
    while True:
        b = n & 127
        n >>= 7
        out += bytes([b | (128 if n else 0)])
        if not n:
            return out


def string(s):
    s = s.encode()
    return varint(len(s)) + s


def position(x, y, z):
    return struct.pack('>Q', (x & 0x3FFFFFF) << 38 | (y & 0xFFF) << 26 | z & 0x3FFFFFF)


def texte(brut):
    def plat(c):
        if isinstance(c, str):
            return c
        if isinstance(c, list):
            return ''.join(map(plat, c))
        return c.get('text', c.get('translate', '')) + plat(c.get('extra', [])) + ' '.join(map(plat, c.get('with', [])))
    return re.sub('§.', '', plat(json.loads(brut)))


class Lecteur:
    def __init__(self, data):
        self.data = data
        self.i = 0

    def lire(self, n):
        if self.i + n > len(self.data):
            raise EOFError
        self.i += n
        return self.data[self.i - n:self.i]

    def f(self, fmt):
        v = struct.unpack('>' + fmt, self.lire(struct.calcsize('>' + fmt)))
        return v[0] if len(v) == 1 else v

    def varint(self):
        r = i = 0
        while True:
            b = self.lire(1)[0]
            r |= (b & 127) << i
            i += 7
            if b < 128:
                return r

    def string(self):
        return self.lire(self.varint()).decode()

    def position(self):
        v = self.f('Q')
        x, y, z = v >> 38, v >> 26 & 0xFFF, v & 0x3FFFFFF
        return x - (x >> 25 << 26), y, z - (z >> 25 << 26)

    def nbt(self, type_):
        if type_ in (1, 2, 3, 4, 5, 6):
            return self.f('bhiqfd'[type_ - 1])
        if type_ == 7:
            return self.lire(self.f('i'))
        if type_ == 8:
            return self.lire(self.f('H')).decode()
        if type_ == 9:
            sous_type = self.f('b')
            return [self.nbt(sous_type) for _ in range(self.f('i'))]
        if type_ == 10:
            d = {}
            while True:
                sous_type = self.f('b')
                if not sous_type:
                    return d
                nom = self.lire(self.f('H')).decode()
                d[nom] = self.nbt(sous_type)
        return [self.f('i') for _ in range(self.f('i'))]

    def slot(self):
        debut = self.i
        id_ = self.f('h')
        if id_ == -1:
            return None
        nombre, degats = self.f('bh')
        type_ = self.f('b')
        nbt = {}
        if type_:
            self.lire(self.f('H'))
            nbt = self.nbt(type_)
        return Item(id_, nombre, degats, nbt, self.data[debut:self.i])


class Item:
    def __init__(self, id_, nombre, degats, nbt, brut):
        self.id, self.nombre, self.degats, self.nbt, self.brut = id_, nombre, degats, nbt, brut

    def enchantements(self):
        return {e['id']: e['lvl'] for e in self.nbt.get('ench', []) + self.nbt.get('StoredEnchantments', [])}


class Bot:
    def __init__(self, nom, port):
        self.nom = nom
        self.comp = None
        self.verrou = threading.RLock()
        self.chat, self.titres = [], []
        self.equipes, self.scores = {}, {}
        self.entites, self.blocs, self.effets = {}, {}, set()
        self.inventaire, self.contenu, self.fenetre = {}, {}, None
        self.pos, self.vie, self.dimension = None, 20, 0
        self.pied_de_tab, self.particules, self.action = '', 0, 0
        self.ferme = False
        self.sock = socket.create_connection(('127.0.0.1', port), 10)
        self.flux = self.sock.makefile('rb')
        self.envoyer(0, varint(47) + string('localhost') + struct.pack('>H', port) + varint(2))
        self.envoyer(0, string(nom))
        while True:
            i, p = self.recevoir()
            if i == 3:
                self.comp = p.varint()
            elif i == 2:
                self.uuid = p.string()
                break
            elif i == 0:
                raise RuntimeError(p.string())
        threading.Thread(target=self.boucle, daemon=True).start()
        threading.Thread(target=self.bouger, daemon=True).start()
        self.attendre(lambda: self.pos, 'spawn')

    def envoyer(self, id_, data=b''):
        p = varint(id_) + data
        if self.comp is not None:
            p = varint(len(p)) + zlib.compress(p) if len(p) >= self.comp else b'\0' + p
        with self.verrou:
            self.sock.sendall(varint(len(p)) + p)

    def recevoir(self):
        n = i = 0
        while True:
            b = self.flux.read(1)
            if not b:
                raise EOFError
            n |= (b[0] & 127) << i
            i += 7
            if b[0] < 128:
                break
        p = Lecteur(self.flux.read(n))
        if self.comp is not None:
            taille = p.varint()
            if taille:
                p = Lecteur(zlib.decompress(p.data[p.i:]))
        return p.varint(), p

    def boucle(self):
        try:
            while True:
                self.traiter(*self.recevoir())
        except (OSError, EOFError, ValueError):
            self.ferme = True

    def bouger(self):
        while not self.ferme:
            time.sleep(.05)
            if self.pos and self.vie > 0:
                try:
                    with self.verrou:
                        self.envoyer(4, struct.pack('>ddd?', *self.pos, True))
                except OSError:
                    return

    def traiter(self, i, p):
        if i == 0:
            self.envoyer(0, varint(p.varint()))
        elif i == 1:
            self.eid, _, self.dimension = p.f('iBb')
        elif i == 2:
            self.chat.append(texte(p.string()))
        elif i == 6:
            self.vie = p.f('f')
        elif i == 7:
            self.dimension = p.f('i')
        elif i == 8:
            x, y, z, yaw, pitch, drapeaux = p.f('dddffb')
            vieux = self.pos or (0, 0, 0)
            nouvelle = tuple(v + (vieux[k] if drapeaux >> k & 1 else 0) for k, v in enumerate((x, y, z)))
            with self.verrou:
                self.envoyer(6, struct.pack('>dddff?', *nouvelle, 0, 0, True))
                self.pos = nouvelle
        elif i == 0x0C:
            eid = p.varint()
            self.entites[p.lire(16).hex()] = eid
        elif i == 0x1D:
            if p.varint() == self.eid:
                effet, niveau = p.f('bb')
                self.effets.add((effet, niveau + 1))
        elif i == 0x23:
            bloc = p.position()
            self.blocs[bloc] = p.varint() >> 4
        elif i == 0x2A:
            self.particules += 1
        elif i == 0x2D:
            fenetre, type_ = p.f('B'), p.string()
            self.contenu = {}
            self.fenetre = (fenetre, type_)
        elif i == 0x2E:
            self.fenetre = None
        elif i == 0x2F:
            fenetre, n = p.f('bh')
            if fenetre >= 0:
                (self.contenu if fenetre else self.inventaire)[n] = p.slot()
        elif i == 0x30:
            fenetre, n = p.f('Bh')
            slots = {k: p.slot() for k in range(n)}
            if fenetre:
                self.contenu = slots
            else:
                self.inventaire = slots
        elif i == 0x32:
            fenetre, action, ok = p.f('bh?')
            if not ok:
                self.envoyer(0x0F, struct.pack('>bh?', fenetre, action, True))
        elif i == 0x3A:
            self.suggestions = {p.string() for _ in range(p.varint())}
        elif i == 0x3C:
            nom, action = p.string(), p.f('b')
            if action == 1:
                self.scores.pop(nom, None)
            else:
                p.string()
                self.scores[nom] = p.varint()
        elif i == 0x3E:
            nom, mode = p.string(), p.f('b')
            e = self.equipes.setdefault(nom, {'prefixe': '', 'joueurs': set()})
            if mode in (0, 2):
                p.string()
                e['prefixe'] = p.string()
                p.string()
                e['tir_ami'] = p.f('b') & 1
                p.string()
                p.f('b')
            if mode in (0, 3, 4):
                joueurs = {p.string() for _ in range(p.varint())}
                e['joueurs'] = e['joueurs'] - joueurs if mode == 4 else e['joueurs'] | joueurs
        elif i == 0x40:
            self.chat.append('KICK ' + texte(p.string()))
        elif i == 0x45:
            if p.varint() in (0, 1):
                self.titres.append(texte(p.string()))
        elif i == 0x47:
            p.string()
            self.pied_de_tab = texte(p.string())

    def attendre(self, condition, quoi, delai=5):
        fin = time.time() + delai
        while time.time() < fin:
            if condition():
                return
            time.sleep(.03)
        raise AssertionError(f'{self.nom} : {quoi} (chat : {self.chat[-4:]}, vie {self.vie}, position {self.pos}, déconnecté {self.ferme})')

    def quitter(self):
        self.sock.shutdown(socket.SHUT_RDWR)
        self.attendre(lambda: self.ferme, 'déconnexion')

    def oublier(self):
        self.chat.clear()
        self.titres.clear()

    def attend_chat(self, morceau, delai=5):
        self.attendre(lambda: any(morceau in c for c in list(self.chat)), f'message attendu "{morceau}"', delai)

    def dire(self, message, attendu=None):
        self.oublier()
        self.envoyer(1, string(message))
        if attendu:
            self.attend_chat(attendu)

    def completer(self, debut):
        self.suggestions = None
        self.envoyer(0x14, string(debut) + b'\0')
        self.attendre(lambda: self.suggestions is not None, f'complétion de "{debut}"')
        return self.suggestions

    def couleur(self, joueur):
        return next((e['prefixe'] for e in list(self.equipes.values()) if joueur in e['joueurs']), None)

    def tableau(self):
        return re.sub('§.', '', '\n'.join(sorted(self.scores, key=self.scores.get, reverse=True)))

    def main(self, slot):
        self.envoyer(9, struct.pack('>h', slot))

    def objet(self, slot=0):
        item = self.inventaire.get(36 + slot)
        return item.brut if item else struct.pack('>h', -1)

    def regarder(self, yaw, pitch):
        self.envoyer(5, struct.pack('>ff?', yaw, pitch, True))

    def casser(self, x, y, z):
        self.envoyer(7, b'\0' + position(x, y, z) + b'\1')
        self.envoyer(7, b'\2' + position(x, y, z) + b'\1')

    def cliquer(self, x, y, z, face=1, slot=0):
        self.envoyer(8, position(x, y, z) + bytes([face]) + self.objet(slot) + b'\x08\x08\x08')

    def utiliser(self, slot=0):
        self.envoyer(8, b'\xff' * 8 + b'\xff' + self.objet(slot) + b'\0\0\0')

    def frapper(self, autre):
        cible = autre.uuid.replace('-', '')
        self.attendre(lambda: cible in self.entites, f'voir {autre.nom}')
        self.envoyer(2, varint(self.entites[cible]) + varint(1))

    def fenetre_clic(self, slot, bouton=0):
        self.action += 1
        item = self.contenu.get(slot)
        self.envoyer(0x0E, struct.pack('>BhbhB', self.fenetre[0], slot, bouton, self.action, 0)
                     + (item.brut if item else struct.pack('>h', -1)))
        time.sleep(.15)

    def ouvrir(self, x, y, z):
        self.fenetre = None
        self.cliquer(x, y, z)
        self.attendre(lambda: self.fenetre and self.contenu, 'fenêtre ouverte')

    def fermer(self):
        if self.fenetre:
            self.envoyer(0x0D, bytes([self.fenetre[0]]))
            self.fenetre = None

    def reapparaitre(self):
        self.envoyer(0x16, varint(0))
