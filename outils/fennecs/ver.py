"""Ver des sables geant : il dort sous la dune et en jaillit.

Construit couche le long de -Z (comme une queue de scorpion) puis dresse par l'os du premier anneau (90 degres) :
on peut ainsi poser les plaques d'armure en vraies voutes autour de l'axe. Sept anneaux en chaine (l'animation
le fait onduler), chacun cuirasse sur le dos et garni d'une epine ; tete en capsule blindee plus large que le corps,
qui s'ouvre en quatre machoires-petales garnies de crocs sur une gueule a anneaux de dents ;
une dune de sable a sa base (elle reste visible quand il est enfoui).
Unites : pixels, sol a y = 0, la gueule vers -Z une fois dresse.
"""
import math
import commun  # noqa: F401
from geo import Model
from formes import chanfrein, ovoide
from scarabee import voute

SKINS = ['dune', 'os', 'braise', 'rouille']
R0 = 13.0
N = 14
H = 10.0
PLI = 3.0          # courbure de repos par anneau (degres)
PLI_TETE = 40.0
RAYONS = [0.6, 0.76, 0.88, 0.96] + [1.0 - 0.012 * k for k in range(N - 4)]
Z0 = 0.0           # la base (au sol) dans le repere couche ; le corps s'etend vers -Z


