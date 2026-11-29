"""Animations du Dragon Squelette Royal (format GeckoLib / Bedrock).

Les angles sont ecrits ici dans le sens direct, comme pour le modele, pour le
cote gauche (_l) ; le cote droit (_r) est obtenu par symetrie.
"""
import json

# aile repliee contre le flanc (ajoute a la pose de repos)
FOLD = {'wing1': (72, -45, 20), 'wing2': (0, -158, 0), 'wing3': (0, 168, 0)}
SIDED = ('wing1', 'wing2', 'wing3', 'arm1', 'arm2', 'hand', 'leg1', 'leg2', 'foot')


def conv(v, side):
    rx, ry, rz = v
    if side < 0:
        ry, rz = -ry, -rz
    return [round(-rx, 2), round(-ry, 2), round(rz, 2)]


def track(keys, side=1, pos=False):
    """keys : {temps: (x,y,z)} ou un seul (x,y,z)."""
    if isinstance(keys, tuple):
        keys = {0.0: keys}
    out = {}
    for t, v in sorted(keys.items()):
        vec = [round(-v[0] if side > 0 else v[0], 2), round(v[1], 2), round(v[2], 2)] if pos else conv(v, side)
        out['%.2f' % t] = {'vector': vec, 'easing': 'easeInOutSine'}
    return out


def anim(length, loop, bones):
    data = {'animation_length': length, 'bones': {}}
    if loop is True:
        data['loop'] = True
    elif loop == 'hold':
        data['loop'] = 'hold_on_last_frame'
    for name, chans in bones.items():
        sides = [('_l', 1), ('_r', -1)] if name in SIDED else [('', 1)]
        for suf, s in sides:
            b = {}
            if 'rot' in chans:
                r = chans['rot']
                if suf == '_r' and 'rot_r' in chans:
                    r = chans['rot_r']
                b['rotation'] = track(r, s)
            if 'pos' in chans:
                b['position'] = track(chans['pos'], 1, pos=True)
            data['bones'][name + suf] = b
    return data


def fold(extra=None):
    d = {k: {'rot': v} for k, v in FOLD.items()}
    for k, v in (extra or {}).items():
        d[k] = v
    return d


def sway(amp, period, phase=0.0, axis=1):
    keys = {}
    for i in range(5):
        t = period * i / 4
        val = [0, amp, 0, -amp, 0][(i + int(phase * 4)) % 4] if i < 4 else [0, amp, 0, -amp][int(phase * 4) % 4]
        v = [0, 0, 0]
        v[axis] = val
        keys[round(t, 2)] = tuple(v)
    return keys


