package net.mcreator.lemopemod.invocation;

import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.Util;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Quand on vient lui parler, l'Empereur donne un conseil sur les boss, dans l'ordre du voyage voulu par le proprietaire :
 * geant, mage, T-Rex, reine, dragon, yeti. Le dragon a deux conseils.
 */
public final class ConseilsEmpereur {
	private static final String[] CONSEILS = {
			"Le Géant dort sous son autel. Neuf crânes de cristal le réveillent. Il garde un arc d'os.",
			"Le Mage frappe de loin et sa magie flétrit. Un talisman d'os et de sangtère t'en protège.",
			"Les raptors crient ta position au T-Rex. Tue-les avant de l'approcher.",
			"Ma Reine porte une armure lourde et ses coups sont terribles. Viens bien protégé : je vends des armures.",
			"Le Dragon baisse les cornes avant de charger. Place-toi devant un mur : assommé, il souffre moitié plus.",
			"Quand le Dragon vole, range ton épée. L'arc d'os a été taillé pour lui.",
			"Au-delà de mes terres règne le Grand Yéti. N'y va pas avant d'avoir vaincu le Dragon."};
	private static final String NUMERO = "lemope_empereur_conseil", QUAND = "lemope_empereur_conseil_t";
	private static final int PAUSE = 20 * 60;

	private ConseilsEmpereur() {
	}

	/** Un conseil par minute au plus, l'un apres l'autre. */
	public static void donner(PlayerEntity j) {
		CompoundNBT racine = j.getPersistentData(), d = racine.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		long t = j.world.getGameTime();
		if (d.contains(QUAND) && t >= d.getLong(QUAND) && t < d.getLong(QUAND) + PAUSE)
			return;
		int n = Math.floorMod(d.getInt(NUMERO), CONSEILS.length);
		d.putInt(NUMERO, n + 1);
		d.putLong(QUAND, t);
		racine.put(PlayerEntity.PERSISTED_NBT_TAG, d);
		j.sendMessage(new StringTextComponent(TextFormatting.DARK_PURPLE + "[L'Empereur] " + TextFormatting.WHITE + CONSEILS[n]), Util.DUMMY_UUID);
	}
}
