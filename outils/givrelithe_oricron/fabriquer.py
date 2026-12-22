"""Ecrit dans le mod l'armure de givrelithe et l'Oricron (armes, minerai, recettes).

Usage (depuis la racine, apres outils/nains/minerais.py) :
    python3 outils/givrelithe_oricron/fabriquer.py

Les anciens modeles des deux armes restent dans le mod (fichiers *_ancien) : on les voit en jeu avec
    /give @p lemopemodv2:lame_oricron{CustomModelData:1}
Pour revenir en arriere pour de bon : python3 outils/givrelithe_oricron/fabriquer.py --anciennes-armes
"""
import json
import os
import sys

from PIL import Image

ICI = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ICI)
import armes as W  # noqa: E402
import armure as G  # noqa: E402
import minerai as M  # noqa: E402
import planche  # noqa: E402
from peinture import ASSETS, RACINE  # noqa: E402

DONNEES = os.path.join(RACINE, 'src/main/resources/data/lemopemodv2')
JAVA = os.path.join(RACINE, 'src/main/java/net/mcreator/lemopemod/item/GivrelithearmureArmorItem.java')

MODELE_JAVA = '''
	/**
	 * Modele de l'armure de givrelithe (genere par outils/givrelithe_oricron/fabriquer.py : ne pas retoucher a la main).
	 */
	public static class ModeleArmureGivrelithe extends EntityModel<Entity> {
		private static ModeleArmureGivrelithe unique;
%(champs)s
		final ModelRenderer vide;

		/** Un seul modele partage : l'armure est dessinee juste apres avoir ete posee. */
		static ModeleArmureGivrelithe get() {
			if (unique == null)
				unique = new ModeleArmureGivrelithe();
			return unique;
		}

		public ModeleArmureGivrelithe() {
			textureWidth = %(tw)d;
			textureHeight = %(th)d;
%(corps)s
			vide = new ModelRenderer(this);
		}

		/** La cape se souleve quand on court. */
		void animer(LivingEntity entity) {
			float course = MathHelper.clamp(entity.limbSwingAmount, 0.0F, 1.0F);
			capeM.rotateAngleX = %(cape)s + course * 0.6F + MathHelper.sin(entity.ticksExisted * 0.08F) * 0.02F;
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green,
				float blue, float alpha) {
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}
'''


def ecrire(chemin, d, serre=False):
    with open(chemin, 'w', encoding='utf-8') as f:
        json.dump(d, f, ensure_ascii=False, **({'separators': (',', ':')} if serre else {'indent': 2}))
        f.write('\n')


def armure():
    m, tout, pos, img = G.construire()
    Image.fromarray(img).save(os.path.join(ASSETS, 'textures/entities/texture_armure_givrelithe.png'))
    for n, ic in planche.icones_armure().items():
        ic.save(os.path.join(ASSETS, 'textures/items', n + '.png'))
    champs, corps = G.F.java_modele(tout, pos)
    noms = [p.nom for p in G.F.toutes(tout)]
    assert len(noms) == len(set(noms)), 'deux pieces portent le meme nom'
    cape = next(p for p in G.F.toutes(tout) if p.nom == 'capeM')
    src = open(os.path.join(ICI, 'GivrelithearmureArmorItem.java.modele'), encoding='utf-8').read()
    src = src.replace('\t// MODELE\n', MODELE_JAVA % {'champs': '\n'.join(champs), 'corps': '\n'.join(corps), 'tw': G.F.TW,
                                                      'th': G.F.TH, 'cape': G.F.f(cape.rot[0])})
    with open(JAVA, 'w', encoding='utf-8') as f:
        f.write(src)
    # le coeur du Grand Yeti au centre du plastron
    ch = os.path.join(DONNEES, 'recipes/givrelithearmure_armor_body_recipe.json')
    r = json.load(open(ch))
    r['key']['4'] = {'item': 'lemopemodv2:coeur_yeti'}
    ecrire(ch, r)


def armes(anciennes=False):
    for item, (_, custom, tex) in W.ARMES.items():
        def modele(suffixe):
            return {'parent': 'lemopemodv2:custom/' + custom + suffixe,
                    'textures': {'0': 'lemopemodv2:blocks/' + tex + suffixe, 'particle': 'lemopemodv2:blocks/' + tex + suffixe}}
        mod, img = W.construire(item)
        ecrire(os.path.join(ASSETS, 'models/custom', custom + '.json'), mod, serre=True)
        img.save(os.path.join(ASSETS, 'textures/blocks', tex + '.png'))
        ecrire(os.path.join(ASSETS, 'models/item', item + '_ancien.json'), modele('_ancien'))
        d = modele('_ancien' if anciennes else '')
        if not anciennes:
            d['overrides'] = [{'predicate': {'custom_model_data': 1}, 'model': 'lemopemodv2:item/' + item + '_ancien'}]
        ecrire(os.path.join(ASSETS, 'models/item', item + '.json'), d)


def oricron():
    for n, ic in M.construire().items():
        ic.save(os.path.join(ASSETS, 'textures', 'blocks' if n.startswith('minerai') else 'items', n + '.png'))
    cle = {'O': {'item': 'lemopemodv2:lingot_oricron'}, 'E': {'item': 'minecraft:emerald'}, 'B': {'item': 'minecraft:bone'}}
    for item, motif in (('lame_oricron', [' O ', 'OEO', 'OBO']), ('lanceoricron', ['OEO', 'OBO', ' B '])):
        ecrire(os.path.join(DONNEES, 'recipes', item + '.json'),
               {'type': 'minecraft:crafting_shaped', 'pattern': motif, 'key': cle, 'result': {'item': 'lemopemodv2:' + item}})


if __name__ == '__main__':
    armure()
    armes('--anciennes-armes' in sys.argv)
    oricron()
    print('ok')
