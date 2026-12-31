package net.mcreator.lemopemod.pratique;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.entity.model.BipedModel;
import net.minecraft.block.material.Material;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.CasquelaineverdoyanteItem;
import net.mcreator.lemopemod.entity.MoutonverdoyantTonduEntity;
import net.mcreator.lemopemod.entity.MoutonVerdoyantEntity;
import net.mcreator.lemopemod.chevalier.client.ModeleArmurePiece;
import net.mcreator.lemopemod.block.LaineverdoyanteBlock;
import net.mcreator.lemopemod.LemopeBossIA;

import javax.annotation.Nullable;

import java.util.WeakHashMap;
import java.util.Map;
import java.util.List;
import java.util.EnumSet;

/**
 * La tenue de berger en laine verdoyante (avec le casque de laine). Complete, elle a trois pouvoirs :
 * - la toison pousse quand on marche dans l'herbe, chaque couche absorbe un coup ou une chute, et elle se tond ;
 * - accroupi deux secondes sans bouger, on se change en mouton verdoyant : on marche, on broute, et les monstres (sauf les boss) nous
 *   oublient ; frapper, etre blesse, se servir d'un objet ou s'accroupir de nouveau rend sa forme au berger ;
 * - les moutons verdoyants suivent le berger.
 * Le nombre de couches est ecrit sur la pelerine : le jeu l'envoie tout seul aux autres joueurs. Dessin : outils/pratique/tenue.py.
 */
@Mod.EventBusSubscriber(modid = "lemopemodv2")
public final class TenueLaine {
	public static final int COUCHES = 5;
	/** Blocs a parcourir dans l'herbe pour une couche, et degats qu'une couche peut absorber. */
	private static final int CHEMIN = 60, ABSORBE = 10;
	/** Temps sans bouger avant de ressembler a un mouton. */
	private static final int CALME = 40;
	private static final String TOISON = "toison";
	/** Ecrit sur la pelerine, comme la toison : tous les joueurs voient le mouton, sans message de plus. */
	private static final String MOUTON = "mouton";
	/** Un mouton immobile dans l'herbe broute : une couche toutes les 8 secondes. */
	private static final int BROUTE = 160;

	private TenueLaine() {
	}

	private static final IArmorMaterial MATIERE = new IArmorMaterial() {
		@Override
		public int getDurability(EquipmentSlotType place) {
			return new int[]{13, 15, 16, 11}[place.getIndex()] * 12;
		}

		@Override
		public int getDamageReductionAmount(EquipmentSlotType place) {
			return new int[]{1, 2, 3, 1}[place.getIndex()];
		}

		@Override
		public int getEnchantability() {
			return 15;
		}

		@Override
		public SoundEvent getSoundEvent() {
			return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER;
		}

		@Override
		public Ingredient getRepairMaterial() {
			return Ingredient.fromItems(LaineverdoyanteBlock.block);
		}

		@Override
		public String getName() {
			return "lemopemodv2:tenue_laine";
		}

		@Override
		public float getToughness() {
			return 0;
		}

		@Override
		public float getKnockbackResistance() {
			return 0;
		}
	};

	public static class Piece extends ArmorItem {
		public Piece(EquipmentSlotType place, Item.Properties p) {
			super(MATIERE, place, p);
		}

		private static String nom(Entity porteur) {
			return "tenue_laine_" + (porteur instanceof LivingEntity ? toison((LivingEntity) porteur) : 0);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		@SuppressWarnings("unchecked")
		public <A extends BipedModel<?>> A getArmorModel(LivingEntity porteur, ItemStack pile, EquipmentSlotType place, A defaut) {
			return (A) ModeleArmurePiece.pour(nom(porteur), place, porteur);
		}

		@Override
		public String getArmorTexture(ItemStack pile, Entity e, EquipmentSlotType place, String type) {
			return "lemopemodv2:textures/pieces/" + nom(e) + ".png";
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			if (this.slot == EquipmentSlotType.CHEST)
				l.add(new StringTextComponent(TextFormatting.GREEN + "Toison : " + couches(s) + " couches sur " + COUCHES));
			l.add(new StringTextComponent(TextFormatting.GOLD + "Tenue complète, avec le casque de laine :"));
			l.add(new StringTextComponent(TextFormatting.GRAY + "- marche dans l'herbe : la toison pousse,"));
			l.add(new StringTextComponent(TextFormatting.GRAY + "  chaque couche absorbe un coup ou une chute"));
			l.add(new StringTextComponent(TextFormatting.GRAY + "- accroupi 2 secondes : tu te changes en mouton,"));
			l.add(new StringTextComponent(TextFormatting.GRAY + "  les monstres t'ignorent ; accroupi : tu redeviens toi"));
			l.add(new StringTextComponent(TextFormatting.GRAY + "- les moutons verdoyants te suivent"));
			l.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Accroupi + clic droit avec des cisailles : te tondre"));
			l.add(new StringTextComponent(TextFormatting.DARK_RED + "Le feu brûle toute la toison."));
		}
	}

