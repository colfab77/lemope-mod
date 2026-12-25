package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.util.Constants;

import net.minecraft.world.storage.WorldSavedData;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.rat.MontureTribu;
import net.mcreator.lemopemod.entity.Tortuewarrior2passifEntity;
import net.mcreator.lemopemod.entity.Tortuewarrior1passifEntity;
import net.mcreator.lemopemod.entity.TortuereineEntity;
import net.mcreator.lemopemod.entity.TortuepethabileEntity;
import net.mcreator.lemopemod.entity.TortuegeantEntity;
import net.mcreator.lemopemod.block.TambourtortueBlock;
import net.mcreator.lemopemod.block.TabletteanciennetortueavecsupportBlock;
import net.mcreator.lemopemod.block.Statuewarriortortue2Block;
import net.mcreator.lemopemod.block.Statuewarriortortue1Block;
import net.mcreator.lemopemod.block.PoterietributtortuereineBlock;
import net.mcreator.lemopemod.block.CocotierLogBlock;

import java.util.List;
import java.util.ArrayList;

/**
 * Les villages des tortues restent habites : tant qu'un joueur est dans les parages, une tortue manquante (la Reine d'abord) est remplacee
 * toutes les 5 minutes. On reconnait un village a son bois de cocotier et a ses objets (tambour, statue, poterie, tablette), donc cela marche
 * aussi dans les mondes deja commences. Les tortues restent pres de chez elles, se soignent, et un monstre ne peut pas achever la Reine.
 */
@Mod.EventBusSubscriber
public class VillagesTortues extends WorldSavedData {
	private static final String NOM = "lemope_villages_tortues";
	private static final String T_MAISON = "lemope_tortue_maison", T_BLESSEE = "lemope_tortue_blessee";
	private static final ResourceLocation DIMENSION = new ResourceLocation("lemopemodv2", "arcanum_mortem");
	private static final ResourceLocation SANCTUAIRE = new ResourceLocation("lemopemodv2", "sanctuaire_verdoyant");
	private static final int DELAI = 6000; // 5 minutes entre deux arrivees
	private static final int ECART = 40, MAX_TORTUES = 16;

	private static final class Village {
		final BlockPos pos;
		long derniere;

		Village(BlockPos pos, long derniere) {
			this.pos = pos;
			this.derniere = derniere;
		}
	}

	private final List<Village> villages = new ArrayList<>();

	public VillagesTortues() {
		super(NOM);
	}

	public static boolean dansSanctuaire(World w, BlockPos p) {
		return SANCTUAIRE.equals(w.func_241828_r().getRegistry(Registry.BIOME_KEY).getKey(w.getBiome(p)));
	}

	// ---------------------------------------------------------------- reconnaitre et repeupler les villages

	@SubscribeEvent
	public static void onJoueur(TickEvent.PlayerTickEvent event) {
		PlayerEntity p = event.player;
		if (event.phase != TickEvent.Phase.END || p.world.isRemote || p.ticksExisted % 10 != 0 || p.isSpectator()
				|| !DIMENSION.equals(p.world.getDimensionKey().getLocation()))
			return;
		ServerWorld w = (ServerWorld) p.world;
		VillagesTortues memoire = w.getSavedData().getOrCreate(VillagesTortues::new, NOM);
		// un seul troncon a la fois, sur 7 x 7 autour du joueur : le tour est fait en 25 secondes
		int k = p.ticksExisted / 10 % 49;
		memoire.chercher(w, (p.getPosition().getX() >> 4) + k % 7 - 3, (p.getPosition().getZ() >> 4) + k / 7 - 3);
		if (p.ticksExisted % 200 != 0)
			return;
		for (Village v : memoire.villages)
			if (v.pos.distanceSq(p.getPosition()) < 64 * 64 && w.getGameTime() - v.derniere >= DELAI && w.isAreaLoaded(v.pos, ECART)) {
				v.derniere = w.getGameTime();
				memoire.markDirty();
				accueillir(w, v.pos);
				return;
			}
	}

	private static boolean repere(Block b) {
		return b == TambourtortueBlock.block || b == Statuewarriortortue1Block.block || b == Statuewarriortortue2Block.block
				|| b == PoterietributtortuereineBlock.block || b == TabletteanciennetortueavecsupportBlock.block;
	}

