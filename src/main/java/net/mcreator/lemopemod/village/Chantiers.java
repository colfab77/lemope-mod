package net.mcreator.lemopemod.village;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.Tags;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.SoundType;
import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.guilde.Territoires;
import net.mcreator.lemopemod.guilde.HotelDeVilleBlock;
import net.mcreator.lemopemod.guilde.GuildeReseau;

import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;

/**
 * Les chantiers des cites : le terrain est aplani colonne par colonne, puis le batiment monte bloc par bloc.
 * Un seul chantier avance a la fois dans une cite, celui qui a ses materiaux, seulement la ou le monde est charge.
 */
@Mod.EventBusSubscriber
public final class Chantiers {
	/** Changer un bloc sans que ses voisins reagissent : le plan contient deja les bons raccords. */
	private static final int SANS_VOISINS = 2 | 16;
	/** Profondeur maximale du remblai sous le terrain, et hauteur degagee au-dessus. */
	private static final int REMBLAI = 16, DEGAGER = 40;
	/** Joueurs qui regardent leur cite d'en haut. */
	private static final Set<UUID> VUES = new HashSet<>();
	private static final String[] FAMILLES = {"bois", "pierre", "verre", "laine"};

	private Chantiers() {
	}

	// ---------------------------------------------------------------- demandes du joueur

	static void demande(ServerPlayerEntity p, CompoundNBT t) {
		String quoi = t.getString("quoi");
		if (quoi.equals(VillageReseau.FERMER)) {
			VUES.remove(p.getUniqueID());
			return;
		}
		Territoires.Cite c = Territoires.citeDe(p.getServer(), p.getUniqueID());
		if (c == null || !c.contient(p.world.getDimensionKey().getLocation().toString(), p.getPosition(), 8)) {
			dire(p, TextFormatting.RED + "Tu dois être dans ta cité.");
			return;
		}
		ServerWorld w = p.getServerWorld();
		switch (quoi) {
			case VillageReseau.OUVRIR :
				VUES.add(p.getUniqueID());
				envoyer(p, c, true);
				return;
			case VillageReseau.POSER :
				poser(p, w, c, t);
				break;
			case VillageReseau.RETIRER :
				if (c.chantiers.removeIf(ch -> ch.id == t.getInt("id")))
					dire(p, TextFormatting.YELLOW + "Retiré du plan. Les blocs déjà posés restent en place.");
				break;
			case VillageReseau.REPARER :
				for (Chantier ch : c.chantiers)
					if (ch.id == t.getInt("id") && ch.fini) {
						ch.fini = false;
						ch.averti = false;
						ch.etape = ch.colonnes(); // les blocs deja en place sont sautes
					}
				break;
			case VillageReseau.DEPOSER :
				deposer(p, c);
				break;
			default :
				return;
		}
		Territoires.garder(p.getServer());
		envoyer(p, c, false);
	}

	private static void dire(ServerPlayerEntity p, String m) {
		p.sendStatusMessage(new StringTextComponent(m), true);
		CompoundNBT t = new CompoundNBT();
		t.putString("message", m);
		GuildeReseau.envoyer(p, GuildeReseau.VUE_MESSAGE, t);
	}

	private static void poser(ServerPlayerEntity p, ServerWorld w, Territoires.Cite c, CompoundNBT t) {
		Chantier ch = Chantier.lire(t);
		if (ch == null || Modele.de(ch.bat) == null)
			return;
		if (ch.bat == Batiment.HOTEL_DE_VILLE)
			ch.coin = Chantier.coinHotel(c.pos, ch.tour);
		String r = Terrain.refus(w, c.pos, c.rayon(), c.niveau, c.chantiers, ch);
		if (r == null && ch.bat != Batiment.HOTEL_DE_VILLE && Math.abs(Terrain.niveau(w, ch)[0] - ch.coin.getY()) > 8)
			r = "Trop loin du sol.";
		if (r != null) {
			dire(p, TextFormatting.RED + r);
			return;
		}
		int id = 1;
		for (Chantier o : c.chantiers)
			id = Math.max(id, o.id + 1);
		ch.id = id;
		ch.etape = 0;
		ch.fini = false;
		ch.surface = surface(w, ch);
		c.chantiers.add(ch);
		w.playSound(null, ch.devant(), SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 0.4F, 1.4F);
		dire(p, TextFormatting.GOLD + ch.bat.titre + TextFormatting.YELLOW + " : le chantier est ouvert.");
	}