	// ------------------------------------------------------------------ la toison

	private static int couches(ItemStack pelerine) {
		return pelerine.hasTag() ? Math.max(0, Math.min(COUCHES, pelerine.getTag().getInt(TOISON))) : 0;
	}

	/** Les couches de laine de la pelerine portee (0 si elle n'est pas portee). */
	public static int toison(LivingEntity e) {
		ItemStack s = e.getItemStackFromSlot(EquipmentSlotType.CHEST);
		return s.getItem() == Pratique.pelerine ? couches(s) : 0;
	}

	private static void toison(PlayerEntity p, int n) {
		p.getItemStackFromSlot(EquipmentSlotType.CHEST).getOrCreateTag().putInt(TOISON, n);
	}

	public static boolean complete(PlayerEntity p) {
		return CasquelaineverdoyanteItem.porte(p) && p.getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == Pratique.pelerine
				&& p.getItemStackFromSlot(EquipmentSlotType.LEGS).getItem() == Pratique.pantalon
				&& p.getItemStackFromSlot(EquipmentSlotType.FEET).getItem() == Pratique.bottes;
	}

	private static void touffes(PlayerEntity p, IParticleData quoi, int n) {
		if (p.world instanceof ServerWorld)
			((ServerWorld) p.world).spawnParticle(quoi, p.getPosX(), p.getPosY() + 1.1, p.getPosZ(), n, 0.4, 0.5, 0.4, 0.08);
	}

	private static BlockParticleData laine() {
		return new BlockParticleData(ParticleTypes.BLOCK, LaineverdoyanteBlock.block.getDefaultState());
	}

	private static void son(PlayerEntity p, SoundEvent s, float ton) {
		p.world.playSound(null, p.getPosX(), p.getPosY(), p.getPosZ(), s, SoundCategory.PLAYERS, 0.9F, ton);
	}

	/** Avant l'armure : une couche encaisse le coup a la place du joueur. */
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void coup(LivingHurtEvent e) {
		if (!(e.getEntityLiving() instanceof PlayerEntity) || e.getEntityLiving().world.isRemote)
			return;
		PlayerEntity p = (PlayerEntity) e.getEntityLiving();
		redevenir(p);
		int n = toison(p);
		if (n == 0 || !complete(p) || e.getAmount() <= 0)
			return;
		DamageSource s = e.getSource();
		if (s.isFireDamage()) {
			toison(p, 0);
			touffes(p, ParticleTypes.LAVA, 14);
			son(p, SoundEvents.BLOCK_FIRE_EXTINGUISH, 0.8F);
			Pratique.dire(p, TextFormatting.RED, "Ta toison a brûlé !");
			return;
		}
		if (s != DamageSource.FALL && !s.isProjectile() && !s.isExplosion() && s.getTrueSource() == null)
			return; // la faim, la noyade ou le poison ne s'arretent pas avec de la laine
		toison(p, n - 1);
		touffes(p, laine(), 40);
		son(p, SoundEvents.BLOCK_WOOL_BREAK, 0.8F);
		Pratique.dire(p, TextFormatting.GREEN, "Ta toison amortit le choc (" + (n - 1) + " sur " + COUCHES + ").");
		if (e.getAmount() <= ABSORBE)
			e.setCanceled(true);
		else
			e.setAmount(e.getAmount() - ABSORBE);
	}

	/** Accroupi, des cisailles en main : on se tond, un bloc de laine par couche. */
	@SubscribeEvent
	public static void tondre(PlayerInteractEvent.RightClickItem e) {
		PlayerEntity p = e.getPlayer();
		int n = toison(p);
		if (!(e.getItemStack().getItem() instanceof ShearsItem) || !p.isSneaking() || n == 0)
			return;
		e.setCanceled(true);
		e.setCancellationResult(ActionResultType.SUCCESS);
		if (p.world.isRemote)
			return;
		toison(p, 0);
		p.entityDropItem(new ItemStack(LaineverdoyanteBlock.block, n));
		e.getItemStack().damageItem(1, p, x -> x.sendBreakAnimation(e.getHand()));
		touffes(p, laine(), 30);
		son(p, SoundEvents.ENTITY_SHEEP_SHEAR, 1F);
	}

