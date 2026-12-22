"""Formes communes : couronnes de fourrure anguleuses, jupes a pans, ramures."""
import math
import random


def anneau(m, bone, y, rx, rz, haut, ep, mat, n=12, evase=12, arc=(0, 360), z0=0.0, irreg=0.0, graine=3, recouvre=1.12):
    """Pans poses en cercle (0 = devant, 90 = cote +1). y = haut des pans ; evase = degres vers l'exterieur en bas."""
    R = random.Random(graine)
    pas = 360.0 / n
    a = arc[0] + pas / 2
    while a < arc[1]:
        r = math.radians(a)
        x, z = math.sin(r) * rx, z0 - math.cos(r) * rz
        norm = math.degrees(math.atan2(math.sin(r) * rz, math.cos(r) * rx))
        tang = math.hypot(math.cos(r) * rx, math.sin(r) * rz)
        bas = haut * math.sin(math.radians(max(0, evase)))                 # largeur prise en bas : pas de jour entre les pans
        larg = 2 * (tang + bas) * math.tan(math.pi / n) * recouvre
        h = haut * (1 + R.uniform(-irreg, irreg))
        m.cube(bone, [x - larg / 2, y - h, z - ep / 2], [larg, h, ep], mat, pivot=[x, y, z],
               rotation=[evase + R.uniform(-30, 30) * irreg, -norm, 0])
        a += pas


def fourrure(m, bone, y, rx, rz, haut, mat='n_fourrure', n=11, ep=1.1, z0=0.0, arc=(0, 360), evase=22, graine=3):
    """Bourrelet de fourrure : deux rangs de touffes en pointe, irreguliers, pas arrondis."""
    anneau(m, bone, y, rx, rz, haut, ep, mat, n=n, evase=evase, arc=arc, z0=z0, irreg=0.28, graine=graine)
    anneau(m, bone, y + haut * 0.3, rx * 0.93, rz * 0.93, haut * 0.8, ep, mat, n=n, evase=evase + 14, arc=(arc[0] + 180 / n, arc[1] + (180 / n if arc[1] - arc[0] >= 360 else 0)),
           z0=z0, irreg=0.28, graine=graine + 1)


def ramure(m, bone, s, base, t, mat='n_ramure', ep=0.8, large=1.0):
    """Ramure de renne : perche courbee vers l'arriere puis vers l'avant, andouillers pointus. t = taille."""
    x, y, z = base
    pts = [(0, 0, 0), (0.28, 0.28, 0.16), (0.52, 0.62, 0.2), (0.6, 0.98, 0.02), (0.5, 1.28, -0.24)]
    pts = [[x + s * p[0] * t * large, y + p[1] * t, z + p[2] * t] for p in pts]
    for i, (p, q) in enumerate(zip(pts, pts[1:])):
        d = [q[k] - p[k] for k in range(3)]
        L = math.sqrt(sum(v * v for v in d))
        e = ep * (1 - 0.17 * i)
        m.segment(bone, p, d, L + 0.3, e, e, mat)
    for i, d, l in ((0, (0.1, 0.5, -1), 0.42), (1, (0.9, 0.7, -0.5), 0.36), (2, (0.7, 0.6, -0.8), 0.42), (3, (0.8, 0.7, 0.3), 0.36), (3, (-0.5, 1, -0.1), 0.34)):
        m.horn(bone, pts[i + (1 if i == 0 else 0)], [s * d[0], d[1], d[2]], l * t, ep * 0.72, mat, bend=(0, 0.25, 0), parts=2)


def etoile(m, bone, c, R, mat, ep=0.5, branches=6):
    """Etoile de neige : branches fines a barbules, dans le plan face a l'avant."""
    x, y, z = c
    for i in range(branches):
        a = 2 * math.pi * i / branches + math.pi / 2
        d = [math.cos(a), math.sin(a), 0]
        _, fin = m.segment(bone, [x, y, z], d, R, ep, ep, mat)
        mi = [x + d[0] * R * 0.55, y + d[1] * R * 0.55, z]
        for k in (1, -1):
            b = a + k * 0.8
            m.segment(bone, mi, [math.cos(b), math.sin(b), 0], R * 0.38, ep * 0.7, ep * 0.7, mat)


def cadeau(m, bone, c, t, mat, h=None, rot=(0, 0, 0)):
    """Paquet : boite, couvercle, ruban croise et noeud anguleux. c = centre du dessous."""
    x, y, z = c
    h = h or t
    k = dict(pivot=[x, y, z], rotation=list(rot))
    m.cube(bone, [x - t / 2, y, z - t / 2], [t, h, t], mat, **k)
    m.cube(bone, [x - t / 2 - 0.25, y + h * 0.74, z - t / 2 - 0.25], [t + 0.5, h * 0.28, t + 0.5], mat, **k)
    l = t * 0.2
    m.cube(bone, [x - l / 2, y - 0.02, z - t / 2 - 0.35], [l, h * 1.05, t + 0.7], 'n_ruban', **k)
    m.cube(bone, [x - t / 2 - 0.35, y - 0.02, z - l / 2], [t + 0.7, h * 1.05, l], 'n_ruban', **k)
    return k