	/** Le bloc le plus courant a la surface du terrain. */
	private static String surface(ServerWorld w, Chantier ch) {
		Map<String, Integer> n = new HashMap<>();
		String mieux = "minecraft:grass_block";
		for (int x = 0; x < ch.largeur(); x++)
			for (int z = 0; z < ch.profondeur(); z++) {
				int wx = ch.coin.getX() + x, wz = ch.coin.getZ() + z;
				BlockState s = w.getBlockState(new BlockPos(wx, Terrain.sol(w, wx, wz), wz));
				if (s.getMaterial().isLiquid() || s.hasTileEntity() || s.isIn(Tags.Blocks.ORES) || s.getBlock().getRegistryName() == null)
					continue;
				String id = s.getBlock().getRegistryName().toString();
				if (n.merge(id, 1, Integer::sum) > n.getOrDefault(mieux, 0) || n.size() == 1)
					mieux = id;
			}
		return mieux;
	}

	// ---------------------------------------------------------------- materiaux

	/** Ce qui manque encore pour finir tous les chantiers, en demi-unites. */
	private static int[] besoins(Territoires.Cite c) {
		int[] b = new int[Modele.FAMILLES];
		for (Chantier ch : c.chantiers) {
			int[] r = ch.reste();
			for (int f = 0; f < b.length; f++)
				b[f] += r[f];
		}
		for (int f = 0; f < b.length; f++)
			b[f] = Math.max(0, b[f] - c.stock[f]);
		return b;
	}

	/** { famille, valeur en demi-unites } de cet objet, ou null s'il ne sert pas aux chantiers. */
	private static int[] valeur(Item i) {
		if (i.isIn(ItemTags.PLANKS))
			return new int[]{Modele.BOIS, 2};
		if (i.isIn(ItemTags.LOGS))
			return new int[]{Modele.BOIS, 8};
		if (i.isIn(Tags.Items.COBBLESTONE) || i.isIn(Tags.Items.STONE) || i.isIn(ItemTags.STONE_BRICKS))
			return new int[]{Modele.PIERRE, 2};
		if (i.isIn(Tags.Items.GLASS))
			return new int[]{Modele.VERRE, 2};
		if (i.isIn(Tags.Items.GLASS_PANES))
			return new int[]{Modele.VERRE, 1};
		if (i.isIn(ItemTags.WOOL))
			return new int[]{Modele.LAINE, 2};
		return null;
	}

	/** Prend dans le sac (pas dans la barre rapide) seulement ce dont les chantiers ont besoin. */
	private static void deposer(ServerPlayerEntity p, Territoires.Cite c) {
		int[] b = besoins(c);
		if (p.isCreative()) {
			for (int f = 0; f < b.length; f++)
				c.stock[f] += b[f];
			dire(p, TextFormatting.GREEN + "Mode créatif : tous les matériaux sont fournis.");
			return;
		}
		int pris = 0;
		for (int i = 9; i < p.inventory.mainInventory.size(); i++) {
			ItemStack s = p.inventory.mainInventory.get(i);
			int[] v = s.isEmpty() || s.hasTag() ? null : valeur(s.getItem());
			if (v == null || b[v[0]] <= 0)
				continue;
			int n = Math.min(s.getCount(), (b[v[0]] + v[1] - 1) / v[1]);
			s.shrink(n);
			b[v[0]] -= n * v[1];
			c.stock[v[0]] += n * v[1];
			pris += n;
		}
		p.inventory.markDirty();
		p.container.detectAndSendChanges();
		for (Chantier ch : c.chantiers)
			ch.averti = false;
		dire(p, pris > 0 ? TextFormatting.GREEN + "Déposé : " + pris + " objets."
				: TextFormatting.YELLOW + "Rien d'utile dans ton sac (la barre rapide n'est pas touchée).");
	}

	// ---------------------------------------------------------------- envoi au joueur

	private static void envoyer(ServerPlayerEntity p, Territoires.Cite c, boolean ouvre) {
		CompoundNBT t = new CompoundNBT();
		t.putBoolean("ouvre", ouvre);
		t.putLong("pos", c.pos.toLong());
		t.putString("nom", c.nom());
		t.putString("age", c.age());
		t.putInt("niveau", c.niveau);
		t.putInt("rayon", c.rayon());
		t.putIntArray("stock", c.stock);
		t.putIntArray("besoins", besoins(c));
		ListNBT l = new ListNBT();
		for (Chantier ch : c.chantiers)
			l.add(ch.ecrire());
		t.put("chantiers", l);
		GuildeReseau.envoyer(p, GuildeReseau.VUE, t);
	}

