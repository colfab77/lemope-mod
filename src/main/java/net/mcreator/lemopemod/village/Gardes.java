package net.mcreator.lemopemod.village;

import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.List;
import java.util.ArrayList;

/** Les gardes de la cite : leur experience, leur tenue, et la fenetre ou le joueur les equipe. */
@Mod.EventBusSubscriber
public final class Gardes {
	/** L'entrainement et l'exercice n'apprennent plus rien apres ces niveaux : il faut de vrais combats. */
	private static final int ENTRAINEMENT = 10, EXERCICE = 5;

	private Gardes() {
	}

	/** La tour ou il monte la garde, ou null s'il n'est pas garde. */
	static Chantier tour(Territoires.Cite c, Habitant h) {
		Chantier ch = h.aventure != null ? null : Metiers.poste(c, h);
		return ch != null && ch.bat == Batiment.GARDE ? ch : null;
	}

	// ---------------------------------------------------------------- l'experience

	static void gagner(ServerWorld w, Habitant h, int n) {
		if (h.garde == null || !h.garde.apprendre(n))
			return;
		Entity e = w.getEntityByUuid(h.corps);
		if (!(e instanceof HabitantEntity))
			return;
		((HabitantEntity) e).dire("Niveau " + h.garde.niveau + " !", 80);
		w.playSound(null, e.getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.NEUTRAL, 0.7F, 1.2F);
		w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, e.getPosX(), e.getPosY() + 1.2, e.getPosZ(), 14, 0.5, 0.7, 0.5, 0);
	}

	/** Chaque matin : une journee de ronde. */
	static void journee(ServerWorld w, Territoires.Cite c, Habitant h) {
		if (h.garde != null && h.garde.niveau < ENTRAINEMENT && tour(c, h) != null)
			gagner(w, h, 8);
	}

	/** La cite a repousse une bande : tous ceux qui etaient de garde y gagnent, meme les assommes. */
	static void victoire(ServerWorld w, Territoires.Cite c, int force) {
		for (Habitant h : c.habitants)
			if (h.garde != null && tour(c, h) != null) {
				h.garde.victoires++;
				gagner(w, h, 20 + 2 * force);
			}
	}

	/** Un ennemi tombe sous les coups d'un habitant. */
	@SubscribeEvent
	public static void tombe(LivingDeathEvent e) {
		Entity s = e.getSource().getTrueSource();
		LivingEntity m = e.getEntityLiving();
		if (m.world.isRemote || !(s instanceof HabitantEntity) || ((HabitantEntity) s).habitant() == null || !(m instanceof IMob || Alerte.menace(m)))
			return;
		Habitant h = ((HabitantEntity) s).habitant();
		boolean faux = Raids.faux(m);
		int n = 2 + (int) Math.min(60, m.getMaxHealth() / 5);
		if (h.garde != null && (!faux || h.garde.niveau < EXERCICE))
			gagner((ServerWorld) m.world, h, faux ? (n + 1) / 2 : n);
		else if (h.aventure != null && !faux && h.aventure.apprendre(m.world.rand, Math.max(1, n / 4)))
			((HabitantEntity) s).dire("Niveau " + h.aventure.niveau + " !", 80);
	}

	// ---------------------------------------------------------------- la tenue

	/** Chaque seconde : celui qui n'est plus garde rend ses affaires. */
	static void seconde(ServerWorld w, Territoires.Cite c) {
		for (Habitant h : c.habitants) // meme endormi, il a la vie de son niveau
			if (h.garde != null && tour(c, h) != null && w.getEntityByUuid(h.corps) instanceof HabitantEntity)
				((HabitantEntity) w.getEntityByUuid(h.corps)).getAttribute(net.minecraft.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(h.garde.vie());
		for (Habitant h : c.habitants)
			if (h.garde != null && tour(c, h) == null)
				for (int i = 0; i < h.garde.tenue.length; i++)
					if (!h.garde.tenue[i].isEmpty()) {
						ItemStack s = h.garde.tenue[i];
						h.garde.tenue[i] = ItemStack.EMPTY;
						ranger(w, c, null, s);
					}
	}

	/** Dans cette tour, sinon une autre, sinon l'entrepot, sinon par terre. */
	private static void ranger(ServerWorld w, Territoires.Cite c, Chantier tour, ItemStack s) {
		List<Chantier> ou = new ArrayList<>();
		if (tour != null)
			ou.add(tour);
		for (Batiment b : new Batiment[]{Batiment.GARDE, Batiment.ENTREPOT})
			if (Habitants.trouver(c, b) != null)
				ou.add(Habitants.trouver(c, b));
		s = s.copy();
		for (Chantier ch : ou)
			if (!s.isEmpty() && Terrain.charge(w, ch))
				s = Metiers.ranger(w, ch, s);
		if (!s.isEmpty())
			net.minecraft.block.Block.spawnAsEntity(w, c.pos.up(), s);
	}

	/** Le coffre de sa tour a-t-il mieux a cette place ? Rend l'objet pris, ou vide. */
	static ItemStack prendreMieux(ServerWorld w, Chantier tour, Garde g, int place) {
		float n = Garde.note(g.porte(place, tour.niveauUtile()), place) + 0.1F;
		IItemHandler ou = null;
		int ici = 0;
		for (IItemHandler k : Metiers.stocks(w, tour))
			for (int i = 0; i < k.getSlots(); i++)
				if (Garde.place(k.getStackInSlot(i)) == place && Garde.note(k.getStackInSlot(i), place) > n) {
					n = Garde.note(k.getStackInSlot(i), place);
					ou = k;
					ici = i;
				}
		return ou == null ? ItemStack.EMPTY : ou.extractItem(ici, 1, false);
	}

	/** Il met cet objet ; l'ancien va dans la tour. */
	static void mettre(ServerWorld w, Territoires.Cite c, Habitant h, int place, ItemStack s) {
		ItemStack vieux = h.garde.tenue[place];
		h.garde.tenue[place] = s;
		if (!vieux.isEmpty())
			ranger(w, c, tour(c, h), vieux);
		Entity e = w.getEntityByUuid(h.corps);
		if (e != null)
			w.playSound(null, e.getPosition(), SoundEvents.ITEM_ARMOR_EQUIP_IRON, SoundCategory.NEUTRAL, 0.8F, 1);
		Territoires.garder(w.getServer());
	}

	/** Le joueur lui tend un objet. Vrai si le garde l'a pris. */
	static boolean tendre(ServerPlayerEntity p, Territoires.Cite c, Habitant h, ItemStack s) {
		int place = Garde.place(s);
		if (h.garde == null || place < 0 || tour(c, h) == null || !p.getUniqueID().equals(c.proprietaire))
			return false;
		ItemStack un = ItemHandlerHelper.copyStackWithSize(s, 1), vieux = h.garde.tenue[place];
		if (!p.abilities.isCreativeMode)
			s.shrink(1);
		h.garde.tenue[place] = ItemStack.EMPTY;
		mettre(p.getServerWorld(), c, h, place, un);
		if (!vieux.isEmpty())
			ItemHandlerHelper.giveItemToPlayer(p, vieux);
		return true;
	}

	// ---------------------------------------------------------------- la fenetre du joueur

	/** Vrai si la fenetre s'ouvre : seul le proprietaire de la cite decide. */
	static boolean ouvrir(ServerPlayerEntity p, Territoires.Cite c, int id) {
		if (!p.getUniqueID().equals(c.proprietaire))
			return false;
		envoyer(p, p.getServerWorld(), c, id, true, "");
		return true;
	}

	static void demande(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		String op = t.getString("op"), m = "";
		int id = t.getInt("n"), place = Math.floorMod(t.getInt("place"), Garde.PLACES.length);
		Habitant h = null;
		for (Habitant o : c.habitants)
			if (o.id == id && o.garde != null && tour(c, o) != null)
				h = o;
		if (h != null && op.equals("equiper"))
			m = equiper(p, w, c, h, ItemStack.read(t.getCompound("objet")));
		else if (h != null && op.equals("retirer") && !h.garde.tenue[place].isEmpty()) {
			ItemHandlerHelper.giveItemToPlayer(p, h.garde.tenue[place]);
			h.garde.tenue[place] = ItemStack.EMPTY;
			Territoires.garder(p.getServer());
		} else if (h != null && op.equals("mieux"))
			m = mieux(p, w, c, h);
		envoyer(p, w, c, id, op.equals("ouvrir"), m);
	}

	/** Ou chercher : le sac du joueur, la tour du garde, puis l'entrepot. */
	private static List<IItemHandler> reserves(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Chantier tour) {
		List<IItemHandler> l = new ArrayList<>();
		l.add(new net.minecraftforge.items.wrapper.PlayerMainInvWrapper(p.inventory));
		if (Terrain.charge(w, tour))
			l.addAll(Metiers.stocks(w, tour));
		Chantier e = Habitants.trouver(c, Batiment.ENTREPOT);
		if (e != null && Terrain.charge(w, e))
			l.addAll(Metiers.stocks(w, e));
		return l;
	}

	private static String equiper(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Habitant h, ItemStack voulu) {
		int place = Garde.place(voulu);
		if (place < 0)
			return "";
		List<IItemHandler> ou = reserves(p, w, c, tour(c, h));
		for (int k = 0; k < ou.size(); k++)
			for (int i = 0; i < ou.get(k).getSlots(); i++)
				if (ItemHandlerHelper.canItemStacksStack(ou.get(k).getStackInSlot(i), voulu)) {
					ItemStack s = ou.get(k).extractItem(i, 1, false), vieux = h.garde.tenue[place];
					if (s.isEmpty())
						continue;
					if (k == 0) // ce qui vient du joueur s'echange avec lui
						h.garde.tenue[place] = ItemStack.EMPTY;
					mettre(w, c, h, place, s);
					if (k == 0 && !vieux.isEmpty())
						ItemHandlerHelper.giveItemToPlayer(p, vieux);
					return "";
				}
		return "§cCet objet n'est plus là.";
	}

	/** Le meilleur de chaque place, dans la tour et l'entrepot (le sac du joueur reste a lui). */
	private static String mieux(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, Habitant h) {
		int n = 0;
		Chantier tour = tour(c, h);
		List<IItemHandler> l = reserves(p, w, c, tour);
		l.remove(0);
		for (int place = 0; place < Garde.PLACES.length; place++) {
			float note = Garde.note(h.garde.porte(place, tour.niveauUtile()), place) + 0.1F;
			IItemHandler ou = null;
			int ici = 0;
			for (IItemHandler k : l)
				for (int i = 0; i < k.getSlots(); i++)
					if (Garde.place(k.getStackInSlot(i)) == place && Garde.note(k.getStackInSlot(i), place) > note) {
						note = Garde.note(k.getStackInSlot(i), place);
						ou = k;
						ici = i;
					}
			ItemStack s = ou == null ? ItemStack.EMPTY : ou.extractItem(ici, 1, false);
			if (!s.isEmpty()) {
				mettre(w, c, h, place, s);
				n++;
			}
		}
		return n == 0 ? "§7Rien de mieux dans la tour ni dans l'entrepôt." : "§a" + h.nom + " a changé " + n + (n > 1 ? " pièces." : " pièce.");
	}

	private static void envoyer(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, int id, boolean ouvre, String message) {
		CompoundNBT t = new CompoundNBT();
		ListNBT l = new ListNBT(), o = new ListNBT();
		Habitant choisi = null;
		for (Habitant h : c.habitants) {
			Chantier tour = tour(c, h);
			if (tour == null)
				continue;
			if (h.garde == null)
				h.garde = new Garde();
			if (choisi == null || h.id == id)
				choisi = h;
			Entity e = w.getEntityByUuid(h.corps);
			CompoundNBT x = h.ecrire();
			x.putInt("tour", tour.niveauUtile());
			x.putInt("vieMax", e instanceof LivingEntity ? Math.round(((LivingEntity) e).getMaxHealth()) : h.garde.vie()); // les armures du mod ajoutent des coeurs
			x.putInt("entite", e == null ? -1 : e.getEntityId());
			x.putString("etat", h.soins > 0 ? "À l'infirmerie, encore " + Infirmerie.minutes(c, h) + " min" : h.activite == Habitant.Activite.TRAVAILLE && !h.fait.isEmpty() ? h.fait : h.activite.titre);
			l.add(x);
		}
		if (choisi != null)
			for (IItemHandler k : reserves(p, w, c, tour(c, choisi)))
				for (int i = 0; i < k.getSlots() && o.size() < 150; i++) {
					ItemStack s = k.getStackInSlot(i);
					if (Garde.place(s) >= 0)
						o.add(ItemHandlerHelper.copyStackWithSize(s, 1).write(new CompoundNBT()));
				}
		t.putBoolean("ouvre", ouvre);
		t.putString("message", message);
		t.putLong("hotel", c.pos.toLong());
		t.putInt("choisi", choisi == null ? 0 : choisi.id);
		t.putBoolean("infirmerie", Habitants.trouver(c, Batiment.INFIRMERIE) != null);
		t.put("gardes", l);
		t.put("objets", o);
		GuildeReseau.envoyer(p, GuildeReseau.GARDES, t);
	}
}
