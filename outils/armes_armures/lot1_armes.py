"""Lot 1 (squelettes et necromancie) : nouvelles textures des 5 armes.

On garde les modeles (silhouettes) et on repeint en 256x256 :
os vieilli et fissure, fer noirci et rouille, cuir tresse, sang seche, runes pourpres.
Usage : python3 outils/armes_armures/lot1_armes.py [--ecrire]
"""
import os
import sys

import numpy as np

import peinture as P
from peinture import (os_, fer_noir, cuir, bois_sombre, rune, sang_seche, melange, bruit, fbm)

CUSTOM = os.path.join(P.ASSETS, 'models/custom')


def fil(base, dist, largeur=0.5, couleur=(200, 202, 212), force=0.9):
    m = np.clip(1 - dist / largeur, 0, 1) ** 0.8 * force
    return melange(base, couleur, m)


# ---------------------------------------------------------------- Epee Squelettique
def epee_squelettique():
    _, faces = P.faces_modele(os.path.join(CUSTOM, 'eppesquelette3.json'))
    sil = P.Silhouette(faces)

    def mat(Pp, N, F, s, t):
        z = Pp[:, 2]
        d = sil.distance(Pp)
        lame = os_(Pp, 3, vieux=0.05)
        lame = fil(lame, d, 0.35, (238, 232, 214), 0.7)
        # gorge centrale de la lame : sillon sombre
        gorge = (d > 1.0) & (z > 9) & (z < 26)
        lame = np.where(gorge[:, None], lame * 0.62, lame)
        garde = fer_noir(Pp, 4, rouille=0.35)
        poignee = cuir(Pp, 2, 1)
        pommeau = os_(Pp, 8, vieux=0.35) * 0.9
        rgb = np.where((z > 7.5)[:, None], lame, garde)
        rgb = np.where((z < 2.2)[:, None], poignee, rgb)
        rgb = np.where((z < -3.8)[:, None], pommeau, rgb)
        # orbites du crane du pommeau : petite lueur
        oeil = (z < -5) & (z > -8) & (np.abs(Pp[:, 0] - 3.3) < 0.6) & (bruit(Pp, 3, 2) > 0.62)
        rgb = np.where(oeil[:, None], rune(Pp, 1), rgb)
        return rgb, 255
    return 'eppesquelette3', ['textureepeesquelette3'], mat


# ---------------------------------------------------------------- Charognarde
def charognarde():
    _, faces = P.faces_modele(os.path.join(CUSTOM, 'epee_squelettique4.json'))
    sil = P.Silhouette(faces)

    def mat(Pp, N, F, s, t):
        z = Pp[:, 2]
        d = sil.distance(Pp)
        lame = fer_noir(Pp, 11, rouille=0.22)
        # dents de scie : fil irregulier, plus clair par endroits
        dent = bruit(Pp * np.array([0, 0, 1.0]), 1.4, 5) > 0.45
        lame = fil(lame, d, 0.4 + 0.25 * dent, (178, 176, 182), 0.85)
        pres = np.clip(1.2 - d, 0, 1)
        lame = melange(lame, sang_seche(lame, Pp, 3, dose=0.35), pres)
        os_garde = os_(Pp, 12, vieux=0.25)
        poignee = cuir(Pp, 2, 4)
        pommeau = fer_noir(Pp, 13, rouille=0.6)
        rgb = np.where((z > 2.0)[:, None], lame, os_garde)
        rgb = np.where((z < -6.2)[:, None], poignee, rgb)
        rgb = np.where((z < -12.0)[:, None], pommeau, rgb)
        # gemme sombre dans la garde
        gemme = (np.abs(z + 2.0) < 1.0) & (np.abs(Pp[:, 0] - 8.2) < 0.9)
        rgb = np.where(gemme[:, None], rune(Pp, 3), rgb)
        return rgb, 255
    return 'epee_squelettique4', ['textureepeesquelettique4'], mat


# ---------------------------------------------------------------- Hache Mortuaire
def hache_mortuaire():
    _, faces = P.faces_modele(os.path.join(CUSTOM, 'hache_squelettique_2.json'))
    tete = [f for f in faces if f.centre_elem[2] < 4.5]
    sil = P.Silhouette(tete)

    def mat(Pp, N, F, s, t):
        z, x = Pp[:, 2], Pp[:, 0]
        d = sil.distance(Pp)
        fer = fer_noir(Pp, 21, rouille=0.3)
        fer = fil(fer, d, 0.6, (190, 192, 204), 0.85)
        fer = melange(fer, sang_seche(fer, Pp, 8, dose=0.3), np.clip(1.0 - d, 0, 1))
        # rune gravee au coeur du fer
        coeur = (d > 1.2) & (np.abs(fbm(Pp, 0.9, 31, 2) - 0.5) < 0.035)
        fer = np.where(coeur[:, None], rune(Pp, 4), fer)
        epines = os_(Pp, 22, vieux=0.2)
        manche = bois_sombre(Pp, 2, 5)
        bague = fer_noir(Pp, 23, rouille=0.2) * 1.15
        largeur = F.taille[0]
        rgb = manche
        anneau = (z > 4.5) & (np.abs(x - 8.1) > 0.62)
        rgb = np.where(anneau[:, None], bague, rgb)
        rgb = np.where(((z > 9) & (z < 15))[:, None], cuir(Pp, 2, 6), rgb)
        rgb = np.where((z <= 4.5)[:, None], fer, rgb)
        # les longues pointes du dessus et du dos sont en os
        pointe = (z <= 4.5) & ((z < -9.5) | (x < 3.2) | (x > 17.0)) & (largeur < 3.5)
        rgb = np.where(pointe[:, None], epines, rgb)
        rgb = np.where((z > 26.5)[:, None], bague, rgb)
        return rgb, 255
    return 'hache_squelettique_2', ['texture_hache_squelettique_2'], mat