	// ---------------------------------------------------------------- travail

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		MinecraftServer s = net.minecraftforge.fml.server.ServerLifecycleHooks.getCurrentServer();
		if (s == null)
			return;
		int tic = s.getTickCounter();
		for (Territoires.Cite c : Territoires.cites(s)) {
			if (c.chantiers.isEmpty())
				continue;
			boolean builder = false, ouvert = false;
			for (Chantier ch : c.chantiers) {
				builder |= ch.fini && ch.bat == Batiment.BUILDER;
				ouvert |= !ch.fini;
			}
			if (!ouvert || !builder && tic % 2 != 0)
				continue;
			ServerWorld w = monde(s, c.dim);
			if (w == null)
				continue;
			for (Chantier ch : c.chantiers)
				if (!ch.fini && Terrain.charge(w, ch) && avancer(w, c, ch)) {
					Territoires.garder(s);
					break;
				}
		}
		if (tic % 10 == 0 && !VUES.isEmpty())
			VUES.removeIf(id -> {
				ServerPlayerEntity p = s.getPlayerList().getPlayerByUUID(id);
				Territoires.Cite c = p == null ? null : Territoires.citeDe(s, id);
				if (c == null)
					return true;
				envoyer(p, c, false);
				return false;
			});
	}

	private static ServerWorld monde(MinecraftServer s, String dim) {
		for (ServerWorld w : s.getWorlds())
			if (w.getDimensionKey().getLocation().toString().equals(dim))
				return w;
		return null;
	}

	/** Un pas de travail. Faux si ce chantier attend des materiaux. */
	private static boolean avancer(ServerWorld w, Territoires.Cite c, Chantier ch) {
		Modele m = Modele.de(ch.bat);
		if (m == null)
			return false;
		int colonnes = ch.colonnes();
		if (ch.etape < colonnes) {
			for (int i = 0; i < 3 && ch.etape < colonnes; i++)
				colonne(w, c, ch, m, ch.etape++);
			return true;
		}
		for (int saut = 0; saut < 300 && ch.etape - colonnes < m.blocs.size(); saut++) {
			Modele.Bloc b = m.blocs.get(ch.etape - colonnes);
			BlockPos p = ch.monde(m, b.p);
			BlockState voulu = ch.etat(b.etat), la = w.getBlockState(p);
			if (b.etat.getBlock() instanceof HotelDeVilleBlock) {
				// le bloc de la cite ne se remplace jamais : on le tourne seulement vers la facade
				if (la.getBlock() == voulu.getBlock() && la != voulu)
					w.setBlockState(p, voulu, SANS_VOISINS);
				ch.etape++;
				continue;
			}
			if (la.getBlock() == voulu.getBlock() || p.equals(c.pos) || la.getBlockHardness(w, p) < 0) {
				ch.etape++;
				continue;
			}
			for (int f = 0; f < b.cout.length; f++)
				if (b.cout[f] > c.stock[f]) {
					manque(w, c, ch, f);
					return false;
				}
			for (int f = 0; f < b.cout.length; f++)
				c.stock[f] -= b.cout[f];
			mettre(w, ch, p, voulu, la);
			if (ch.bat.pilotis() && b.p.getY() == 0 && b.etat.isIn(BlockTags.LOGS))
				for (BlockPos q = p.down(); q.getY() > p.getY() - REMBLAI && !w.getBlockState(q).getMaterial().blocksMovement(); q = q.down())
					w.setBlockState(q, voulu, SANS_VOISINS); // les pilotis descendent jusqu'au fond
			ch.etape++;
			ch.averti = false;
			return true;
		}
		if (ch.etape - colonnes >= m.blocs.size())
			finir(w, c, ch, m);
		return true;
	}

	private static void mettre(ServerWorld w, Chantier ch, BlockPos p, BlockState voulu, BlockState la) {
		if (voulu.getMaterial().blocksMovement())
			for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, new AxisAlignedBB(p), v -> !v.isSpectator())) {
				BlockPos d = ch.devant();
				e.setPositionAndUpdate(d.getX() + 0.5, Terrain.sol(w, d.getX(), d.getZ()) + 1, d.getZ() + 0.5); // jamais mure dedans
			}
		if (la.hasTileEntity())
			w.destroyBlock(p, true); // un coffre pose entre-temps : son contenu tombe
		w.setBlockState(p, voulu, SANS_VOISINS);
		if (voulu.getMaterial() == Material.AIR)
			return;
		w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, voulu), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0);
		if (ch.etape % 3 == 0) {
			SoundType st = voulu.getSoundType();
			w.playSound(null, p, st.getPlaceSound(), SoundCategory.BLOCKS, 0.7F, st.getPitch() * 0.8F);
		}
	}

	private static void manque(ServerWorld w, Territoires.Cite c, Chantier ch, int f) {
		if (ch.averti)
			return;
		ch.averti = true;
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null)
			dire(p, TextFormatting.YELLOW + ch.bat.titre + " : le chantier attend, il manque de quoi continuer (" + FAMILLES[f] + ").");
	}

	private static void finir(ServerWorld w, Territoires.Cite c, Chantier ch, Modele m) {
		ch.fini = true;
		BlockPos d = ch.devant();
		w.playSound(null, d, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.BLOCKS, 0.8F, 1.1F);
		double x = ch.coin.getX() + ch.largeur() / 2.0, z = ch.coin.getZ() + ch.profondeur() / 2.0;
		w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, x, ch.coin.getY() + m.sy / 2.0, z, 80, ch.largeur() / 2.5, m.sy / 3.0, ch.profondeur() / 2.5, 0);
		ServerPlayerEntity p = w.getServer().getPlayerList().getPlayerByUUID(c.proprietaire);
		if (p != null) {
			dire(p, TextFormatting.GOLD + "✦ " + ch.bat.titre + " : terminé !");
			p.sendMessage(new StringTextComponent(TextFormatting.GOLD + "✦ " + ch.bat.titre + TextFormatting.YELLOW + " : le bâtiment est terminé !"), p.getUniqueID());
		}
	}

	// ---------------------------------------------------------------- terrain

	/** Une colonne du terrain : on degage au-dessus, on remblaie en dessous, et on remet la surface. */
	private static void colonne(ServerWorld w, Territoires.Cite c, Chantier ch, Modele m, int n) {
		int x = ch.coin.getX() + n % ch.largeur(), z = ch.coin.getZ() + n / ch.largeur(), y0 = ch.coin.getY();
		int haut = Math.max(y0 + m.sy, Math.min(y0 + DEGAGER, w.getHeight(Heightmap.Type.WORLD_SURFACE, x, z)));
		boolean creuse = Terrain.sol(w, x, z) > y0;
		for (int y = haut; y > y0; y--) {
			BlockPos p = new BlockPos(x, y, z);
			BlockState s = w.getBlockState(p);
			if (s.getMaterial() == Material.AIR || p.equals(c.pos) || s.getBlock() instanceof HotelDeVilleBlock || s.getBlockHardness(w, p) < 0)
				continue;
			if (s.isIn(BlockTags.LOGS))
				c.stock[Modele.BOIS] += 8; // les arbres abattus servent au chantier
			if (s.hasTileEntity())
				w.destroyBlock(p, true);
			else
				w.setBlockState(p, Blocks.AIR.getDefaultState(), SANS_VOISINS);
		}
		if (ch.bat.pilotis())
			return;
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(ch.surface));
		BlockState dessus = (b == null || b == Blocks.AIR ? Blocks.GRASS_BLOCK : b).getDefaultState();
		BlockState dessous = dessus.getMaterial() == Material.ROCK ? dessus : Blocks.DIRT.getDefaultState();
		int fond = y0 - 1;
		while (fond > 1 && fond > y0 - REMBLAI && !porte(w, new BlockPos(x, fond, z)))
			fond--;
		for (int y = fond + 1; y < y0; y++) {
			BlockPos p = new BlockPos(x, y, z);
			if (!w.getBlockState(p).hasTileEntity())
				w.setBlockState(p, dessous, SANS_VOISINS);
		}
		BlockPos p = new BlockPos(x, y0, z);
		BlockState s = w.getBlockState(p);
		if (!s.hasTileEntity() && s.getBlockHardness(w, p) >= 0 && (creuse || !porte(w, p)))
			w.setBlockState(p, dessus, SANS_VOISINS);
		if (n % 4 == 0)
			w.spawnParticle(new BlockParticleData(ParticleTypes.BLOCK, dessus), x + 0.5, y0 + 1.1, z + 0.5, 8, 0.6, 0.2, 0.6, 0);
		if (n % 9 == 0)
			w.playSound(null, p, dessus.getSoundType().getBreakSound(), SoundCategory.BLOCKS, 0.7F, 0.8F);
	}

	private static boolean porte(ServerWorld w, BlockPos p) {
		BlockState s = w.getBlockState(p);
		return !Terrain.pasLeSol(s) && !s.getMaterial().isLiquid();
	}
}
