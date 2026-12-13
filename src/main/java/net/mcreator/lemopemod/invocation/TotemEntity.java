package net.mcreator.lemopemod.invocation;

import net.minecraftforge.fml.network.NetworkHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.IPacket;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.entity.MinisquelettefermierEntity;

import javax.annotation.Nullable;

import java.util.UUID;

/**
 * Le totem du squelette fermier : un crâne fantôme qui flotte au-dessus du centre du champ (un hologramme d'âme).
 *  - il garde le plan du champ (quelle graine va sur quelle case) ;
 *  - il garde une réserve (outils, tuteurs, graines, engrais) où le fermier se sert ;
 *  - si le fermier meurt, son âme revient au totem et il réapparaît quelques secondes plus tard, avec son sac ;
 *  - clic droit : le plan du champ ; accroupi + clic droit : la réserve ; accroupi + coup : détruire le totem.
 * Seul le maître du fermier peut s'en servir.
 */
public class TotemEntity extends Entity {
	/** Hauteur du crâne au-dessus du sol du champ. */
	public static final double HAUTEUR = 1.6;
	public static final int COTE = 2 * GoalFermier.RAYON + 1, CASES = COTE * COTE;
	/** Le temps avant le retour du fermier mort (5 secondes). */
	public static final int DELAI_RETOUR = 100;
	/** Plan d'une case : vide = libre (le fermier fait comme il veut), sinon une graine (id d'objet) ou un ordre. */
	public static final String LIBRE = "", NE_PAS_TOUCHER = "-", LAISSER_VIDE = "0", CROISEMENT = "x";
	/** Croisement intelligent : le fermier choisit lui-meme les parents a planter autour (cases libres voisines). */
	public static final String CROISEMENT_AUTO = "xa";
	/**
	 * Croisement en damier (retour du 13 decembre au soir) : « xo:graine » = case O, un tuteur croise ;
	 * « xp:graine » = case X, un parent remplace des que le fermier a une meilleure graine de la meme espece.
	 */
	public static final String DAMIER_O = "xo:", DAMIER_X = "xp:";
	/** Devant l'id d'une graine : la plante pousse sur un tuteur simple (« t:lemopemodv2:graine_tomate »). */
	public static final String SUR_TUTEUR = "t:";

	private static final DataParameter<Integer> RETOUR = EntityDataManager.createKey(TotemEntity.class, DataSerializers.VARINT);

	@Nullable
	UUID maitre, fermier;
	@Nullable
	private CompoundNBT sacGarde;
	private final String[] plan = new String[CASES];
	private BlockPos zone = BlockPos.ZERO;

	public TotemEntity(EntityType<? extends TotemEntity> type, World w) {
		super(type, w);
		this.noClip = true;
		this.setNoGravity(true);
		java.util.Arrays.fill(plan, LIBRE);
	}

	/** Crée le totem au centre du champ (zone = le bloc où se tenait le fermier). */
	static TotemEntity creer(World w, BlockPos zone, @Nullable UUID maitre) {
		TotemEntity t = new TotemEntity(ChampReseau.totemType, w);
		t.zone = zone.toImmutable();
		t.maitre = maitre;
		t.setPosition(zone.getX() + 0.5, zone.getY() + HAUTEUR, zone.getZ() + 0.5);
		return t;
	}

	@Override
	protected void registerData() {
		this.dataManager.register(RETOUR, 0);
	}

	public BlockPos zone() {
		return zone;
	}

	/** Secondes avant le retour du fermier (0 = pas de retour en cours). */
	public int retour() {
		return this.dataManager.get(RETOUR);
	}

	// ---------- le plan du champ ----------
	public static int index(int dx, int dz) {
		return dx + GoalFermier.RAYON + (dz + GoalFermier.RAYON) * COTE;
	}

	/** Le plan de la case (dx, dz) par rapport au centre du champ. */
	public String plan(int dx, int dz) {
		if (Math.abs(dx) > GoalFermier.RAYON || Math.abs(dz) > GoalFermier.RAYON)
			return NE_PAS_TOUCHER;
		return plan[index(dx, dz)];
	}

	public String planCase(int i) {
		return plan[i];
	}

	public void changerPlan(int i, String p) {
		if (i >= 0 && i < CASES)
			plan[i] = p == null ? LIBRE : p;
	}

	// ---------- le fermier ----------
	@Nullable
	public Entity fermier() {
		if (fermier == null || !(world instanceof ServerWorld))
			return null;
		Entity e = ((ServerWorld) world).getEntityByUuid(fermier);
		return e != null && e.isAlive() ? e : null;
	}