	private void chercher(ServerWorld w, int cx, int cz) {
		BlockPos.Mutable m = new BlockPos.Mutable((cx << 4) + 8, 64, (cz << 4) + 8);
		if (!w.isBlockLoaded(m) || !dansSanctuaire(w, m))
			return;
		for (Village v : villages)
			if (Math.abs(v.pos.getX() - m.getX()) < 24 && Math.abs(v.pos.getZ() - m.getZ()) < 24)
				return;
		BlockPos trouve = null;
		int bois = 0;
		for (int x = 0; x < 16; x++)
			for (int z = 0; z < 16; z++) {
				int bx = (cx << 4) + x, bz = (cz << 4) + z, haut = w.getHeight(Heightmap.Type.WORLD_SURFACE, bx, bz);
				for (int y = haut; y > Math.max(0, haut - 18); y--) {
					Block b = w.getBlockState(m.setPos(bx, y, bz)).getBlock();
					if (b == CocotierLogBlock.block)
						bois++;
					else if (trouve == null && repere(b))
						trouve = m.toImmutable();
				}
			}
		if (trouve == null || bois < 4)
			return;
		for (Village v : villages)
			if (v.pos.distanceSq(trouve) < ECART * ECART)
				return;
		villages.add(new Village(trouve, w.getGameTime() - DELAI));
		markDirty();
	}

	private static int compter(ServerWorld w, BlockPos c, int rayon, EntityType<?>... types) {
		return w.getEntitiesWithinAABB(MobEntity.class, new AxisAlignedBB(c).grow(rayon, 24, rayon), e -> {
			if (!e.isAlive())
				return false;
			for (EntityType<?> t : types)
				if (e.getType() == t)
					return true;
			return types.length == 0 && ComportementTortue.estTortue(e);
		}).size();
	}

