package net.mcreator.lemopemod.rat;

import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.fml.network.FMLPlayMessages;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.Explosion;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.IndirectEntityDamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ActionResult;
import net.minecraft.stats.Stats;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.network.IPacket;
import net.minecraft.item.UseAction;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.projectile.ProjectileItemEntity;
import net.minecraft.entity.projectile.ProjectileHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.client.renderer.entity.SpriteRenderer;
import net.minecraft.client.Minecraft;

import net.mcreator.lemopemod.itemgroup.Onglets;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;

/** Les armes que seul le Rat de l'Atelier-terrier sait fabriquer : le mousquet, ses cartouches et la bombe. Dessins : outils/village/armes_rats.py. */
@Lemopemodv2ModElements.ModElement.Tag
public class ArmesRats extends Lemopemodv2ModElements.ModElement {
	public static Item mousquet, bombe, cartouche;
	public static final EntityType<Bombe> lancee = lancee();

	private static EntityType<Bombe> lancee() {
		EntityType<Bombe> t = EntityType.Builder.<Bombe>create(Bombe::new, EntityClassification.MISC).setCustomClientFactory(Bombe::new).setTrackingRange(64).setUpdateInterval(2)
				.setShouldReceiveVelocityUpdates(true).size(0.35F, 0.35F).build("bombe_rat");
		t.setRegistryName("bombe_rat");
		return t;
	}