# ---------------------------------------------------------------- Galop macabre (lance)
def galop_macabre():
    def mat(Pp, N, F, s, t):
        z = Pp[:, 2]
        r = np.hypot(Pp[:, 0] - 7.55, Pp[:, 1] - 8.0)
        hampe = os_(Pp, 41, vieux=0.1)
        # anneaux de vertebres tous les 3 blocs
        verte = ((z + 14) % 3.0) < 0.5
        hampe = np.where(verte[:, None], hampe * 0.68, hampe)
        pointe = fer_noir(Pp, 42, rouille=0.15)
        pointe = fil(pointe, np.abs(r - 0) * 0 + np.clip(z + 12, 0, 9), 3.0, (196, 198, 210), 0.6)
        rondelle = fer_noir(Pp, 43, rouille=0.4)
        bord = r > 1.9
        rondelle = np.where(bord[:, None], os_(Pp, 44, vieux=0.3), rondelle)
        ang = np.arctan2(Pp[:, 1] - 8.0, Pp[:, 0] - 7.55)
        motif = (r > 1.0) & (r < 1.5) & ((ang * 8 / np.pi) % 2 < 0.5)
        rondelle = np.where(motif[:, None], rune(Pp, 6), rondelle)
        poignee = cuir(Pp, 2, 7)
        pommeau = fer_noir(Pp, 45, rouille=0.3)
        rgb = hampe
        rgb = np.where((z < -8.5)[:, None], pointe, rgb)
        rgb = np.where(((z > 12.0) & (z < 17.2))[:, None], rondelle, rgb)
        rgb = np.where((z >= 17.2)[:, None], poignee, rgb)
        rgb = np.where(((z >= 17.2) & (r > 0.75))[:, None], pommeau, rgb)
        rgb = np.where((z > 26.5)[:, None], pommeau, rgb)
        rgb = sang_seche(rgb, Pp, 12, dose=0.12)
        return rgb, 255
    return 'lance_squelettique', ['texture_lance_suelettique'], mat


# ---------------------------------------------------------------- Jumelles Trancheuses
def jumelles():
    _, faces = P.faces_modele(os.path.join(CUSTOM, 'lame_double_faux.json'))
    lames = [f for f in faces if abs(f.centre_elem[0] - 7.6) > 1.1 and (f.centre_elem[2] < -2 or f.centre_elem[2] > 17)]
    sil = P.Silhouette(lames)

    def mat(Pp, N, F, s, t):
        z, x = Pp[:, 2], Pp[:, 0]
        d = sil.distance(Pp)
        # lames d'obsidienne : noir violace, reflets, fil pourpre incandescent
        n = fbm(Pp, 0.8, 51)
        lame = melange((30, 26, 38), (70, 52, 86), np.clip((n - 0.45) * 2.5, 0, 1))
        lame = lame * (0.95 + 0.1 * bruit(Pp, 3, 52)[:, None])
        veine = np.abs(fbm(Pp, 1.8, 53, 2) - 0.5) < 0.025
        lame = np.where(veine[:, None], np.array([150, 30, 52.0]), lame)
        lame = fil(lame, d, 0.55, (226, 52, 66), 0.95)
        lame = fil(lame, d, 0.18, (255, 150, 140), 0.9)
        hampe = fer_noir(Pp, 54, rouille=0.1)
        grip = cuir(Pp, 2, 8)
        garde = melange((150, 116, 54), (96, 74, 40), bruit(Pp, 3, 55))  # or terni
        cote = np.abs(x - 7.6)
        sur_lame = (cote > 1.1) & ((z < -2) | (z > 17))
        rgb = hampe
        prise = ((z > -1) & (z < 3.5)) | ((z > 13.5) & (z < 17.5))
        rgb = np.where(prise[:, None], grip, rgb)
        arc = (z > 3.5) & (z < 13.8) & (x < 7.0)
        rgb = np.where(arc[:, None], garde, rgb)
        bout = (z < -14.5) | (z > 30.5)
        rgb = np.where(bout[:, None], garde, rgb)
        rgb = np.where(sur_lame[:, None], lame, rgb)
        return rgb, 255
    return 'lame_double_faux', ['texture_lame_doube_faux'], mat


ARMES = [
    ('epeesqueletique', epee_squelettique),
    ('epeesquelettique_4', charognarde),
    ('hachesquelettique', hache_mortuaire),
    ('lancesquelettique', galop_macabre),
    ('lamedoublefauxnecromancie', jumelles),
]


def fabriquer(ecrire=False, dossier='/tmp/lot1'):
    os.makedirs(dossier, exist_ok=True)
    out = {}
    for item, f in ARMES:
        modele, textures, mat = f()
        img, _ = P.peindre(os.path.join(CUSTOM, modele + '.json'), mat)
        img.save(os.path.join(dossier, item + '.png'))
        out[item] = img
        if ecrire:
            for t in textures:
                img.save(os.path.join(P.ASSETS, 'textures/blocks', t + '.png'))
                # la particule (morceaux quand l'objet casse) reprend la meme texture
                img.save(os.path.join(P.ASSETS, 'textures/items', t + '.png'))
    return out


if __name__ == '__main__':
    fabriquer('--ecrire' in sys.argv)