	// ------------------------------------------------------------------ le faux mouton

	private static class Etat {
		double x, y, z, chemin;
		int calme, broute;
		boolean etait, accroupi = true;
	}

	// un joueur du client et le meme joueur du serveur sont « egaux » pour Minecraft : une liste par cote
	private static final Map<PlayerEntity, Etat> CLIENT = new WeakHashMap<>(), SERVEUR = new WeakHashMap<>();

	private static Etat etat(PlayerEntity p) {
		return (p.world.isRemote ? CLIENT : SERVEUR).computeIfAbsent(p, x -> new Etat());
	}

	/** Ce joueur est-il change en mouton ? */
	public static boolean mouton(PlayerEntity p) {
		ItemStack s = p.getItemStackFromSlot(EquipmentSlotType.CHEST);
		return s.getItem() == Pratique.pelerine && s.hasTag() && s.getTag().getBoolean(MOUTON) && complete(p);
	}

	private static void devenir(PlayerEntity p) {
		p.getItemStackFromSlot(EquipmentSlotType.CHEST).getOrCreateTag().putBoolean(MOUTON, true);
		for (MobEntity m : p.world.getEntitiesWithinAABB(MobEntity.class, p.getBoundingBox().grow(40)))
			if (m.getAttackTarget() == p && dupe(m))
				oublier(m);
		touffes(p, laine(), 60);
		touffes(p, ParticleTypes.POOF, 15);
		son(p, SoundEvents.ENTITY_SHEEP_AMBIENT, 1F);
		Pratique.dire(p, TextFormatting.GREEN, "Bêêê ! Te voilà mouton : promène-toi, broute. Accroupi : tu redeviens toi.");
	}

	/** Il reprend sa forme (cote serveur ; sans effet s'il n'est pas un mouton). */
	private static void redevenir(PlayerEntity p) {
		etat(p).calme = 0;
		ItemStack s = p.getItemStackFromSlot(EquipmentSlotType.CHEST);
		if (s.getItem() != Pratique.pelerine || !s.hasTag() || !s.getTag().getBoolean(MOUTON))
			return;
		s.getTag().remove(MOUTON);
		touffes(p, laine(), 40);
		son(p, SoundEvents.BLOCK_WOOL_BREAK, 1.2F);
	}

	/** Un mouton est petit : il passe sous les barrieres basses et voit le monde d'en bas. */
	@SubscribeEvent
	public static void taille(EntityEvent.Size e) {
		// le jeu demande aussi la taille pendant la creation du joueur, avant qu'il ait un inventaire
		if (!(e.getEntity() instanceof PlayerEntity) || ((PlayerEntity) e.getEntity()).inventory == null || !mouton((PlayerEntity) e.getEntity()))
			return;
		e.setNewSize(EntitySize.flexible(0.6F, 1.3F));
		e.setNewEyeHeight(1.1F);
	}

