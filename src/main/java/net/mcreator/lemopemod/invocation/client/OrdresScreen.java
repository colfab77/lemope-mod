package net.mcreator.lemopemod.invocation.client;

import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.text.StringTextComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.ui.client.Theme;
import net.mcreator.lemopemod.ui.client.LemopeUI;
import net.mcreator.lemopemod.ui.client.EcranCreature;
import net.mcreator.lemopemod.ui.client.Decor;
import net.mcreator.lemopemod.ui.client.BoutonDecor;
import net.mcreator.lemopemod.invocation.OrdresReseau;
import net.mcreator.lemopemod.invocation.Invocations;

import java.util.List;
import java.util.ArrayList;

import com.mojang.blaze3d.matrix.MatrixStack;

/** Menu des ordres d'une invocation de nécromancien : Maj + clic droit sur ton Mini Squelette ou ton loup. */
@OnlyIn(Dist.CLIENT)
public class OrdresScreen extends EcranCreature {
	static final Decor.Icone[] ICONES = {Decor.Icone.BOTTE, Decor.Icone.BOUCLIER, Decor.Icone.EPEES, Decor.Icone.FANION, Decor.Icone.COLOMBE};
	static final String[] MOTS = {"Escorte", "Défense", "Attaque", "Rester", "Passif"};
	static final int[] COULEURS = {0xFFCCAA00, 0xFF5FA8F0, 0xFFFF4A40, 0xFFB08AE0, 0xFF7FD08A};
	private static final int ROUGE = 0xFF8A1420;
	private final LivingEntity cible;
	private final BoutonDecor[] ordres = new BoutonDecor[MOTS.length];
	private int mode;
	/** Premier clic sur « Renvoyer » : on demande confirmation. */
	private boolean confirmer;

	public OrdresScreen(LivingEntity cible) {
		super(cible.getType().getName().getString(), Theme.NECROMANCIE);
		this.cible = cible;
		this.mode = cible.getPersistentData().getInt(Invocations.MODE);
	}

	public static void ouvrir(Entity cible) {
		if (cible instanceof LivingEntity)
			Minecraft.getInstance().displayGuiScreen(new OrdresScreen((LivingEntity) cible));
	}

	@Override
	protected LivingEntity cible() {
		return this.cible;
	}

	/** Toutes tes invocations proches, dans un ordre stable. */
	static List<LivingEntity> soldats(Minecraft mc) {
		List<LivingEntity> l = new ArrayList<>();
		for (Entity e : mc.world.getAllEntities())
			if (e instanceof LivingEntity && e.isAlive() && Invocations.SOLDATS.contains(Invocations.id(e)) && e.getDistanceSq(mc.player) < 150 * 150
					&& Invocations.estMaitre(e, mc.player))
				l.add((LivingEntity) e);
		l.sort((a, b) -> Integer.compare(a.getEntityId(), b.getEntityId()));
		return l;
	}

	@Override
	protected List<LivingEntity> toutes() {
		return soldats(this.minecraft);
	}

	@Override
	protected void ouvrirAutre(LivingEntity e) {
		ouvrir(e);
	}

	@Override
	protected String conseil() {
		return "Touche G, bâton en main : ordres à toute la troupe.";
	}

	@Override
	protected void boutons() {
		for (int i = 0; i < MOTS.length; i++) {
			final int m = i;
			ordres[i] = carte(DX + i * 49, 38, 44, ICONES[i], MOTS[i], Invocations.AIDE_SOLDAT[i] + ".", COULEURS[i], () -> {
				OrdresReseau.envoyer(this.cible.getEntityId(), m);
				this.mode = m;
				this.cible.getPersistentData().putInt(Invocations.MODE, m);
				choix();
			});
		}
		action(DX, 128, DW, Decor.Icone.COR, "Viens ici !", "L'appelle tout de suite près de toi.", true, () -> {
			OrdresReseau.envoyer(this.cible.getEntityId(), Invocations.RAPPEL);
			this.closeScreen();
		});
		this.addButton(new BoutonDecor(confirmer ? BoutonDecor.Genre.PRINCIPAL : BoutonDecor.Genre.ACTION, x + DX, y + 152, DW, 18, Decor.Icone.CRANE,
				confirmer ? "Le renvoyer pour de bon ?" : "Renvoyer", "Il retourne à la poussière. C'est définitif.", ROUGE, t, b -> {
					if (confirmer) {
						OrdresReseau.envoyer(this.cible.getEntityId(), Invocations.RENVOYER);
						this.closeScreen();
					} else {
						confirmer = true;
						this.init(this.minecraft, this.width, this.height);
					}
				}));
		choix();
	}

	private void choix() {
		for (int i = 0; i < ordres.length; i++)
			ordres[i].choisie = i == mode;
	}

	@Override
	protected void ordres(MatrixStack ms, int mx, int my) {
		Decor.rubrique(ms, font, Decor.Icone.CRANE, "Que doit-il faire ?", x + DX, y + 22, DW - 24, t.frame);
		List<String> l = LemopeUI.wrap(font, Invocations.AIDE_SOLDAT[Math.max(0, Math.min(MOTS.length - 1, mode))] + ".", DW - 14);
		explication(ms, 88, l.toArray(new String[0]));
	}

	@Override
	protected void etat(MatrixStack ms, int gx, int gy, int gw) {
		Decor.jauge(ms, font, gx, gy, gw, cible.getHealth() / Math.max(1f, cible.getMaxHealth()), 0xFFA01A24,
				(int) Math.ceil(cible.getHealth()) + " / " + (int) cible.getMaxHealth() + " PV");
		LemopeUI.textCentered(ms, font, "À " + (int) cible.getDistance(this.minecraft.player) + " blocs", gx + gw / 2, gy + 17, t.muted);
	}

	@Override
	public void tick() {
		if (!this.cible.isAlive() || this.minecraft == null || this.minecraft.player == null
				|| this.minecraft.player.getDistanceSq(this.cible) > 64 * 64)
			this.closeScreen();
	}
}
