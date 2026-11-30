"""Animations de la Wyverne d'orage : meme squelette que le Dragon de Feu (elle marche sur ses poignets, ailes repliees),
en plus vif."""
import anim_feu


def build():
    A = anim_feu.build()
    # tout est un peu plus rapide : petite bete nerveuse
    for nom in ('walk', 'run', 'fly', 'idle'):
        an = A[nom]
        k = 0.8
        an['animation_length'] = round(an['animation_length'] * k, 4) if 'animation_length' in an else None
        for piste in an['bones'].values():
            for canal, v in piste.items():
                if isinstance(v, dict):
                    piste[canal] = {('%g' % round(float(t) * k, 4)): x for t, x in v.items()}
    return A