def ver(m):
    m.bone('root', None, [0, 0, 0])
    # ---------------------------------------------------------------- dune a la base (reste visible enfoui)
    m.bone('dune', 'root', [0, 0, 0])
    for k, (r, y, hh) in enumerate(((27, 0, 2.6), (22, 2.4, 2.2), (17, 4.4, 1.8), (13.5, 6.0, 1.4))):
        for ang in range(0, 180, 30):
            a = math.radians(ang + k * 15)
            m.segment('dune', [-math.cos(a) * r, y + hh / 2, -math.sin(a) * r], [math.cos(a), 0, math.sin(a)], 2 * r, r * 0.55, hh, 'w_sand')
    # ---------------------------------------------------------------- anneaux (repere couche : de la base z = Z0 vers la tete z = 0)
    par = 'root'
    for k in range(N):
        za = Z0 - k * H                 # debut de l'anneau (cote base)
        nom = 'anneau%d' % (k + 1)
        m.bone(nom, par, [0, 0, za], [90, 0, 0] if k == 0 else [-PLI, 0, 0])
        r = R0 * RAYONS[k]
        zs = za + (6.0 if k == 0 else 0.6)
        ovoide(m, nom, [0, 0, zs], [0, 0, za - H - 0.4], r, 'w_skin', n=2, ep=1.0, bouts=0.88)
        # cuirasse dorsale (le dos = +Y couche = l'arriere une fois dresse) : plaques en voute
        for s in (1, -1):
            voute(m, nom, s, 0.0, 0.0, r + 1.6, 18, 90, 3, 2.4, za - H + 0.2, H + 0.4, 'w_plate')
        # epine sur la crete, pointee vers le haut et l'arriere
        m.horn(nom, [0, r + 2.6, za - H * 0.55], [0, 1, -0.7], 7.0 - k * 0.35, 3.0, 'w_teeth', bend=(0, -0.1, -0.25), parts=3)
        if k % 2 == 1 and k > 1:      # rangees d'epines laterales
            for sd in (1, -1):
                m.horn(nom, [sd * (r + 0.6), r * 0.35, za - H * 0.5], [sd, 0.45, -0.25], 4.2, 2.0, 'w_teeth', bend=(0, -0.05, -0.2), parts=2)
        if k == 0:                    # queue en pointe (sous le sable quand il se dresse)
            m.horn(nom, [0, 0, zs - 1.0], [0, -0.15, 1], 16.0, r * 1.5, 'w_plate', bend=(0, 0.1, 0), parts=4)
        par = nom
    # ---------------------------------------------------------------- tete : capsule blindee plus large que le corps
    m.bone('tete', par, [0, 0, Z0 - N * H], [-PLI_TETE, 0, 0])
    h = 'tete'
    Rt = 14.5
    zt = Z0 - N * H
    ovoide(m, h, [0, 0, zt + 2.0], [0, 0, zt - 16.0], Rt, 'w_skin', n=4, ep=1.0, bouts=0.82, oeuf=-0.25)
    for s in (1, -1):
        voute(m, h, s, 0.0, 0.0, Rt + 1.4, -20, 90, 5, 2.6, zt - 15.0, 15.0, 'w_plate')
        for k in range(3):                                             # yeux en grappe
            m.cube(h, [s * (Rt + 1.0) - 1.0, -2.0 - k * 2.2, zt - 12.0 + k * 1.6], [2.0, 1.6, 1.6], 'w_eye')
    m.cube(h, [-1.0, Rt + 2.6, zt - 14.0], [2.0, 2.4, 14.0], 'w_plate')   # crete
    for k in range(3):
        m.horn(h, [0, Rt + 4.0, zt - 11.0 + k * 4.5], [0, 1, 0.5], 5.5 - k, 2.6, 'w_teeth', bend=(0, -0.1, 0.2), parts=2)
    # gueule : disque rouge, deux anneaux de dents qui pointent vers le fond
    zf = zt - 16.0
    m.cube(h, [-Rt * 0.86, -Rt * 0.86, zf - 0.8], [Rt * 1.72, Rt * 1.72, 1.0], 'w_mouth')
    for anneau, (rr, nb) in enumerate(((Rt * 0.64, 12), (Rt * 0.38, 8))):
        for i in range(nb):
            a = 2 * math.pi * (i + 0.5 * anneau) / nb
            p = [math.cos(a) * rr, math.sin(a) * rr, zf - 0.8]
            m.horn(h, p, [-math.cos(a) * 0.8, -math.sin(a) * 0.8, -0.6], 4.4 - anneau, 1.7 - anneau * 0.3, 'w_teeth', parts=2)
    # quatre machoires-petales (ouvertes en grand par l'animation)
    for nom, ang in (('machoire_haut', 90), ('machoire_bas', -90), ('machoire_g', 180), ('machoire_d', 0)):
        a = math.radians(ang)
        nx, ny = math.cos(a), math.sin(a)
        base = [nx * Rt * 0.84, ny * Rt * 0.84, zf + 1.0]
        m.bone(nom, h, base)
        roll = ang - 90
        _, p = m.segment(nom, base, [-nx * 0.3, -ny * 0.3, -1], 10.0, Rt * 1.25, 3.0, 'w_plate', roll=roll)
        m.segment(nom, [base[0] - nx * 1.6, base[1] - ny * 1.6, base[2]], [-nx * 0.3, -ny * 0.3, -1], 9.4, Rt * 1.1, 0.8, 'w_mouth', roll=roll)
        _, q = m.segment(nom, p, [-nx * 0.66, -ny * 0.66, -1], 7.0, Rt * 0.7, 2.6, 'w_plate', roll=roll)
        m.horn(nom, q, [-nx * 0.9, -ny * 0.9, -0.4], 4.6, 2.4, 'w_teeth', parts=2)
        for t_, off in ((0.3, -0.32), (0.3, 0.32), (0.62, -0.16), (0.62, 0.16)):
            px = base[0] + (q[0] - base[0]) * t_ - ny * off * Rt
            py = base[1] + (q[1] - base[1]) * t_ + nx * off * Rt
            pz = base[2] + (q[2] - base[2]) * t_
            m.horn(nom, [px - nx * 2.0, py - ny * 2.0, pz], [-nx, -ny, 0.3], 4.4, 1.7, 'w_teeth', parts=2)


def build():
    m = Model('ver_des_sables')
    ver(m)
    chanfrein(m, seuil=2.0, frac=0.2, maxi=1.6)
    return m