def build():
    A = {}
    A['idle'] = anim(4.0, True, fold({
        'body': {'rot': {0: (0, 0, 0), 2: (-1.5, 0, 0), 4: (0, 0, 0)}, 'pos': {0: (0, 0, 0), 2: (0, -0.8, 0), 4: (0, 0, 0)}},
        'wing1': {'rot': {0: FOLD['wing1'], 2: (FOLD['wing1'][0], FOLD['wing1'][1], FOLD['wing1'][2] + 3), 4: FOLD['wing1']}},
        'neck1': {'rot': {0: (0, 0, 0), 2: (4, 0, 0), 4: (0, 0, 0)}},
        'neck2': {'rot': {0: (0, 0, 0), 2: (-2, 0, 0), 4: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 1: (-2, 7, 0), 2: (0, 0, 0), 3: (-2, -7, 0), 4: (0, 0, 0)}},
        'jaw': {'rot': {0: (0, 0, 0), 1.4: (-7, 0, 0), 2.2: (0, 0, 0), 4: (0, 0, 0)}},
        'tail1': {'rot': sway(5, 4.0)},
        'tail2': {'rot': sway(7, 4.0, 0.25)},
        'tail3': {'rot': sway(9, 4.0, 0.5)},
        'tail4': {'rot': sway(11, 4.0, 0.75)},
    }))
    A['walk'] = anim(2.0, True, fold({
        'body': {'pos': {0: (0, 0, 0), 0.5: (0, -1.5, 0), 1: (0, 0, 0), 1.5: (0, -1.5, 0), 2: (0, 0, 0)},
                 'rot': {0: (0, -2, 0), 1: (0, 2, 0), 2: (0, -2, 0)}},
        'arm1': {'rot': {0: (22, 0, 0), 1: (-22, 0, 0), 2: (22, 0, 0)}, 'rot_r': {0: (-22, 0, 0), 1: (22, 0, 0), 2: (-22, 0, 0)}},
        'arm2': {'rot': {0: (-5, 0, 0), 0.5: (-30, 0, 0), 1: (0, 0, 0), 2: (-5, 0, 0)},
                 'rot_r': {0: (0, 0, 0), 1: (-5, 0, 0), 1.5: (-30, 0, 0), 2: (0, 0, 0)}},
        'leg1': {'rot': {0: (-20, 0, 0), 1: (20, 0, 0), 2: (-20, 0, 0)}, 'rot_r': {0: (20, 0, 0), 1: (-20, 0, 0), 2: (20, 0, 0)}},
        'leg2': {'rot': {0: (0, 0, 0), 1.5: (25, 0, 0), 2: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0), 0.5: (25, 0, 0), 1: (0, 0, 0), 2: (0, 0, 0)}},
        'neck1': {'rot': {0: (0, 0, 0), 0.5: (3, 0, 0), 1: (0, 0, 0), 1.5: (3, 0, 0), 2: (0, 0, 0)}},
        'head': {'rot': {0: (0, 4, 0), 1: (0, -4, 0), 2: (0, 4, 0)}},
        'tail1': {'rot': sway(8, 2.0)},
        'tail2': {'rot': sway(10, 2.0, 0.25)},
        'tail3': {'rot': sway(12, 2.0, 0.5)},
        'tail4': {'rot': sway(14, 2.0, 0.75)},
    }))
    A['fly'] = anim(1.6, True, {
        'body': {'pos': {0: (0, 0, 0), 0.8: (0, 4, 0), 1.6: (0, 0, 0)}, 'rot': {0: (2, 0, 0), 0.8: (-2, 0, 0), 1.6: (2, 0, 0)}},
        'wing1': {'rot': {0: (0, 0, 14), 0.8: (0, 6, -40), 1.6: (0, 0, 14)}},
        'wing2': {'rot': {0: (0, 0, 8), 0.35: (0, -4, 24), 1.0: (0, 6, -18), 1.6: (0, 0, 8)}},
        'wing3': {'rot': {0: (0, 0, 2), 0.5: (0, -6, 26), 1.15: (0, 6, -22), 1.6: (0, 0, 2)}},
        'arm1': {'rot': (-35, 0, 0)}, 'arm2': {'rot': (75, 0, 0)}, 'hand': {'rot': (20, 0, 0)},
        'leg1': {'rot': (-55, 0, 0)}, 'leg2': {'rot': (50, 0, 0)}, 'foot': {'rot': (-40, 0, 0)},
        'neck1': {'rot': {0: (-18, 0, 0), 0.8: (-14, 0, 0), 1.6: (-18, 0, 0)}},
        'neck2': {'rot': (-6, 0, 0)},
        'head': {'rot': {0: (16, 0, 0), 0.8: (12, 0, 0), 1.6: (16, 0, 0)}},
        'tail1': {'rot': {0: (-12, 0, 0), 0.8: (-8, 0, 0), 1.6: (-12, 0, 0)}},
        'tail2': {'rot': {0: (-6, -10, 0), 0.8: (-2, 0, 0), 1.6: (-6, -10, 0)}},
        'tail3': {'rot': {0: (6, -12, 0), 0.8: (0, 0, 0), 1.6: (6, -12, 0)}},
        'tail4': {'rot': {0: (10, -8, 0), 0.8: (4, 4, 0), 1.6: (10, -8, 0)}},
    })
    A['attack'] = anim(1.2, False, {
        'neck1': {'rot': {0: (0, 0, 0), 0.35: (18, 0, 0), 0.55: (-24, 0, 0), 1.2: (0, 0, 0)}},
        'neck2': {'rot': {0: (0, 0, 0), 0.35: (10, 0, 0), 0.55: (-10, 0, 0), 1.2: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.35: (12, 0, 0), 0.55: (-18, 0, 0), 1.2: (0, 0, 0)}},
        'jaw': {'rot': {0: (0, 0, 0), 0.3: (-38, 0, 0), 0.55: (12, 0, 0), 0.75: (-6, 0, 0), 1.2: (0, 0, 0)}},
        'arm1': {'rot': {0: (0, 0, 0), 0.4: (60, 0, -10), 0.65: (-15, 0, 0), 1.2: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
        'arm2': {'rot': {0: (0, 0, 0), 0.4: (-45, 0, 0), 0.65: (-5, 0, 0), 1.2: (0, 0, 0)}, 'rot_r': {0: (0, 0, 0)}},
    })
    A['breath'] = anim(2.0, False, {
        'neck1': {'rot': {0: (0, 0, 0), 0.4: (26, 0, 0), 0.7: (-12, 0, 0), 1.7: (-12, 0, 0), 2.0: (0, 0, 0)}},
        'neck2': {'rot': {0: (0, 0, 0), 0.4: (10, 0, 0), 0.7: (-6, 0, 0), 1.7: (-6, 0, 0), 2.0: (0, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.4: (16, 0, 0), 0.7: (-14, 0, 0), 0.9: (-14, 4, 0), 1.1: (-14, -4, 0), 1.3: (-14, 4, 0),
                         1.5: (-14, -4, 0), 1.7: (-14, 0, 0), 2.0: (0, 0, 0)}},
        'jaw': {'rot': {0: (0, 0, 0), 0.5: (-42, 0, 0), 1.7: (-40, 0, 0), 2.0: (0, 0, 0)}},
    })
    A['death'] = anim(3.0, 'hold', {
        'body': {'pos': {0: (0, 0, 0), 0.8: (0, 2, 0), 2.2: (0, -24, 0), 3.0: (0, -25, 0)},
                 'rot': {0: (0, 0, 0), 0.8: (6, 0, 0), 2.2: (-4, 0, 14), 3.0: (-4, 0, 16)}},
        'neck1': {'rot': {0: (0, 0, 0), 0.6: (30, 0, 0), 2.0: (-38, 0, 0), 3.0: (-40, 0, 0)}},
        'neck2': {'rot': {0: (0, 0, 0), 0.6: (10, 0, 0), 2.0: (-16, 0, 0), 3.0: (-16, 0, 0)}},
        'neck3': {'rot': {0: (0, 0, 0), 2.0: (10, 0, 0)}},
        'head': {'rot': {0: (0, 0, 0), 0.6: (14, 0, 0), 2.0: (-6, 0, -18), 3.0: (-6, 0, -20)}},
        'jaw': {'rot': {0: (0, 0, 0), 0.6: (-45, 0, 0), 2.0: (-30, 0, 0), 3.0: (-28, 0, 0)}},
        'wing1': {'rot': {0: (0, 0, 0), 0.6: (0, 0, 22), 2.2: (0, -18, -30), 3.0: (0, -18, -32)}},
        'wing2': {'rot': {0: (0, 0, 0), 2.2: (0, 0, 8), 3.0: (0, 0, 8)}},
        'wing3': {'rot': {0: (0, 0, 0), 2.2: (0, 10, 4), 3.0: (0, 10, 4)}},
        'arm1': {'rot': {0: (0, 0, 0), 2.2: (55, 0, 20), 3.0: (55, 0, 20)}},
        'arm2': {'rot': {0: (0, 0, 0), 2.2: (-80, 0, 0), 3.0: (-80, 0, 0)}},
        'leg1': {'rot': {0: (0, 0, 0), 2.2: (40, 0, 25), 3.0: (40, 0, 25)}},
        'leg2': {'rot': {0: (0, 0, 0), 2.2: (-60, 0, 0), 3.0: (-60, 0, 0)}},
        'tail1': {'rot': {0: (0, 0, 0), 2.2: (-14, 10, 0)}},
        'tail2': {'rot': {0: (0, 0, 0), 2.2: (0, 14, 0)}},
        'tail3': {'rot': {0: (0, 0, 0), 2.2: (0, 18, 0)}},
    })
    return A


def pose(name, t):
    """Pose (pour les apercus) : {os: (rx,ry,rz,px,py,pz)} au temps t, sans lissage."""
    A = build()[name]
    out = {}
    for bone, ch in A['bones'].items():
        side = -1 if bone.endswith('_r') else 1
        r = (0, 0, 0)
        p = (0, 0, 0)
        if 'rotation' in ch:
            v = interp(ch['rotation'], t)
            r = (-v[0], -v[1] * 1, v[2])
        if 'position' in ch:
            v = interp(ch['position'], t)
            p = (-v[0], v[1], v[2])
        out[bone] = (r[0], r[1], r[2], p[0], p[1], p[2])
    return out


def interp(keys, t):
    ks = sorted((float(k), v['vector']) for k, v in keys.items())
    if t <= ks[0][0]:
        return ks[0][1]
    for (t0, a), (t1, b) in zip(ks, ks[1:]):
        if t0 <= t <= t1:
            f = (t - t0) / (t1 - t0) if t1 > t0 else 0
            return [a[i] + (b[i] - a[i]) * f for i in range(3)]
    return ks[-1][1]


def export(path):
    with open(path, 'w') as fh:
        json.dump({'format_version': '1.8.0', 'animations': build()}, fh, indent=1)
