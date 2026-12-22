"""Nocturn, le dragon de Sanguina, Reine des Vampires : une grande wyverne de nuit.

Meme silhouette que la Wyverne d'orage (debout comme un rapace, ailes-bras, dard en fer de fleche), mais plus grande,
ecailles noires a reflets prune, ventre et membranes violets, membranes dechirees aux bords rouge sang,
veines, yeux et gueule rouges.
"""
import commun  # noqa: F401
import matieres
import wyverne

NOM = 'dragon_nocturn'
ECHELLE = 0.82


def build(selle_visible=True):
    m = wyverne.build(selle_visible, palette='nocturne', nom=NOM, echelle=ECHELLE)
    # apres palette() (qui remet les reglages a zero) : toile trouee, braises rouges entre les ecailles
    matieres.TROUS[0] = 0.42
    matieres.BRAISE[0] = 0.05
    return m


if __name__ == '__main__':
    mod = build()
    print(len(mod.bones), 'os', sum(len(x.cubes) for x in mod.bones), 'cubes')
