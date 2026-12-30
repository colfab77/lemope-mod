package net.mcreator.lemopemod.tortue;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.SwordItem;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.magie.Ctx;
import net.mcreator.lemopemod.itemgroup.TributdestortuetabsItemGroup;
import net.mcreator.lemopemod.chevalier.ObjetsChevaliers;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Les armes des deux grands predateurs du Sanctuaire. Griffes d'Igrogne : bondir, plaquer, traquer, enchainer.
 * Aiguillon de Beezdardar : planter des dards, puis les faire tous eclater. Lance-dard : les memes dards, tires de loin ({@link DardEntity}). Modeles : outils/butins_sanctuaire/armes.py.
 */
@Mod.EventBusSubscriber
public final class ArmesSanctuaire {
	/** Joueur : moment du bond (0 = au sol). */
	private static final String BOND = "lemope_bond", EN_L_AIR = "lemope_bond_air";
	/** Cible : qui la traque, jusqu'a quand. */
	private static final String PROIE = "lemope_proie", PROIE_FIN = "lemope_proie_fin";
	/** Cible : dards plantes, par qui, jusqu'a quand. */
	private static final String DARDS = "lemope_dards", DARDS_DE = "lemope_dards_de", DARDS_FIN = "lemope_dards_fin";
	private static final int REPOS_BOND = 80, TRAQUE = 200, DARDS_MAX = 5;
	private static final float COUP_BOND = 14, DOS = 1.5F, PAR_DARD = 5, VOISINS = 0.75F, LACERE = 0.6F, SOIN = 2, HAUTEUR_AMORTIE = 10;

	/** Les griffes sont en train de lacerer les voisins de la cible (evite que la laceration en declenche une autre). */
	private static boolean lacere;

	private ArmesSanctuaire() {
	}

	private static Item.Properties proprietes() {
		return ObjetsChevaliers.enPieces(new Item.Properties().group(TributdestortuetabsItemGroup.tab).rarity(Rarity.RARE).maxDamage(1000));
	}

	/** Un vrai ennemi : jamais les tortues ni les betes paisibles tant qu'elles n'attaquent pas le joueur. */
	static boolean ennemi(PlayerEntity j, LivingEntity x) {
		if (!Ctx.ennemi(j, x))
			return false;
		if (x instanceof MobEntity && ((MobEntity) x).getAttackTarget() == j)
			return true;
		return x instanceof IMob && x.getType().getRegistryName() != null && !x.getType().getRegistryName().getPath().contains("tortue");
	}

	private static boolean petit(LivingEntity x) {
		return x.isNonBoss() && x.getMaxHealth() < 150;
	}

