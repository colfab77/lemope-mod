"""Les grands serpents montes : la selle sur la nuque et la pose « monte ».

Quand un joueur monte, le cou s'avance et se couche presque a plat derriere la tete : le cavalier est assis sur la nuque.
Le cou ne bouge plus (la reptation continue dans le corps), pour que le joueur et la selle restent exactement ensemble.
`mesures()` donne les valeurs a recopier dans serpent/Espece.java (selleHaut, selleDevant)."""
import numpy as np
import chemins_serpents  # noqa: F401
import anims
import formes_quadrupedes as FQ
import formes_serpents as F
import geo
import matieres_serpents as mat
from geo import matmul

# module -> (montee absolue de chaque anneau du cou, inclinaison de la tete, anneau de la selle, largeur de l'assise, dessus du dos)
MONTES = {
    'sonnette': ((14, 46, 72, 66, 34, 10, 2), -30, 6, 12, 8.4),
    'quetzal': ((8, 26, 46, 40, 12, 2), -20, 5, 12, 8.6),
    'basilic': ((14, 42, 66, 58, 16, 2), -24, 5, 15, 14.5),
    'givre': ((16, 46, 70, 58, 16, 2), -16, 5, 12, 9.4),
    'givre_cobra': ((14, 40, 66, 78, 62, 28, 8, 0), -20, 7, 12, 9.2),
}


# tapis de selle : fond, ombre, galon
DRAPS = {
    'sonnette': ((30, 58, 140), (16, 30, 82), (232, 180, 70)),
    'quetzal': ((150, 26, 34), (92, 14, 24), (240, 196, 80)),
    'basilic': ((52, 40, 62), (30, 22, 38), (170, 220, 60)),
    'givre': ((226, 232, 242), (150, 170, 200), (70, 120, 200)),
    'givre_cobra': ((150, 24, 34), (90, 14, 24), (236, 240, 248)),
}


def cous(m):
    return sorted((b.name for b in m.bones if b.name.startswith('cou') and b.name[3:].isdigit()), key=lambda n: int(n[3:]))


def seller(m, nom):
    """Ajoute l'os « selle », cache en jeu tant que le serpent n'est pas selle."""
    _, _, k, large, haut = MONTES[nom]
    for n, v in dict(FQ.SELLE, selle_drap=('tissu',) + DRAPS[nom]).items():
        mat.M[n] = (v[0],) + tuple(np.array(c, float) for c in v[1:])
    os = m.by_name['cou%d' % k]
    y0, z = os.pivot[1], os.pivot[2]
    zf = m.by_name['cou%d' % (k + 1)].pivot[2] if 'cou%d' % (k + 1) in m.by_name else z - 11
    FQ.selle(m, os.name, y0 + haut, (z + zf) / 2 + 1, large, tombe=12)


def decalages(m, nom):
    """Rotations a ajouter a la pose de repos pour obtenir la pose montee."""
    montees, tete, _, _, _ = MONTES[nom]
    out, G = {'corps': (0, 0, 0)}, F.ID
    for n, mo in zip(cous(m), montees):
        Gi = F.orient(-1, 0, mo)
        r = F.euler(matmul(F.transpose(G), Gi))
        out[n] = tuple(r[i] - m.by_name[n].rotation[i] for i in range(3))
        G = Gi
    r = F.euler(matmul(F.transpose(G), F.orient(-1, 0, tete)))
    out['tete'] = tuple(r[i] - m.by_name['tete'].rotation[i] for i in range(3))
    return out


def ajouter(A, m, nom):
    b = {n: {'rot': r} for n, r in decalages(m, nom).items()}
    b['corps']['pos'] = (0, 0, 0)
    A['monte'] = anims.anim(1.0, True, b, ())
    return A


def mesures(m, nom):
    """(selleHaut, selleDevant) en blocs : hanches du cavalier, moins les 0,35 bloc que le jeu ajoute."""
    pose = anims.pose(ajouter({}, m, nom)['monte'], 0)
    x, y, z = m.by_name['selle'].pivot
    p = geo.bone_transforms(m, pose)['selle']([x, y + 5.6, z])
    return round(p[1] / 16 - 0.35, 2), round(-p[2] / 16, 2)
