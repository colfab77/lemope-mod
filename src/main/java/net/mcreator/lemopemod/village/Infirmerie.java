package net.mcreator.lemopemod.village;

import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Effects;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.BedBlock;

import net.mcreator.lemopemod.guilde.Territoires;

import java.util.List;

/**
 * L'Infirmerie : tant qu'elle existe, un habitant qui devrait mourir est seulement assomme. On le couche dans un de ses lits, et il se remet
 * avec le temps, plus vite si quelqu'un y travaille (voir TravailSoigneur) et s'il y a des remedes dans l'entrepot.
 */
public final class Infirmerie {
	/** Les secondes de repos d'un assomme quand personne ne le soigne. */
	static final int DUREE = 900;

	private Infirmerie() {
	}

	/** L'endroit de son lit de malade, ou null s'il n'en a pas encore. */
	static BlockPos lit(Territoires.Cite c, Habitant h) {
		Chantier ch = Habitants.trouver(c, Batiment.INFIRMERIE);
		return ch == null || h.litSoin < 0 ? null : lit(ch, h.litSoin);
	}

	private static BlockPos lit(Chantier ch, int n) {
		List<BlockPos> l = Habitants.litsDuPlan(ch);
		Modele m = Modele.de(ch.bat, ch.niveauUtile());
		return m == null || n >= l.size() ? null : ch.monde(m, l.get(n));
	}

	/** Le premier lit que personne n'occupe, ou -1. */
	private static int libre(ServerWorld w, Territoires.Cite c, Chantier ch) {
		for (int i = 0; lit(ch, i) != null; i++) {
			int n = i;
			if (w.isBlockLoaded(lit(ch, i)) && w.getBlockState(lit(ch, i)).getBlock() instanceof BedBlock && c.habitants.stream().noneMatch(h -> h.soins > 0 && h.litSoin == n))
				return i;
		}
		return -1;
	}

	private static int soignants(Territoires.Cite c, Chantier ch) {
		return (int) c.habitants.stream().filter(h -> h.poste == ch.id && h.soins <= 0).count();
	}

	/** Combien de minutes il lui reste environ. */
	static int minutes(Territoires.Cite c, Habitant h) {
		Chantier ch = Habitants.trouver(c, Batiment.INFIRMERIE);
		return Math.max(1, (h.soins / (1 + (ch == null ? 0 : soignants(c, ch))) + 30) / 60);
	}

	private static void dire(ServerWorld w, Territoires.Cite c, String m) {
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			p.sendMessage(new StringTextComponent(m), p.getUniqueID());
	}

	/** Il allait mourir : vrai si l'infirmerie le sauve. */
	static boolean assommer(ServerWorld w, Territoires.Cite c, HabitantEntity e, Habitant h, DamageSource source) {
		Chantier ch = c == null ? null : Habitants.trouver(c, Batiment.INFIRMERIE);
		if (ch == null || source == DamageSource.OUT_OF_WORLD || !c.habitants.contains(h) || !w.isBlockLoaded(ch.devant()))
			return false;
		w.playSound(null, e.getPosition(), SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, SoundCategory.NEUTRAL, 1, 0.7F);
		w.spawnParticle(ParticleTypes.POOF, e.getPosX(), e.getPosY() + 0.8, e.getPosZ(), 20, 0.4, 0.5, 0.4, 0.02);
		h.soins = DUREE;
		h.fait = "";
		h.remede = false;
		h.litSoin = -1;
		h.litSoin = libre(w, c, ch);
		if (h.aventure != null) // il ne part pas en mission dans cet etat
			h.aventure.repos = Math.max(h.aventure.repos, w.getGameTime() + 20 * DUREE);
		e.tomber(lit(c, h), ch.devant());
		dire(w, c, TextFormatting.GOLD + "✚ " + h.nom + TextFormatting.YELLOW + " est assommé : on le porte à l'infirmerie. " + TextFormatting.GRAY
				+ (h.litSoin < 0 ? "Tous les lits sont pris, il attend son tour." : "Remis dans " + minutes(c, h) + " min environ."));
		Territoires.garder(w.getServer());
		return true;
	}