	private static void immobiliser(LivingEntity x) {
		if (petit(x))
			x.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 40, 9, false, false));
	}

	private static void son(LivingEntity x, SoundEvent s, float volume, float ton) {
		x.world.playSound(null, x.getPosX(), x.getPosY(), x.getPosZ(), s, SoundCategory.PLAYERS, volume, ton);
	}

	private static void particules(LivingEntity x, IParticleData p, int n, double large, double vitesse) {
		((ServerWorld) x.world).spawnParticle(p, x.getPosX(), x.getPosYHeight(0.5), x.getPosZ(), n, large, x.getHeight() / 4, large, vitesse);
	}

	private static boolean encore(LivingEntity x, String de, String fin, PlayerEntity j) {
		CompoundNBT d = x.getPersistentData();
		return d.hasUniqueId(de) && d.getUniqueId(de).equals(j.getUniqueID()) && x.world.getGameTime() < d.getLong(fin);
	}

	// ================================================================== les Griffes d'Igrogne
	static class Griffes extends SwordItem {
		Griffes() {
			super(ItemTier.IRON, 7, -1.8F, proprietes()); // 10 de degats
			setRegistryName("griffes_igrogne");
		}

		/** Les griffes frappent plus vite que le repit que Minecraft laisse a une cible blessee : un coup bien charge passe toujours. */
		@Override
		public boolean onLeftClickEntity(ItemStack pile, PlayerEntity j, Entity cible) {
			if (!j.world.isRemote && j.getCooledAttackStrength(0.5F) > 0.9F)
				cible.hurtResistantTime = Math.min(cible.hurtResistantTime, 10);
			return false;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			ItemStack pile = j.getHeldItem(main);
			if (!w.isRemote) {
				Vector3d v = j.getLookVec();
				j.setMotion(v.x * 1.4, MathHelper.clamp(v.y * 1.1 + 0.45, 0.42, 1.0), v.z * 1.4);
				j.velocityChanged = true;
				j.fallDistance = 0;
				j.getPersistentData().putLong(BOND, w.getGameTime());
				j.getPersistentData().remove(EN_L_AIR);
				j.getCooldownTracker().setCooldown(this, REPOS_BOND);
				pile.damageItem(1, j, x -> x.sendBreakAnimation(main));
				son(j, SoundEvents.ENTITY_RAVAGER_ROAR, 0.6F, 1.6F);
				particules(j, ParticleTypes.CLOUD, 12, 0.3, 0.03);
			}
			return ActionResult.func_233538_a_(pile, w.isRemote);
		}

		@Override
		public boolean hitEntity(ItemStack pile, LivingEntity cible, LivingEntity porteur) {
			if (!porteur.world.isRemote && porteur instanceof PlayerEntity)
				traquer((PlayerEntity) porteur, cible);
			return super.hitEntity(pile, cible, porteur);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "Clic droit : bondis et plaque ta proie."));
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "Chaque coup lacère aussi les ennemis autour."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Une proie touchée brille à travers les murs."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Tue-la : bond prêt et un cœur rendu."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "+50 % de dégâts dans le dos."));
		}
	}

	private static void traquer(PlayerEntity j, LivingEntity cible) {
		cible.addPotionEffect(new EffectInstance(Effects.GLOWING, TRAQUE, 0, false, false));
		cible.getPersistentData().putUniqueId(PROIE, j.getUniqueID());
		cible.getPersistentData().putLong(PROIE_FIN, j.world.getGameTime() + TRAQUE);
	}

	@SubscribeEvent
	public static void bond(TickEvent.PlayerTickEvent e) {
		PlayerEntity j = e.player;
		if (e.phase != TickEvent.Phase.END || j.world.isRemote || !j.getPersistentData().contains(BOND))
			return;
		long age = j.world.getGameTime() - j.getPersistentData().getLong(BOND);
		// avec du reseau lent, le joueur decolle un peu apres le clic ; au retour, la chute reste amortie quelques instants
		int air = j.getPersistentData().getInt(EN_L_AIR);
		if (!j.isOnGround() && !j.isInWater())
			j.getPersistentData().putInt(EN_L_AIR, 5);
		else if (air > 1)
			j.getPersistentData().putInt(EN_L_AIR, air - 1);
		else if (age > 20 || air == 1)
			age = -1;
		if (age < 0 || age > 200) {
			j.getPersistentData().remove(BOND);
			j.getPersistentData().remove(EN_L_AIR);
			return;
		}
		if (age > 30 || !(j.getHeldItemMainhand().getItem() instanceof Griffes || j.getHeldItemOffhand().getItem() instanceof Griffes))
			return;
		for (LivingEntity x : j.world.getEntitiesWithinAABB(LivingEntity.class, j.getBoundingBox().grow(0.9), x -> ennemi(j, x))) {
			x.hurtResistantTime = 0;
			if (!x.attackEntityFrom(DamageSource.causePlayerDamage(j), COUP_BOND))
				continue;
			// la proie est prise : on retombe sur elle
			j.setMotion(0, 0.1, 0);
			j.velocityChanged = true;
			j.getPersistentData().putLong(BOND, j.world.getGameTime() - 31);
			if (x.isAlive()) {
				immobiliser(x);
				traquer(j, x);
			}
			particules(x, ParticleTypes.SWEEP_ATTACK, 4, 0.5, 0);
			particules(x, ParticleTypes.CRIT, 20, 0.4, 0.4);
			son(x, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, 1F, 0.7F);
			return;
		}
	}

	/** On retombe comme un chat, sans pouvoir sauter d'une falaise. */
	@SubscribeEvent
	public static void chute(LivingFallEvent e) {
		if (e.getEntityLiving() instanceof PlayerEntity && e.getEntityLiving().getPersistentData().contains(BOND))
			e.setDistance(Math.max(0, e.getDistance() - HAUTEUR_AMORTIE));
	}

	@SubscribeEvent
	public static void dansLeDos(LivingHurtEvent e) {
		LivingEntity v = e.getEntityLiving();
		if (lacere || v.world.isRemote || !(e.getSource().getImmediateSource() instanceof PlayerEntity) || e.getSource().isMagicDamage())
			return;
		PlayerEntity j = (PlayerEntity) e.getSource().getImmediateSource();
		if (!(j.getHeldItemMainhand().getItem() instanceof Griffes))
			return;
		lacerer(j, v, e.getAmount() * LACERE);
		Vector3d vers = new Vector3d(v.getPosX() - j.getPosX(), 0, v.getPosZ() - j.getPosZ()).normalize();
		float a = v.renderYawOffset * ((float) Math.PI / 180F);
		if (vers.x * -MathHelper.sin(a) + vers.z * MathHelper.cos(a) < 0.4)
			return;
		e.setAmount(e.getAmount() * DOS);
		particules(v, ParticleTypes.CRIT, 12, 0.3, 0.3);
		son(v, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, 1F, 0.8F);
	}

	/** Les petites betes attaquent en meute : le coup de griffes prend aussi celles qui entourent la cible. */
	private static void lacerer(PlayerEntity j, LivingEntity cible, float coup) {
		lacere = true;
		try {
			for (LivingEntity x : j.world.getEntitiesWithinAABB(LivingEntity.class, cible.getBoundingBox().grow(2, 0.5, 2),
					x -> x != cible && x.getDistanceSq(j) < 16 && ennemi(j, x))) {
				if (x.attackEntityFrom(DamageSource.causePlayerDamage(j), coup))
					particules(x, ParticleTypes.SWEEP_ATTACK, 1, 0.1, 0);
			}
		} finally {
			lacere = false;
		}
	}

	@SubscribeEvent
	public static void proieTuee(LivingDeathEvent e) {
		LivingEntity v = e.getEntityLiving();
		if (v.world.isRemote || !(e.getSource().getTrueSource() instanceof PlayerEntity))
			return;
		PlayerEntity j = (PlayerEntity) e.getSource().getTrueSource();
		Item arme = j.getHeldItemMainhand().getItem();
		if (!(arme instanceof Griffes) || !encore(v, PROIE, PROIE_FIN, j) && !j.getPersistentData().contains(BOND))
			return;
		j.getCooldownTracker().removeCooldown(arme);
		j.heal(SOIN);
		son(j, SoundEvents.ENTITY_RAVAGER_ROAR, 0.4F, 2F);
		j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Proie abattue : ton bond est prêt !"), true);
	}

	// ================================================================== l'Aiguillon de Beezdardar
	static class Aiguillon extends SwordItem {
		Aiguillon() {
			super(ItemTier.IRON, 7, -2.2F, proprietes()); // 10 de degats
			setRegistryName("aiguillon_beezdardar");
		}

		@Override
		public boolean hitEntity(ItemStack pile, LivingEntity cible, LivingEntity porteur) {
			if (!porteur.world.isRemote && porteur instanceof PlayerEntity)
				planter((PlayerEntity) porteur, cible);
			return super.hitEntity(pile, cible, porteur);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			return toutEclater(w, j, main, 24);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.GREEN + "Chaque coup plante un dard (5 au plus)."));
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "Clic droit : tous les dards éclatent."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Traverse l'armure, touche aussi les squelettes."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "À 5 dards, la cible est paralysée 2 secondes."));
		}
	}

	/** Un dard de plus dans la cible (ceux de l'Aiguillon et de la lance s'ajoutent). */
	static void planter(PlayerEntity j, LivingEntity cible) {
		CompoundNBT d = cible.getPersistentData();
		int n = Math.min(DARDS_MAX, (encore(cible, DARDS_DE, DARDS_FIN, j) ? d.getInt(DARDS) : 0) + 1);
		d.putInt(DARDS, n);
		d.putUniqueId(DARDS_DE, j.getUniqueID());
		d.putLong(DARDS_FIN, j.world.getGameTime() + TRAQUE);
		particules(cible, ParticleTypes.ITEM_SLIME, 3 * n, 0.3, 0.05);
		son(cible, SoundEvents.ENTITY_BEE_STING, 0.8F, 0.8F + 0.15F * n);
		// la lance n'a pas besoin d'un geste de plus : son cinquieme dard fait tout eclater
		if (n == DARDS_MAX && j.getHeldItemMainhand().getItem() instanceof Lance) {
			eclater(j, cible);
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Cinq dards : tout éclate !"), true);
			return;
		}
		j.sendStatusMessage(new StringTextComponent(n < DARDS_MAX ? TextFormatting.GREEN + "Dards plantés : " + n
				: TextFormatting.YELLOW + "5 dards : clic droit !"), true);
	}

	private static ActionResult<ItemStack> toutEclater(World w, PlayerEntity j, Hand main, double portee) {
		ItemStack pile = j.getHeldItem(main);
		if (w.isRemote)
			return ActionResult.resultConsume(pile);
		List<LivingEntity> piquees = w.getEntitiesWithinAABB(LivingEntity.class, j.getBoundingBox().grow(portee),
				x -> x.isAlive() && x != j && encore(x, DARDS_DE, DARDS_FIN, j));
		if (piquees.isEmpty()) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Aucun dard planté : touche d'abord un ennemi."), true);
			return ActionResult.resultFail(pile);
		}
		for (LivingEntity x : piquees)
			eclater(j, x);
		j.getCooldownTracker().setCooldown(pile.getItem(), 20);
		pile.damageItem(2, j, x -> x.sendBreakAnimation(main));
		j.swing(main, true);
		return ActionResult.resultConsume(pile);
	}

	/** Une tortue paisible ou une bete amie : les tirs passent a cote. */
	static boolean epargne(PlayerEntity j, LivingEntity x) {
		if (x instanceof PlayerEntity || ennemi(j, x))
			return false;
		return x.getType().getRegistryName() != null && x.getType().getRegistryName().getPath().contains("tortue") || !Ctx.ennemi(j, x);
	}

	/** L'ennemi le plus proche du centre du regard, a 32 blocs au plus et sans mur devant : le dard de la lance le suivra. */
	@Nullable
	public static LivingEntity viser(PlayerEntity j) {
		Vector3d oeil = j.getEyePosition(1), dir = j.getLookVec();
		LivingEntity mieux = null;
		double note = 0.94; // un cone d'une vingtaine de degres
		for (LivingEntity x : j.world.getEntitiesWithinAABB(LivingEntity.class, j.getBoundingBox().grow(32), x -> ennemi(j, x))) {
			double n = x.getPositionVec().add(0, x.getHeight() / 2, 0).subtract(oeil).normalize().dotProduct(dir);
			if (n > note && j.canEntityBeSeen(x)) {
				note = n;
				mieux = x;
			}
		}
		return mieux;
	}

	public static boolean tientLaLance(PlayerEntity j) {
		return j.getHeldItemMainhand().getItem() instanceof Lance;
	}

	// ================================================================== la lance-dard de Beezdardar
	static class Lance extends SwordItem {
		private static final int REPOS_TIR = 14;

		Lance() {
			super(ItemTier.IRON, 6, -2.6F, proprietes()); // 9 de degats
			setRegistryName("lance_beezdardar");
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			if (j.isSneaking())
				return toutEclater(w, j, main, 48);
			ItemStack pile = j.getHeldItem(main);
			if (!w.isRemote) {
				DardEntity d = new DardEntity(w, j, pile);
				d.guider(viser(j));
				d.func_234612_a_(j, j.rotationPitch, j.rotationYaw, 0F, 3F, 0.3F);
				w.addEntity(d);
				j.getCooldownTracker().setCooldown(this, REPOS_TIR);
				pile.damageItem(1, j, x -> x.sendBreakAnimation(main));
				son(j, SoundEvents.ENTITY_ARROW_SHOOT, 0.8F, 1.5F);
				son(j, SoundEvents.ENTITY_BEE_STING, 0.6F, 0.7F);
			}
			return ActionResult.func_233538_a_(pile, w.isRemote);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack pile, @Nullable World world, List<ITextComponent> lignes, ITooltipFlag drapeau) {
			lignes.add(new StringTextComponent(TextFormatting.GREEN + "Clic droit : tire un dard qui poursuit l'ennemi visé (il brille)."));
			lignes.add(new StringTextComponent(TextFormatting.GOLD + "Au cinquième dard planté, tous éclatent. Plus tôt : accroupi."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "Ses dards s'ajoutent à ceux de l'Aiguillon."));
			lignes.add(new StringTextComponent(TextFormatting.GRAY + "À 5 dards, la cible est paralysée 2 secondes."));
		}
	}

	private static void eclater(PlayerEntity j, LivingEntity x) {
		int n = x.getPersistentData().getInt(DARDS);
		x.getPersistentData().remove(DARDS_FIN);
		DamageSource venin = DamageSource.causeIndirectMagicDamage(j, j);
		particules(x, ParticleTypes.ITEM_SLIME, 14 * n, 0.8, 0.25);
		particules(x, ParticleTypes.SNEEZE, 6 * n, 0.6, 0.08);
		son(x, SoundEvents.ENTITY_SLIME_SQUISH, 1F, 0.6F);
		son(x, SoundEvents.ENTITY_BEE_STING, 1F, 1.6F);
		for (LivingEntity y : x.world.getEntitiesWithinAABB(LivingEntity.class, x.getBoundingBox().grow(3), y -> y != x && ennemi(j, y))) {
			y.hurtResistantTime = 0;
			y.attackEntityFrom(venin, PAR_DARD * n * VOISINS);
		}
		if (n >= DARDS_MAX)
			immobiliser(x);
		x.hurtResistantTime = 0;
		x.attackEntityFrom(venin, PAR_DARD * n);
	}
}
