package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.tags.BlockTags;
import net.minecraft.block.CropsBlock;
import net.minecraft.block.BlockState;
import net.minecraftforge.common.Tags;
import java.util.Optional;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;

import java.util.List;

/**
 * Collier Ligavox : le systeme de communication invente par Aetheria. Il donne des ordres a tous tes compagnons.
 * - vise et clic droit (jusqu'a 48 blocs) : un arbre, un filon, un champ, un coffre deviennent une tache ;
 *   une creature : ils l'attaquent ; un autre bloc : ils y vont et tiennent la position ;
 * - clic droit sur un de tes compagnons, accroupi, ou vers le ciel : le menu (attitudes, sac, tenue...).
 */
public class Ligavox extends Item {
	private static Ligavox instance;

	public Ligavox() {
		super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
		instance = this;
	}

	public static Item objet() {
		return instance;
	}

	static List<Compagnon> mesCompagnons(PlayerEntity p) {
		return p.world.getEntitiesWithinAABB(Compagnon.class, p.getBoundingBox().grow(128, 64, 128), c -> c.isAlive() && c.isTamed() && c.isOwner(p));
	}

	/**
	 * Clic droit : ce que le joueur vise (jusqu'a 48 blocs) devient un ordre pour ses compagnons.
	 * Accroupi, ou en visant le vide : le menu.
	 */
	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity p, Hand main) {
		if (!world.isRemote)
			viser((ServerPlayerEntity) p);
		return ActionResult.resultSuccess(p.getHeldItem(main));
	}

	/** Sur un bloc tout proche : meme chose qu'a distance, avant que le bloc ne s'ouvre (un coffre vise reste ferme). */
	@Override
	public ActionResultType onItemUseFirst(ItemStack st, ItemUseContext ctx) {
		PlayerEntity p = ctx.getPlayer();
		if (p == null)
			return ActionResultType.PASS;
		if (!ctx.getWorld().isRemote)
			viser((ServerPlayerEntity) p);
		return ActionResultType.SUCCESS;
	}

	private static void viser(ServerPlayerEntity p) {
		if (p.isSecondaryUseActive()) {
			CompagnonModule.ouvrirMenu(p, -1);
			return;
		}
		Vector3d oeil = p.getEyePosition(1F);
		Vector3d fin = oeil.add(p.getLookVec().scale(48));
		BlockRayTraceResult bloc = p.world.rayTraceBlocks(new RayTraceContext(oeil, fin, RayTraceContext.BlockMode.OUTLINE, RayTraceContext.FluidMode.NONE, p));
		double portee = bloc.getType() == RayTraceResult.Type.BLOCK ? bloc.getHitVec().distanceTo(oeil) : 48;
		// une creature sur la ligne de visee, avant le bloc
		LivingEntity vise = null;
		double best = portee;
		AxisAlignedBB zone = p.getBoundingBox().expand(p.getLookVec().scale(portee)).grow(1);
		for (LivingEntity e : p.world.getEntitiesWithinAABB(LivingEntity.class, zone, e -> e != p && e.isAlive() && !e.isSpectator())) {
			Optional<Vector3d> t = e.getBoundingBox().grow(0.3).rayTrace(oeil, fin);
			if (t.isPresent() && t.get().distanceTo(oeil) < best) {
				best = t.get().distanceTo(oeil);
				vise = e;
			}
		}
		if (vise instanceof Compagnon && ((Compagnon) vise).isOwner(p)) {
			CompagnonModule.ouvrirMenu(p, vise.getEntityId());
			return;
		}
		if (vise != null) {
			viserCreature(p, vise);
			return;
		}
		List<Compagnon> l = mesCompagnons(p);
		if (l.isEmpty()) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Le Ligavox grésille : aucun compagnon ne répond."), true);
			return;
		}
		if (bloc.getType() != RayTraceResult.Type.BLOCK) {
			CompagnonModule.ouvrirMenu(p, -1);
			return;
		}
		BlockPos pos = bloc.getPos();
		BlockState s = p.world.getBlockState(pos);
		int tache = -1;
		if (BlockTags.LOGS.contains(s.getBlock()))
			tache = Memoire.BOIS;
		else if (Tags.Blocks.ORES.contains(s.getBlock()))
			tache = Memoire.MINE;
		else if (s.getBlock() instanceof CropsBlock)
			tache = Memoire.CHAMPS;
		else if (Actions.rangement(p.world.getTileEntity(pos)))
			tache = Compagnon.TACHE_COFFRE;
		for (Compagnon c : l) {
			if (tache >= 0)
				c.commander(p, Compagnon.TACHE, tache, pos);
			else
				c.commander(p, Compagnon.ALLER, 0, pos.offset(bloc.getFace()));
		}
		marquer(p, pos);
	}

	/** Petit eclat de mana sur ce qui a ete montre. */
	private static void marquer(ServerPlayerEntity p, BlockPos pos) {
		((net.minecraft.world.server.ServerWorld) p.world).spawnParticle(p, net.minecraft.particles.ParticleTypes.END_ROD, true, pos.getX() + 0.5,
				pos.getY() + 1.1, pos.getZ() + 0.5, 12, 0.25, 0.25, 0.25, 0.02);
	}

	@Override
	public ActionResultType itemInteractionForEntity(ItemStack st, PlayerEntity p, LivingEntity cible, Hand main) {
		if (p.world.isRemote)
			return ActionResultType.SUCCESS;
		if (cible instanceof Compagnon && ((Compagnon) cible).isTamed() && ((Compagnon) cible).isOwner(p)) {
			CompagnonModule.ouvrirMenu((ServerPlayerEntity) p, cible.getEntityId());
			return ActionResultType.SUCCESS;
		}
		viserCreature((ServerPlayerEntity) p, cible);
		return ActionResultType.SUCCESS;
	}

	/** Une creature apprivoisee du joueur (cheval, dragon...) : elle devient la monture du compagnon le plus proche. */
	/** Une creature du joueur qui se monte : cheval, dromaxe et montures du mod, dragon et autres volants. */
	static boolean saMonture(PlayerEntity p, LivingEntity e) {
		if (e instanceof Compagnon || !Cerveau.aLui(e, p))
			return false;
		return e instanceof net.minecraft.entity.passive.horse.AbstractHorseEntity || e instanceof net.mcreator.lemopemod.rat.MontureTribu
				|| e instanceof net.mcreator.lemopemod.legendes.DragonLegendaire || Compagnon.volante(e);
	}

	private static void viserCreature(ServerPlayerEntity p, LivingEntity vise) {
		List<Compagnon> l = mesCompagnons(p);
		if (l.isEmpty()) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Le Ligavox grésille : aucun compagnon ne répond."), true);
			return;
		}
		if (saMonture(p, vise)) {
			Compagnon proche = null;
			for (Compagnon c : l)
				if (proche == null || c.getDistanceSq(vise) < proche.getDistanceSq(vise))
					proche = c;
			proche.commander(p, Compagnon.MONTURE, vise.getEntityId(), null);
			return;
		}
		if (Cerveau.aLui(vise, p)) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "C'est une de tes créatures : elle ne l'attaquera pas."), true);
			return;
		}
		for (Compagnon c : l)
			c.commander(p, Compagnon.ATTAQUER, vise.getEntityId(), null);
	}

	@Override
	public void addInformation(ItemStack st, World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Vise et clic droit, jusqu'à 48 blocs :"));
		l.add(new StringTextComponent(TextFormatting.GRAY + " arbre, filon, champ : elle s'en occupe"));
		l.add(new StringTextComponent(TextFormatting.GRAY + " coffre : elle y vide son sac"));
		l.add(new StringTextComponent(TextFormatting.GRAY + " créature : elle l'attaque ; sol : elle y va et tient"));
		l.add(new StringTextComponent(TextFormatting.GRAY + " ta monture (cheval...) : elle devient la sienne"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi, ou vers le ciel : son menu"));
	}
}