	/** Le fermier est mort : son sac revient au totem et il réapparaîtra dans quelques secondes. */
	void mortDuFermier(Entity f) {
		CoffreCarrosse.de(f).sauver();
		CompoundNBT d = f.getPersistentData();
		sacGarde = d.contains(CoffreCarrosse.CLE) ? d.getCompound(CoffreCarrosse.CLE).copy() : null;
		d.remove(CoffreCarrosse.CLE); // rien ne tombe par terre : le sac est gardé par le totem
		CoffreCarrosse.oublier(f);
		this.dataManager.set(RETOUR, DELAI_RETOUR);
		world.playSound(null, getPosition(), SoundEvents.PARTICLE_SOUL_ESCAPE, SoundCategory.NEUTRAL, 1.5F, 0.8F);
		PlayerEntity m = maitre();
		if (m != null && m.getDistanceSq(this) < 64 * 64)
			Invocations.dire(m, TextFormatting.AQUA + "Ton squelette fermier est tombé : son âme retourne au totem. Il revient dans "
					+ DELAI_RETOUR / 20 + " secondes.");
	}

	/** Le bouton « Invoquer » : fait revenir le fermier tout de suite, ou le rappelle au totem s'il est déjà là. */
	void invoquer(PlayerEntity joueur) {
		Entity f = fermier();
		if (f != null) {
			f.setPositionAndUpdate(zone.getX() + 1.5, zone.getY(), zone.getZ() + 0.5);
			if (f instanceof MobEntity)
				((MobEntity) f).getNavigator().clearPath();
			Invocations.effet(f);
			Invocations.dire(joueur, TextFormatting.GOLD + "Le fermier revient à son totem.");
			return;
		}
		faireRevenir();
		Invocations.dire(joueur, TextFormatting.GOLD + "Le squelette fermier sort de terre, prêt à travailler.");
	}

	/** Fait apparaître le fermier lié à ce totem (après sa mort, ou s'il a disparu). */
	private void faireRevenir() {
		this.dataManager.set(RETOUR, 0);
		setCustomNameVisible(false);
		Entity e = MinisquelettefermierEntity.entity.create(world);
		if (!(e instanceof MobEntity))
			return;
		MobEntity f = (MobEntity) e;
		CompoundNBT d = f.getPersistentData();
		d.putBoolean(Invocations.IA_POSEE, true);
		if (maitre != null)
			d.putUniqueId(Invocations.MAITRE, maitre);
		d.putLong(Invocations.ZONE, zone.toLong());
		d.putUniqueId(Totem.TOTEM_ID, getUniqueID());
		if (sacGarde != null)
			d.put(CoffreCarrosse.CLE, sacGarde);
		sacGarde = null;
		f.setLocationAndAngles(zone.getX() + 1.5, zone.getY(), zone.getZ() + 0.5, rand.nextFloat() * 360F, 0);
		fermier = f.getUniqueID();
		world.addEntity(f);
		if (world instanceof ServerWorld) {
			((ServerWorld) world).spawnParticle(ParticleTypes.SOUL_FIRE_FLAME, f.getPosX(), f.getPosY() + 0.2, f.getPosZ(), 30, 0.3, 0.1, 0.3, 0.03);
			((ServerWorld) world).spawnParticle(ParticleTypes.SOUL, getPosX(), getPosY(), getPosZ(), 15, 0.2, 0.2, 0.2, 0.03);
		}
		world.playSound(null, f.getPosition(), SoundEvents.ENTITY_SKELETON_AMBIENT, SoundCategory.NEUTRAL, 1F, 0.7F);
		world.playSound(null, f.getPosition(), SoundEvents.BLOCK_GRAVEL_BREAK, SoundCategory.NEUTRAL, 1F, 0.8F);
	}

	/** Ce fermier est-il bien celui du totem ? (un ancien, rechargé après une nouvelle invocation, s'efface) */
	boolean estSonFermier(Entity f) {
		if (fermier == null && retour() == 0) {
			fermier = f.getUniqueID(); // le totem l'adopte
			return true;
		}
		return f.getUniqueID().equals(fermier);
	}

	@Nullable
	PlayerEntity maitre() {
		return maitre == null ? null : world.getPlayerByUuid(maitre);
	}

	public boolean estMaitre(PlayerEntity j) {
		return maitre == null || maitre.equals(j.getUniqueID());
	}

