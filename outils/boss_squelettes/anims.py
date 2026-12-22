"""Outils d'animation communs (format GeckoLib / Bedrock), angles dans le sens direct.

Conventions (comme le modele) :
 - rx > 0 : un membre qui pend part vers l'avant ; le torse ou la tete partent en arriere ;
   une machoire se ferme (donc ouvrir = rx < 0).
 - rz > 0 : le membre s'ecarte vers l'exterieur.
On ecrit les valeurs pour le cote gauche (_l) ; le cote droit (_r) est le miroir,
sauf si on donne 'rot_r'.
"""
import json


def conv(v, side):
    rx, ry, rz = v
    if side < 0:
        ry, rz = -ry, -rz
    return [round(-rx, 2), round(-ry, 2), round(rz, 2)]


def track(keys, side=1, pos=False):
    if isinstance(keys, tuple):
        keys = {0.0: keys}
    out = {}
    for t, v in sorted(keys.items()):
        vec = [round(-v[0], 2), round(v[1], 2), round(v[2], 2)] if pos else conv(v, side)
        out['%.2f' % t] = {'vector': vec, 'easing': 'easeInOutSine'}
    return out


def anim(length, loop, bones, sided):
    data = {'animation_length': length, 'bones': {}}
    if loop is True:
        data['loop'] = True
    elif loop == 'hold':
        data['loop'] = 'hold_on_last_frame'
    for name, chans in bones.items():
        sides = [('_l', 1), ('_r', -1)] if name in sided else [('', 1)]
        for suf, s in sides:
            b = {}
            r = chans.get('rot_r' if suf == '_r' and 'rot_r' in chans else 'rot')
            if r is not None:
                b['rotation'] = track(r, s)
            p = chans.get('pos_r' if suf == '_r' and 'pos_r' in chans else 'pos')
            if p is not None:
                b['position'] = track(p, 1, pos=True)
            e = chans.get('ech_r' if suf == '_r' and 'ech_r' in chans else 'ech')
            if e is not None:
                # echelle de l'os autour de son pivot (membrane qui se resserre)
                b['scale'] = {'%.2f' % t: {'vector': [round(x, 3) for x in v], 'easing': 'easeInOutSine'} for t, v in sorted((e if isinstance(e, dict) else {0.0: e}).items())}
            if b:
                data['bones'][name + suf] = b
    return data


def sway(amp, period, axis=1, phase=0):
    vals = [0, amp, 0, -amp, 0]
    keys = {}
    for i in range(5):
        v = [0, 0, 0]
        v[axis] = vals[(i + phase) % 4] if i < 4 else vals[phase % 4]
        keys[round(period * i / 4, 3)] = tuple(v)
    return keys


def interp(keys, t):
    ks = sorted((float(k), v['vector']) for k, v in keys.items())
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, a), (t1, b) in zip(ks, ks[1:]):
        if t0 <= t <= t1:
            f = (t - t0) / (t1 - t0) if t1 > t0 else 0
            return [a[i] + (b[i] - a[i]) * f for i in range(3)]
    return ks[-1][1]


def pose(A, t):
    """Pose pour les apercus : {os: (rx,ry,rz,px,py,pz)} au temps t."""
    out = {}
    for bone, ch in A['bones'].items():
        r = interp(ch['rotation'], t) if 'rotation' in ch else (0, 0, 0)
        p = interp(ch['position'], t) if 'position' in ch else (0, 0, 0)
        out[bone] = (-r[0], -r[1], r[2], -p[0], p[1], p[2])
        if 'scale' in ch:
            out[bone] += tuple(interp(ch['scale'], t))
    return out


def lisser(A, mini=8):
    """Les mouvements echantillonnes (8 cles et plus) passent en lineaire : avec un depart et un arret en douceur
    a chaque cle, une respiration ou une marche avance par saccades."""
    for a in A.values():
        for ch in a['bones'].values():
            for keys in ch.values():
                if len(keys) >= mini:
                    for k in keys.values():
                        k['easing'] = 'linear'
    return A


def export(A, path):
    with open(path, 'w') as fh:
        json.dump({'format_version': '1.8.0', 'animations': A}, fh, indent=1)