	/** Chaque seconde : les malades se remettent. */
	static void seconde(ServerWorld w, Territoires.Cite c) {
		Chantier ch = Habitants.trouver(c, Batiment.INFIRMERIE);
		int n = ch == null ? 0 : soignants(c, ch);
		long t = w.getGameTime();
		for (Habitant h : c.habitants) {
			if (h.soins <= 0) { // les blesses des missions guerissent plus vite aussi
				if (n > 0 && h.aventure != null && h.aventure.mission == 0 && h.aventure.repos > t)
					h.aventure.repos = Math.max(t, h.aventure.repos - 20 * n);
				continue;
			}
			if (ch == null) { // plus d'infirmerie : il rentre chez lui
				guerir(w, c, h);
				continue;
			}
			h.nourrir(Math.max(0, 60 - h.faim));
			h.aMange = true;
			BlockPos lit = lit(c, h);
			if (lit == null || w.isBlockLoaded(lit) && !(w.getBlockState(lit).getBlock() instanceof BedBlock))
				h.litSoin = libre(w, c, ch);
			if (h.litSoin < 0)
				continue; // il attend un lit
			h.soins -= 1 + n;
			Entity e = w.getEntityByUuid(h.corps);
			if (h.soins <= 0)
				guerir(w, c, h);
			else if (e instanceof HabitantEntity)
				((HabitantEntity) e).setHealth(Math.max(1, ((HabitantEntity) e).getMaxHealth() * (DUREE - h.soins) / DUREE));
		}
	}

	private static void guerir(ServerWorld w, Territoires.Cite c, Habitant h) {
		h.soins = 0;
		h.litSoin = -1;
		h.remede = false;
		h.vie = h.garde != null ? h.garde.vie() : 20;
		if (h.aventure != null)
			h.aventure.repos = Math.min(h.aventure.repos, w.getGameTime());
		Entity e = w.getEntityByUuid(h.corps);
		if (e instanceof HabitantEntity)
			((HabitantEntity) e).relever();
		dire(w, c, TextFormatting.GREEN + "✚ " + h.nom + " est remis sur pied.");
		Territoires.garder(w.getServer());
	}

	// ---------------------------------------------------------------- les remedes

	/** Les secondes de repos qu'un remede fait gagner (0 : ce n'en est pas un). */
	static int remede(ItemStack s) {
		if (s.isEmpty())
			return 0;
		if (s.getItem() == Items.GOLDEN_APPLE)
			return 600;
		if (s.getItem() == Items.POTION)
			return PotionUtils.getEffectsFromStack(s).stream().anyMatch(x -> x.getPotion() == Effects.INSTANT_HEALTH || x.getPotion() == Effects.REGENERATION) ? 450 : 0;
		String n = s.getItem().getRegistryName() == null ? "" : s.getItem().getRegistryName().getPath();
		return s.getItem() == Items.HONEY_BOTTLE || s.isFood() && n.startsWith("miel") ? 200 : 0;
	}

	/** Prend le plus simple des remedes (le miel avant les potions, la pomme d'or en dernier), ou vide. */
	static ItemStack prendre(ServerWorld w, Territoires.Cite c, Chantier ch) {
		IItemHandler ou = null;
		int ici = 0, mieux = Integer.MAX_VALUE;
		for (IItemHandler k : Bibliotheque.reserves(w, c, ch))
			for (int i = 0; i < k.getSlots(); i++) {
				int n = remede(k.getStackInSlot(i));
				if (n > 0 && n < mieux) {
					mieux = n;
					ou = k;
					ici = i;
				}
			}
		return ou == null ? ItemStack.EMPTY : ou.extractItem(ici, 1, false);
	}
}