	/** Le totem disparaît : sa réserve tombe par terre et le fermier (s'il vit) n'a plus de champ. */
	void detruire() {
		Entity f = fermier();
		if (f != null) {
			f.getPersistentData().remove(Invocations.ZONE);
			f.getPersistentData().remove(Totem.TOTEM_ID);
		}
		if (sacGarde != null) { // le fermier ne reviendra pas : son sac tombe aussi
			CompoundNBT tmp = getPersistentData().getCompound(CoffreCarrosse.CLE);
			getPersistentData().put(CoffreCarrosse.CLE, sacGarde);
			CoffreCarrosse.vider(this);
			getPersistentData().put(CoffreCarrosse.CLE, tmp);
			sacGarde = null;
		}
		CoffreCarrosse.vider(this);
		if (world instanceof ServerWorld)
			((ServerWorld) world).spawnParticle(ParticleTypes.SOUL, getPosX(), getPosY(), getPosZ(), 25, 0.3, 0.3, 0.3, 0.05);
		world.playSound(null, getPosition(), SoundEvents.BLOCK_BONE_BLOCK_BREAK, SoundCategory.NEUTRAL, 1F, 0.6F);
		this.remove();
	}

	/** Le bouton « Renvoyer » : le fermier et son totem s'en vont (tout ce qu'ils portaient tombe par terre). */
	void renvoyer() {
		Entity f = fermier();
		detruire();
		if (f != null) {
			Invocations.effet(f);
			f.remove(); // son sac tombe (voir Invocations.depart)
		}
	}

	/** Déplace le totem et son champ (le plan suit, il est relatif au centre). */
	void deplacer(BlockPos z) {
		this.zone = z.toImmutable();
		setPositionAndUpdate(z.getX() + 0.5, z.getY() + HAUTEUR, z.getZ() + 0.5);
	}

	@Override
	public void tick() {
		super.tick();
		if (world.isRemote) {
			if (rand.nextInt(retour() > 0 ? 2 : 6) == 0)
				world.addParticle(retour() > 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL, getPosX() + (rand.nextDouble() - 0.5) * 0.6,
						getPosY() - 0.2 + rand.nextDouble() * 0.5, getPosZ() + (rand.nextDouble() - 0.5) * 0.6, 0, 0.02, 0);
			return;
		}
		int r = retour();
		if (r > 0) {
			r--;
			this.dataManager.set(RETOUR, r);
			if (r % 20 == 0) {
				setCustomName(new StringTextComponent(TextFormatting.AQUA + "Retour du fermier dans " + (r / 20 + 1) + " s"));
				setCustomNameVisible(true);
			}
			if (r == 0)
				faireRevenir();
		}
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		return false; // une âme ne se blesse pas : seul le maître peut détruire le totem (accroupi + coup)
	}

	@Override
	public boolean canBeCollidedWith() {
		return true; // pour pouvoir cliquer dessus
	}

	@Override
	public boolean canBePushed() {
		return false;
	}

	@Override
	public boolean isImmuneToFire() {
		return true;
	}

	@Override
	protected void readAdditional(CompoundNBT n) {
		maitre = n.hasUniqueId("Maitre") ? n.getUniqueId("Maitre") : null;
		fermier = n.hasUniqueId("Fermier") ? n.getUniqueId("Fermier") : null;
		sacGarde = n.contains("Sac") ? n.getCompound("Sac") : null;
		zone = n.contains("Zone") ? BlockPos.fromLong(n.getLong("Zone")) : new BlockPos(getPosX(), getPosY() - HAUTEUR, getPosZ());
		CompoundNBT p = n.getCompound("Plan");
		for (int i = 0; i < CASES; i++)
			plan[i] = p.getString(Integer.toString(i));
		this.dataManager.set(RETOUR, n.getInt("Retour"));
	}

	@Override
	protected void writeAdditional(CompoundNBT n) {
		if (maitre != null)
			n.putUniqueId("Maitre", maitre);
		if (fermier != null)
			n.putUniqueId("Fermier", fermier);
		if (sacGarde != null)
			n.put("Sac", sacGarde);
		n.putLong("Zone", zone.toLong());
		CompoundNBT p = new CompoundNBT();
		for (int i = 0; i < CASES; i++)
			if (!plan[i].isEmpty())
				p.putString(Integer.toString(i), plan[i]);
		n.put("Plan", p);
		n.putInt("Retour", retour());
	}

	@Override
	public IPacket<?> createSpawnPacket() {
		return NetworkHooks.getEntitySpawningPacket(this);
	}
}