	@SubscribeEvent
	public static void tic(TickEvent.PlayerTickEvent e) {
		if (e.phase != TickEvent.Phase.END)
			return;
		PlayerEntity p = e.player;
		Etat t = etat(p);
		boolean mouton = mouton(p);
		if (mouton != t.etait) {
			t.etait = mouton;
			p.recalculateSize();
		}
		if (p.world.isRemote)
			return;
		double dx = p.getPosX() - t.x, dy = p.getPosY() - t.y, dz = p.getPosZ() - t.z, pas = Math.sqrt(dx * dx + dz * dz);
		t.x = p.getPosX();
		t.y = p.getPosY();
		t.z = p.getPosZ();
		boolean complete = complete(p) && p.isAlive() && !p.isSpectator();
		boolean calme = complete && !p.isPassenger() && !p.isSwingInProgress && !p.isHandActive() && p.hurtTime == 0;
		boolean immobile = pas < 0.01 && Math.abs(dy) < 0.01;
		boolean appuie = p.isSneaking() && !t.accroupi;
		t.accroupi = p.isSneaking();
		boolean herbe = p.isOnGround() && p.world.getBlockState(p.getPosition().down()).getMaterial() == Material.ORGANIC;
		if (mouton || p.getItemStackFromSlot(EquipmentSlotType.CHEST).getItem() == Pratique.pelerine && !complete) {
			if (!calme || appuie) {
				redevenir(p);
				t.accroupi = true;
				t.calme = -20; // le meme appui ne le rechange pas aussitot
			} else {
				if (p.getRNG().nextInt(300) == 0)
					son(p, SoundEvents.ENTITY_SHEEP_AMBIENT, 1F);
				t.broute = immobile && herbe && toison(p) < COUCHES ? t.broute + 1 : 0;
				if (t.broute > 0 && t.broute % 40 == 0) {
					touffes(p, new BlockParticleData(ParticleTypes.BLOCK, Blocks.GRASS_BLOCK.getDefaultState()), 6);
					son(p, SoundEvents.ENTITY_GENERIC_EAT, 0.8F);
				}
				if (t.broute >= BROUTE) {
					t.broute = 0;
					pousser(p);
				}
			}
		} else if (calme && p.isSneaking() && immobile && !p.isInWater()) {
			if (++t.calme >= CALME) {
				t.calme = 0;
				devenir(p);
			}
		} else
			t.calme = Math.min(0, t.calme + 1);
		if (!complete || pas <= 0 || pas > 1 || p.isPassenger() || toison(p) >= COUCHES || !herbe)
			return;
		t.chemin += pas;
		if (t.chemin < CHEMIN)
			return;
		t.chemin = 0;
		pousser(p);
	}

	/** Une couche de plus. */
	private static void pousser(PlayerEntity p) {
		int n = toison(p) + 1;
		toison(p, n);
		touffes(p, ParticleTypes.HAPPY_VILLAGER, 15);
		son(p, SoundEvents.BLOCK_GRASS_PLACE, 1.2F);
		Pratique.dire(p, TextFormatting.GREEN, "Ta toison pousse (" + n + " sur " + COUCHES + ").");
	}

	/** Les boss et les tres grosses betes ne se laissent pas avoir. */
	private static boolean dupe(MobEntity m) {
		return !LemopeBossIA.estBoss(m) && m.isNonBoss() && m.getMaxHealth() < 150;
	}

	public static void oublier(MobEntity m) {
		m.setAttackTarget(null);
		m.setRevengeTarget(null);
		m.getNavigator().clearPath();
	}

	@SubscribeEvent
	public static void cible(LivingSetAttackTargetEvent e) {
		if (e.getTarget() instanceof PlayerEntity && e.getEntityLiving() instanceof MobEntity && !e.getEntityLiving().world.isRemote
				&& mouton((PlayerEntity) e.getTarget()) && dupe((MobEntity) e.getEntityLiving()))
			oublier((MobEntity) e.getEntityLiving());
	}

	// ------------------------------------------------------------------ le berger

	@SubscribeEvent
	public static void arrivee(EntityJoinWorldEvent e) {
		if (!e.getWorld().isRemote && e.getEntity() instanceof MobEntity
				&& (e.getEntity().getType() == MoutonVerdoyantEntity.entity || e.getEntity().getType() == MoutonverdoyantTonduEntity.entity))
			((MobEntity) e.getEntity()).goalSelector.addGoal(1, new SuivreBerger((MobEntity) e.getEntity()));
	}

	private static class SuivreBerger extends Goal {
		private final MobEntity mouton;
		private PlayerEntity berger;
		private int attente;

		SuivreBerger(MobEntity mouton) {
			this.mouton = mouton;
			setMutexFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
		}

		private boolean valable(double distance) {
			return this.berger != null && this.berger.isAlive() && !this.berger.isSpectator() && complete(this.berger)
					&& this.mouton.getDistanceSq(this.berger) < distance * distance;
		}

		@Override
		public boolean shouldExecute() {
			if (this.attente-- > 0)
				return false;
			this.attente = 10;
			this.berger = this.mouton.world.getClosestPlayer(this.mouton, 14);
			return valable(14) && this.mouton.getDistanceSq(this.berger) > 16;
		}

		@Override
		public boolean shouldContinueExecuting() {
			return valable(18) && this.mouton.getDistanceSq(this.berger) > 9;
		}

		@Override
		public void tick() {
			this.mouton.getLookController().setLookPositionWithEntity(this.berger, 30, 30);
			if (this.attente-- <= 0) {
				this.attente = 8;
				this.mouton.getNavigator().tryMoveToEntityLiving(this.berger, 1.15);
			}
		}

		@Override
		public void resetTask() {
			this.mouton.getNavigator().clearPath();
			this.berger = null;
		}
	}
}