	public ArmesRats(Lemopemodv2ModElements instance) {
		super(instance, 9815);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> mousquet = new Mousquet());
		elements.items.add(() -> bombe = new BombeObjet());
		elements.items.add(() -> cartouche = new Item(new Item.Properties().group(Onglets.RATS)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
				l.add(new StringTextComponent(TextFormatting.GRAY + "Pour le mousquet de rat"));
			}
		}.setRegistryName("cartouche_rat"));
		elements.entities.add(() -> lancee);
	}

	/**
	 * Comme l'arbalete : on garde le clic droit pour charger (poudre, balle, baguette), la balle reste dans le canon, meme range, et le clic
	 * suivant tire. Accroupi, le tir est precis. Gestes a l'ecran : client/MousquetEnMain.
	 */
	public static class Mousquet extends Item {
		public static final int CHARGER = 40;
		private static final int PORTEE = 48;
		private static final String CHARGE = "charge";
		private static final float DEGATS = 13;

		Mousquet() {
			super(new Item.Properties().group(Onglets.RATS).maxDamage(320));
			setRegistryName("mousquet_rat");
		}

		@Override
		public UseAction getUseAction(ItemStack s) {
			return UseAction.CROSSBOW;
		}

		@Override
		public int getUseDuration(ItemStack s) {
			return 72000;
		}

		private static ItemStack cartouches(PlayerEntity p) {
			if (p.getHeldItemOffhand().getItem() == cartouche)
				return p.getHeldItemOffhand();
			for (int i = 0; i < p.inventory.getSizeInventory(); i++)
				if (p.inventory.getStackInSlot(i).getItem() == cartouche)
					return p.inventory.getStackInSlot(i);
			return ItemStack.EMPTY;
		}

		/** La balle est-elle dans le canon ? */
		public static boolean charge(ItemStack s) {
			return s.hasTag() && s.getTag().getBoolean(CHARGE);
		}

		/** Charger ou tirer ne fait pas sortir l'arme de l'ecran ; changer d'arme, si. */
		@Override
		public boolean shouldCauseReequipAnimation(ItemStack avant, ItemStack apres, boolean autreCase) {
			return autreCase || avant.getItem() != apres.getItem();
		}

		private static void son(World w, LivingEntity e, net.minecraft.util.SoundEvent s, float volume, float ton) {
			w.playSound(null, e.getPosX(), e.getPosY(), e.getPosZ(), s, SoundCategory.PLAYERS, volume, ton);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
			ItemStack s = p.getHeldItem(main);
			if (charge(s)) {
				p.getCooldownTracker().setCooldown(this, 12);
				if (!w.isRemote) {
					s.getTag().remove(CHARGE);
					p.addStat(Stats.ITEM_USED.get(this));
					s.damageItem(1, p, x -> x.sendBreakAnimation(main));
					tirer((ServerWorld) w, p, main);
				}
				return ActionResult.resultConsume(s);
			}
			if (cartouches(p).isEmpty() && !p.abilities.isCreativeMode) {
				if (!w.isRemote)
					p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Il te faut des cartouches : l'Atelier-terrier en fabrique."), true);
				return ActionResult.resultFail(s);
			}
			p.setActiveHand(main);
			return ActionResult.resultConsume(s);
		}

		/** Les bruits du chargement : la poudre, la balle, la baguette deux fois, puis le chien qu'on arme. */
		@Override
		public void onUsingTick(ItemStack s, LivingEntity e, int reste) {
			if (e.world.isRemote)
				return;
			int t = getUseDuration(s) - reste;
			if (t == 3)
				son(e.world, e, SoundEvents.BLOCK_SAND_PLACE, 0.6F, 1.6F);
			else if (t == 12)
				son(e.world, e, SoundEvents.ITEM_ARMOR_EQUIP_CHAIN, 0.7F, 1.6F);
			else if (t == 20 || t == 29)
				son(e.world, e, SoundEvents.ITEM_CROSSBOW_LOADING_MIDDLE, 0.8F, 1.2F);
			else if (t == CHARGER) {
				son(e.world, e, SoundEvents.ITEM_CROSSBOW_LOADING_END, 1F, 0.8F);
				if (e instanceof PlayerEntity)
					((PlayerEntity) e).sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Chargé : lâche, puis clic droit pour tirer."), true);
			}
		}

		@Override
		public void onPlayerStoppedUsing(ItemStack s, World w, LivingEntity e, int reste) {
			if (!(e instanceof PlayerEntity) || w.isRemote || getUseDuration(s) - reste < CHARGER)
				return;
			PlayerEntity p = (PlayerEntity) e;
			ItemStack balles = cartouches(p);
			if (!p.abilities.isCreativeMode) {
				if (balles.isEmpty())
					return;
				balles.shrink(1);
			}
			s.getOrCreateTag().putBoolean(CHARGE, true);
		}

		private static void tirer(ServerWorld w, PlayerEntity p, Hand main) {
			Vector3d oeil = p.getEyePosition(1), vers = p.getLookVec();
			// la poudre noire n'est pas precise : la balle s'ecarte un peu
			double ecart = p.isSneaking() ? 0.0005 : 0.006;
			vers = vers.add(p.getRNG().nextGaussian() * ecart, p.getRNG().nextGaussian() * ecart, p.getRNG().nextGaussian() * ecart).normalize();
			Vector3d fin = oeil.add(vers.scale(PORTEE));
			RayTraceResult mur = w.rayTraceBlocks(new RayTraceContext(oeil, fin, RayTraceContext.BlockMode.COLLIDER, RayTraceContext.FluidMode.NONE, p));
			if (mur.getType() != RayTraceResult.Type.MISS)
				fin = mur.getHitVec();
			EntityRayTraceResult vise = ProjectileHelper.rayTraceEntities(w, p, oeil, fin, p.getBoundingBox().expand(vers.scale(PORTEE)).grow(1),
					x -> !x.isSpectator() && x.canBeCollidedWith() && x != p.getRidingEntity());
			Vector3d cote = vers.crossProduct(new Vector3d(0, 1, 0)).normalize(), bouche = oeil.add(vers.scale(1.3)).add(cote.scale(main == Hand.MAIN_HAND ? 0.25 : -0.25)).add(0, -0.15, 0);
			w.playSound(null, p.getPosition(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 0.8F, 1.9F);
			w.playSound(null, p.getPosition(), SoundEvents.ENTITY_FIREWORK_ROCKET_BLAST, SoundCategory.PLAYERS, 1.4F, 0.5F);
			w.spawnParticle(ParticleTypes.FLAME, bouche.x, bouche.y, bouche.z, 6, 0.05, 0.05, 0.05, 0.03);
			w.spawnParticle(ParticleTypes.LARGE_SMOKE, bouche.x, bouche.y, bouche.z, 8, 0.12, 0.08, 0.12, 0.02);
			if (vise != null) {
				Entity c = vise.getEntity();
				fin = c.getBoundingBox().rayTrace(oeil, fin).orElse(c.getPositionVec().add(0, c.getHeight() / 2, 0));
				if (c.attackEntityFrom(new IndirectEntityDamageSource("lemope_balle", p, p).setProjectile(), DEGATS) && c instanceof LivingEntity)
					((LivingEntity) c).applyKnockback(0.6F, -vers.x, -vers.z);
				w.spawnParticle(ParticleTypes.CRIT, fin.x, fin.y, fin.z, 10, 0.2, 0.2, 0.2, 0.2);
			} else if (mur.getType() != RayTraceResult.Type.MISS)
				w.spawnParticle(ParticleTypes.POOF, fin.x, fin.y, fin.z, 5, 0.05, 0.05, 0.05, 0.02);
			Vector3d d = fin.subtract(bouche);
			double l = d.length();
			for (double k = 1; k < l && k < 24; k += 0.8)
				w.spawnParticle(ParticleTypes.SMOKE, bouche.x + d.x * k / l, bouche.y + d.y * k / l, bouche.z + d.z * k / l, 1, 0.01, 0.01, 0.01, 0);
		}

		@Override
		public int getItemEnchantability() {
			return 1;
		}

		@Override
		public boolean getIsRepairable(ItemStack s, ItemStack avec) {
			return avec.getItem() == net.minecraft.item.Items.IRON_INGOT;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.GRAY + (charge(s) ? TextFormatting.GOLD + "Chargé : clic droit pour tirer" : "Garde le clic droit 2 secondes pour charger")));
			l.add(new StringTextComponent(TextFormatting.GRAY + "La balle reste dans le canon. Accroupi : tir précis"));
			l.add(new StringTextComponent(TextFormatting.BLUE + "" + (int) DEGATS + " de dégâts, une cartouche par coup"));
		}
	}

	/** Eclate au premier choc. Elle blesse, mais n'abime aucun bloc. */
	public static class BombeObjet extends Item {
		BombeObjet() {
			super(new Item.Properties().group(Onglets.RATS).maxStackSize(16));
			setRegistryName("bombe_rat");
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
			ItemStack s = p.getHeldItem(main);
			w.playSound(null, p.getPosition(), SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.PLAYERS, 0.7F, 1.4F);
			p.getCooldownTracker().setCooldown(this, 25);
			if (!w.isRemote) {
				Bombe b = new Bombe(lancee, p, w);
				ItemStack une = s.copy();
				une.setCount(1);
				b.setItem(une);
				b.func_234612_a_(p, p.rotationPitch, p.rotationYaw, -8, 0.95F, 0.6F);
				w.addEntity(b);
			}
			p.addStat(Stats.ITEM_USED.get(this));
			if (!p.abilities.isCreativeMode)
				s.shrink(1);
			return ActionResult.func_233538_a_(s, w.isRemote);
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> l, ITooltipFlag f) {
			l.add(new StringTextComponent(TextFormatting.GRAY + "À lancer : elle éclate au premier choc"));
			l.add(new StringTextComponent(TextFormatting.BLUE + "N'abîme aucun bloc"));
		}
	}

	public static class Bombe extends ProjectileItemEntity {
		public Bombe(EntityType<? extends Bombe> type, World w) {
			super(type, w);
		}

		Bombe(EntityType<? extends Bombe> type, LivingEntity de, World w) {
			super(type, de, w);
		}

		public Bombe(FMLPlayMessages.SpawnEntity paquet, World w) {
			super(lancee, w);
		}

		@Override
		protected Item getDefaultItem() {
			return bombe;
		}

		@Override
		public void tick() {
			super.tick();
			if (world.isRemote)
				world.addParticle(ParticleTypes.SMOKE, getPosX(), getPosY() + 0.4, getPosZ(), 0, 0.02, 0);
		}

		@Override
		protected void onImpact(RayTraceResult r) {
			super.onImpact(r);
			if (world.isRemote || !isAlive())
				return;
			Entity de = func_234616_v_();
			world.createExplosion(this, DamageSource.causeExplosionDamage(de instanceof LivingEntity ? (LivingEntity) de : null), null, getPosX(), getPosY() + 0.1, getPosZ(), 2.3F, false, Explosion.Mode.NONE);
			((ServerWorld) world).spawnParticle(ParticleTypes.LAVA, getPosX(), getPosY() + 0.2, getPosZ(), 12, 0.3, 0.2, 0.3, 0);
			remove();
		}

		@Override
		public IPacket<?> createSpawnPacket() {
			return NetworkHooks.getEntitySpawningPacket(this);
		}
	}

	@Mod.EventBusSubscriber(modid = "lemopemodv2", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Client {
		@SubscribeEvent
		public static void rendus(FMLClientSetupEvent event) {
			RenderingRegistry.registerEntityRenderingHandler(lancee, m -> new SpriteRenderer<Bombe>(m, Minecraft.getInstance().getItemRenderer()));
		}
	}
}
