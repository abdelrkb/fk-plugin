import re
import shutil
import subprocess
import threading
import time
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent


class Serveur:
    def __init__(self, dossier, port):
        self.dossier, self.port = Path(dossier), port
        (self.dossier / 'plugins').mkdir(parents=True)
        shutil.copy(RACINE / 'server/spigot-1.8.8.jar', self.dossier)
        shutil.copy(RACINE / 'plugin/target/FK.jar', self.dossier / 'plugins')
        (self.dossier / 'eula.txt').write_text('eula=true')
        (self.dossier / 'server.properties').write_text(
            f'online-mode=false\nserver-ip=127.0.0.1\nserver-port={port}\nlevel-type=FLAT\n'
            'generate-structures=false\nspawn-monsters=false\nspawn-animals=false\nspawn-npcs=false\n'
            'spawn-protection=0\nview-distance=4\nallow-flight=true\ndifficulty=1\n')
        (self.dossier / 'bukkit.yml').write_text('settings:\n  connection-throttle: 0\n')

    def demarrer(self):
        self.lignes = []
        self.process = subprocess.Popen(
            [str(RACINE / 'tools/jdk8/bin/java.exe'), '-Xmx700M', '-Dfile.encoding=UTF-8', '-jar',
             'spigot-1.8.8.jar', 'nogui'], cwd=self.dossier, stdin=subprocess.PIPE,
            stdout=subprocess.PIPE, stderr=subprocess.STDOUT, encoding='utf-8', errors='replace')
        threading.Thread(target=self.lire, daemon=True).start()
        self.attendre('Done (', 90)

    def lire(self):
        for ligne in self.process.stdout:
            self.lignes.append(re.sub('\x1b\\[[0-9;]*m', '', ligne.rstrip()))

    def attendre(self, motif, delai=5, debut=0):
        fin = time.time() + delai
        while time.time() < fin:
            for ligne in self.lignes[debut:]:
                if re.search(motif if motif != 'Done (' else 'Done \\(', ligne):
                    return ligne
            if self.process.poll() is not None:
                break
            time.sleep(.03)
        raise AssertionError(f'console : "{motif}" attendu, reçu {self.lignes[max(debut, len(self.lignes) - 5):]}')

    def cmd(self, commande, attendu=None):
        debut = len(self.lignes)
        self.process.stdin.write(commande + '\n')
        self.process.stdin.flush()
        return self.attendre(attendu, debut=debut) if attendu else None

    def bloc(self, x, y, z, attendu, nbt=''):
        fin = time.time() + 3
        while True:
            ligne = self.cmd(f'minecraft:testforblock {x} {y} {z} {attendu} -1 {nbt}',
                             'Successfully found|The block at|did not|tile entity|had the')
            if 'Successfully' in ligne:
                return
            if time.time() > fin:
                raise AssertionError(f'bloc {x} {y} {z} : {attendu} attendu, {ligne}')
            time.sleep(.1)

    def arreter(self):
        if self.process.poll() is None:
            try:
                self.cmd('stop')
                self.process.wait(20)
            except (OSError, subprocess.TimeoutExpired):
                self.process.kill()

    def erreurs(self):
        return [l for l in self.lignes if re.search(r'Exception|\bat fr\.fk|ERROR|SEVERE|Could not pass', l)]
