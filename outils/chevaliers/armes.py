"""Les armes de l'Ordre du Serment Brise.

Chaque arme est dessinee debout : le manche suit Y, la main est en y = 0, le tranchant regarde vers -Z.
Toutes les rotations se font autour de X, par pas de 22,5 degres : les memes cubes peuvent donc servir
au modele tenu par le chevalier (GeckoLib) et a l'objet du joueur (modele JSON de Minecraft).
"""


class Pose:
    """Pose une arme sur un os : decalage (la main) et echelle."""
    def __init__(self, m, bone, main, e=1.0):
        self.m, self.bone, self.o, self.e = m, bone, main, e

    def cube(self, x, y, z, sx, sy, sz, mat, rx=0, piv=None, fil='av', rune=False):
        e, o = self.e, self.o
        kw = {}
        if rx:
            p = piv or (x + sx / 2, y + sy / 2, z + sz / 2)
            kw = dict(pivot=[o[i] + p[i] * e for i in range(3)], rotation=[rx, 0, 0])
        c = self.m.cube(self.bone, [o[0] + x * e, o[1] + y * e, o[2] + z * e], [sx * e, sy * e, sz * e], mat, **kw)
        c.fil, c.rune = fil, rune
        return c

    def axe(self, y, h, ep, mat, prof=None):
        """Morceau centre sur le manche."""
        p = prof or ep
        return self.cube(-ep / 2, y, -p / 2, ep, h, p, mat)


def fauchard(a, bas=-13.0, haut=15.0):
    """Fauchard : longue hampe, grande lame courbe, crochet et eperon au dos."""
    a.axe(bas, haut - bas, 1.0, 'k_bois')
    a.axe(bas - 1.0, 2.2, 1.4, 'k_or')
    a.cube(-0.35, bas - 2.6, -0.35, 0.7, 1.8, 0.7, 'k_acier')
    for y in (-3.4, 3.0):
        a.axe(y, 0.7, 1.35, 'k_or')
    a.axe(-2.7, 5.7, 1.2, 'k_cuir')
    y = haut
    a.axe(y - 5.0, 5.2, 1.3, 'k_sombre')                 # attelles
    a.axe(y - 5.4, 0.8, 1.7, 'k_or')
    a.axe(y - 0.4, 1.6, 1.9, 'k_or', 2.6)
    a.cube(-0.55, y + 0.0, -0.55, 1.1, 1.1, 1.1, 'k_cristal', rx=45)
    # lame : trois troncons qui se courbent vers l'avant
    a.cube(-0.3, y + 1.0, -2.6, 0.6, 5.2, 4.0, 'k_lame', rune=True)
    a.cube(-0.29, y + 5.4, -3.0, 0.58, 5.6, 3.9, 'k_lame', rx=-22.5, piv=(0, y + 5.4, 0.9), rune=True)
    a.cube(-0.28, y + 9.6, -3.9, 0.56, 5.0, 3.1, 'k_lame', rx=-45, piv=(0, y + 9.9, -1.2), rune=True)
    a.cube(-0.27, y + 12.4, -6.1, 0.54, 4.6, 1.7, 'k_lame', rx=-67.5, piv=(0, y + 12.6, -4.6))
    a.cube(-0.26, y + 1.2, -4.1, 0.52, 2.0, 2.0, 'k_lame', rx=45)              # talon de la lame
    # au dos : crochet et eperon
    a.cube(-0.3, y + 2.2, 1.0, 0.6, 1.3, 3.6, 'k_sombre', rx=-22.5, piv=(0, y + 2.8, 1.0))
    a.cube(-0.25, y + 3.0, 3.7, 0.5, 3.4, 1.0, 'k_acier', rx=22.5, piv=(0, y + 3.6, 4.2))
    a.cube(-0.3, y + 6.8, 0.2, 0.6, 1.0, 2.6, 'k_sombre', rx=-45, piv=(0, y + 7.2, 0.4))


def marteau(a, bas=-9.0, haut=13.0):
    """Marteau de guerre : masse d'acier fendue autour d'un coeur de corruption, bec de corbin au dos."""
    a.axe(bas, haut - bas, 1.15, 'k_bois')
    a.axe(bas - 1.4, 2.0, 1.8, 'k_or')
    a.cube(-0.6, bas - 2.3, -0.6, 1.2, 1.2, 1.2, 'k_cristal', rx=45)
    for y in (-3.2, 2.8, 8.0):
        a.axe(y, 0.7, 1.55, 'k_or')
    a.axe(-2.5, 5.3, 1.35, 'k_cuir')
    a.axe(haut - 4.0, 4.2, 1.5, 'k_sombre')
    y = haut
    # tete : deux masses autour du coeur
    a.cube(-2.0, y - 0.2, -1.7, 4.0, 5.4, 3.4, 'k_fele')
    a.cube(-2.15, y + 1.2, -1.2, 4.3, 2.6, 2.4, 'k_cristal')
    a.cube(-2.4, y - 0.8, -5.4, 4.8, 6.6, 3.4, 'k_borde')
    a.cube(-2.7, y - 1.2, -6.6, 5.4, 7.4, 1.4, 'k_acier')
    for x in (-2.2, 1.0):                                  # dents de la face de frappe
        for dy in (-0.6, 1.9, 4.4):
            a.cube(x, y + dy, -7.4, 1.2, 1.2, 1.2, 'k_sombre', rx=45)
    a.cube(-0.7, y + 5.0, -4.6, 1.4, 1.2, 6.0, 'k_or')
    a.cube(-0.5, y + 5.4, -0.5, 1.0, 4.2, 1.0, 'k_acier')                  # pointe du dessus
    a.cube(-0.3, y + 9.0, -0.3, 0.6, 1.6, 0.6, 'k_lame')
    # bec au dos
    a.cube(-1.5, y + 0.4, 1.6, 3.0, 4.2, 1.8, 'k_borde')
    a.cube(-1.0, y + 1.4, 3.0, 2.0, 2.4, 3.0, 'k_acier', rx=22.5, piv=(0, y + 2.6, 3.0))
    a.cube(-0.6, y + 0.3, 5.4, 1.2, 1.5, 2.8, 'k_acier', rx=45, piv=(0, y + 1.4, 5.6))
    # eclats de corruption qui percent la masse
    a.cube(-1.4, y + 3.8, 0.0, 0.9, 3.6, 0.9, 'k_cristal', rx=22.5)
    a.cube(0.6, y + 3.6, -1.6, 0.8, 2.8, 0.8, 'k_cristal', rx=-22.5)