	/** Fait venir l'habitante qui manque le plus. */
	private static void accueillir(ServerWorld w, BlockPos village) {
		EntityType<?> type = null;
		if (compter(w, village, 100, TortuereineEntity.entity, net.mcreator.lemopemod.entity.ReinetortueavecdressEntity.entity) == 0)
			type = TortuereineEntity.entity;
		else if (compter(w, village, ECART) < MAX_TORTUES) {
			EntityType<?>[] metiers = {TortuepethabileEntity.entity, Tortuewarrior1passifEntity.entity, TortuesMetier.JARDINIERE,
					Tortuewarrior2passifEntity.entity, TortuesMetier.CHAMANE, TortuesMetier.BERGERE, TortuegeantEntity.entity,
					TortuepethabileEntity.entity};
			for (int i = 0; i < metiers.length && type == null; i++)
				if (compter(w, village, ECART, metiers[i]) < (i == metiers.length - 1 ? 2 : 1))
					type = metiers[i];
		}
		if (type == null)
			return;
		BlockPos place = place(w, village);
		Entity e = place == null ? null : type.create(w);
		if (!(e instanceof MobEntity))
			return;
		MobEntity t = (MobEntity) e;
		t.setLocationAndAngles(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, w.rand.nextFloat() * 360F, 0);
		t.onInitialSpawn(w, w.getDifficultyForLocation(place), SpawnReason.EVENT, null, null);
		t.enablePersistence();
		t.getPersistentData().putLong(T_MAISON, village.toLong());
		w.addEntity(t);
		w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, t.getPosX(), t.getPosY() + 0.8, t.getPosZ(), 14, 0.4, 0.5, 0.4, 0);
		boolean reine = type == TortuereineEntity.entity;
		for (PlayerEntity p : w.getPlayers())
			if (p.getDistanceSq(t) < 64 * 64)
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + (reine ? "Une Reine s'installe au village des tortues."
						: "Le village des tortues accueille : " + t.getDisplayName().getString().trim() + ".")), !reine);
	}

	/** Un sol libre pres du repere, de preference a sa hauteur (pas sur un toit). */
	private static BlockPos place(ServerWorld w, BlockPos village) {
		BlockPos mieux = null;
		for (int i = 0; i < 40; i++) {
			int x = village.getX() + w.rand.nextInt(17) - 8, z = village.getZ() + w.rand.nextInt(17) - 8;
			for (int y = village.getY() + 3; y >= village.getY() - 5; y--) {
				BlockPos p = new BlockPos(x, y, z);
				BlockState sol = w.getBlockState(p.down());
				if (!sol.getMaterial().isSolid() || sol.getBlock() instanceof net.minecraft.block.FenceBlock || !libre(w, p) || !libre(w, p.up()))
					continue;
				if (Math.abs(y - village.getY()) <= 1)
					return p;
				if (mieux == null)
					mieux = p;
			}
		}
		return mieux;
	}

	private static boolean libre(ServerWorld w, BlockPos p) {
		return w.getBlockState(p).getCollisionShape(w, p).isEmpty() && w.getFluidState(p).isEmpty();
	}

	// ---------------------------------------------------------------- la vie d'une tortue

	private static boolean habitante(Entity e) {
		return ComportementTortue.estTortue(e) && e instanceof MobEntity && !(e instanceof MontureTribu)
				&& !"tortuepets".equals(e.getType().getRegistryName().getPath());
	}

	@SubscribeEvent
	public static void onVie(LivingEvent.LivingUpdateEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || e.ticksExisted % 40 != 7 || !habitante(e))
			return;
		MobEntity t = (MobEntity) e;
		CompoundNBT d = t.getPersistentData();
		if (t.getHealth() < t.getMaxHealth() && t.world.getGameTime() - d.getLong(T_BLESSEE) > 200)
			t.heal(1);
		if (!d.contains(T_MAISON, Constants.NBT.TAG_LONG))
			d.putLong(T_MAISON, chezElle(t).toLong());
		BlockPos maison = BlockPos.fromLong(d.getLong(T_MAISON));
		t.setHomePosAndDistance(maison, 32);
		// partie trop loin (dans la Valse Macabre, par exemple) : elle rentre
		if (t.getAttackTarget() == null && t.getNavigator().noPath() && t.getPosition().distanceSq(maison) > 34 * 34)
			t.getNavigator().tryMoveToXYZ(maison.getX(), maison.getY(), maison.getZ(), 1.1);
	}

	/** Sa maison : la ou elle est, ou le Sanctuaire le plus proche si elle s'est deja egaree dans un autre biome de la dimension. */
	private static BlockPos chezElle(MobEntity t) {
		BlockPos ici = t.getPosition();
		if (!DIMENSION.equals(t.world.getDimensionKey().getLocation()) || dansSanctuaire(t.world, ici))
			return ici;
		for (int r = 16; r <= 128; r += 16)
			for (int k = 0; k < 8; k++) {
				double a = Math.PI * k / 4;
				// un peu plus loin que la frontiere, pour ne pas rester au bord
				BlockPos p = ici.add(Math.cos(a) * r, 0, Math.sin(a) * r);
				if (dansSanctuaire(t.world, p))
					return ici.add(Math.cos(a) * (r + 24), 0, Math.sin(a) * (r + 24));
			}
		return ici;
	}

	@SubscribeEvent
	public static void onBlessure(LivingHurtEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (!e.world.isRemote && ComportementTortue.estTortue(e))
			e.getPersistentData().putLong(T_BLESSEE, e.world.getGameTime());
	}

	/** Un monstre ne peut pas achever la Reine : elle garde un coeur. Seul un joueur le peut. */
	@SubscribeEvent
	public static void onDegats(LivingDamageEvent event) {
		LivingEntity e = event.getEntityLiving();
		if (e.world.isRemote || event.getSource() == DamageSource.OUT_OF_WORLD || event.getSource().getTrueSource() instanceof PlayerEntity
				|| e.getType() != TortuereineEntity.entity && e.getType() != net.mcreator.lemopemod.entity.ReinetortueavecdressEntity.entity)
			return;
		event.setAmount(Math.max(0, Math.min(event.getAmount(), e.getHealth() - 2)));
	}

	// ---------------------------------------------------------------- memoire du monde

	@Override
	public void read(CompoundNBT nbt) {
		villages.clear();
		ListNBT l = nbt.getList("villages", Constants.NBT.TAG_COMPOUND);
		for (int i = 0; i < l.size(); i++)
			villages.add(new Village(BlockPos.fromLong(l.getCompound(i).getLong("pos")), l.getCompound(i).getLong("derniere")));
	}

	@Override
	public CompoundNBT write(CompoundNBT nbt) {
		ListNBT l = new ListNBT();
		for (Village v : villages) {
			CompoundNBT c = new CompoundNBT();
			c.putLong("pos", v.pos.toLong());
			c.putLong("derniere", v.derniere);
			l.add(c);
		}
		nbt.put("villages", l);
		return nbt;
	}
}
