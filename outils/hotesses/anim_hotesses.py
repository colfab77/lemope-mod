"""Animations des hotesses : celles d'Aetheria (et des elfes), sans les os qu'elles n'ont pas.
- maitresse de guilde : 'idle' = mains jointes devant elle, droite et digne (l'attente d'Aetheria) ;
- Veloria : 'idle' = main sur la hanche, comme sur son portrait (le repos d'Aetheria)."""
import chemins_hotesses  # noqa: F401
import anim_aetheria

GARDER = ('idle', 'walk', 'death', 'attente', 'analyse')


def build(model, nom):
    A = anim_aetheria.build()
    os_ = set(model.by_name)
    out = {}
    for k in GARDER:
        if k not in A:
            continue
        an = A[k]
        for o in list(an['bones']):
            if o not in os_:
                an['bones'].pop(o)
        out[k] = an
    if nom == 'maitresse_guilde' and 'attente' in out:
        out['idle'] = out['attente']
    # le registre reste au bras gauche : pas d'animation sur arme_g
    for an in out.values():
        an['bones'].pop('arme_g', None)
        an['bones'].pop('arme', None)
    return out