def epee(a, longueur=21.0):
    """Epee de chevalier : lame large ebrechee, gouttiere de runes, garde en croissants."""
    a.axe(-2.4, 4.8, 0.95, 'k_cuir')
    a.axe(-3.0, 0.7, 1.3, 'k_or')
    a.cube(-0.65, -4.6, -0.95, 1.3, 1.9, 1.9, 'k_or', rx=45)
    a.cube(-0.75, -4.1, -0.45, 1.5, 0.9, 0.9, 'k_cristal', rx=45)
    # garde
    a.cube(-0.8, 2.3, -1.7, 1.6, 1.4, 3.4, 'k_or')
    a.cube(-0.6, 2.5, -4.4, 1.2, 1.0, 3.0, 'k_or', rx=22.5, piv=(0, 3.0, -1.6))
    a.cube(-0.6, 2.5, 1.4, 1.2, 1.0, 3.0, 'k_or', rx=-22.5, piv=(0, 3.0, 1.6))
    a.cube(-0.45, 3.3, -5.1, 0.9, 2.2, 0.9, 'k_acier', rx=-22.5)
    a.cube(-0.45, 3.3, 4.2, 0.9, 2.2, 0.9, 'k_acier', rx=22.5)
    a.cube(-0.95, 2.5, -0.5, 1.9, 1.0, 1.0, 'k_cristal', rx=45)
    L = longueur
    a.cube(-0.42, 3.6, -1.9, 0.84, 3.4, 3.8, 'k_noire', fil='deux')               # talon
    a.cube(-0.32, 6.6, -1.6, 0.64, L * 0.45, 3.2, 'k_lame', fil='deux', rune=True)
    a.cube(-0.31, 6.4 + L * 0.45, -1.35, 0.62, L * 0.33, 2.7, 'k_lame', fil='deux', rune=True)
    a.cube(-0.30, 5.05 + L * 0.78, -0.95, 0.60, 1.9, 1.9, 'k_lame', rx=45, fil='av')
    a.cube(-0.29, 6.2 + L * 0.78, -0.55, 0.58, 1.8, 1.1, 'k_lame', fil='deux')


def parjure(a):
    """Parjure, l'espadon du Chevalier Maudit : la lame est brisee, la corruption tient les eclats ensemble."""
    a.axe(-5.0, 9.6, 1.3, 'k_cuir')
    for y in (-5.2, -0.4, 3.8):
        a.axe(y, 0.7, 1.7, 'k_or')
    a.cube(-0.9, -7.6, -1.2, 1.8, 2.4, 2.4, 'k_or', rx=45)
    a.cube(-1.0, -6.9, -0.6, 2.0, 1.2, 1.2, 'k_cristal', rx=45)
    # garde : deux ailes crochues
    a.cube(-1.2, 4.3, -2.6, 2.4, 2.2, 5.2, 'k_borde')
    for s in (1, -1):
        z = 2.4 if s > 0 else -6.2
        a.cube(-0.8, 4.8, z, 1.6, 1.4, 3.8, 'k_or', rx=-22.5 * s, piv=(0, 5.4, s * 2.4))
        z = 5.4 if s > 0 else -6.8
        a.cube(-0.6, 5.6, z, 1.2, 4.2, 1.4, 'k_acier', rx=22.5 * s)
    a.cube(-1.45, 4.6, -0.8, 2.9, 1.6, 1.6, 'k_cristal', rx=45)
    # coeur d'energie visible dans les cassures
    a.cube(-0.25, 6.4, -0.8, 0.5, 31.0, 1.6, 'k_cristal')
    a.cube(-0.6, 6.4, -2.9, 1.2, 8.6, 5.8, 'k_noire', fil='deux', rune=True)
    a.cube(-0.6, 14.2, -2.9, 1.2, 2.6, 2.4, 'k_noire', rx=22.5)
    a.cube(-0.6, 16.4, -2.4, 1.2, 7.4, 5.4, 'k_noire', fil='deux', rune=True, rx=0)
    a.cube(-0.55, 22.8, 0.6, 1.1, 3.2, 2.0, 'k_noire', rx=-22.5)
    a.cube(-0.55, 25.6, -2.9, 1.1, 6.6, 4.9, 'k_noire', fil='deux', rune=True)
    a.cube(-0.5, 33.2, -2.0, 1.0, 3.4, 3.4, 'k_noire', rx=45, fil='av')
    a.cube(-0.45, 35.4, -0.9, 0.9, 2.8, 1.6, 'k_noire', fil='deux')
    # eclats qui flottent autour de la lame
    a.cube(-0.4, 15.2, 3.4, 0.8, 2.2, 1.1, 'k_noire', rx=22.5)
    a.cube(-0.4, 24.2, -4.6, 0.8, 2.6, 1.1, 'k_noire', rx=-22.5)
    a.cube(-0.35, 32.0, 2.9, 0.7, 1.8, 0.9, 'k_cristal', rx=22.5)
