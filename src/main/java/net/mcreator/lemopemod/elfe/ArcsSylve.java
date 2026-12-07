package net.mcreator.lemopemod.elfe;

import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.EntityRayTraceResult;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.particles.IParticleData;
import net.minecraft.nbt.StringNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BowItem;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.ItemModelsProperties;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import net.mcreator.lemopemod.itemgroup.ElfesSylveItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import javax.annotation.Nullable;

import java.util.List;
import java.util.ArrayList;

/**
 * Arc de la Sylve : un arc elfique dans lequel on grave jusqu'a 3 glyphes. Chaque fleche tiree porte leurs effets.
 * Graver : l'arc en main principale, un glyphe dans l'autre main, Maj + clic droit.
 * Retirer le dernier glyphe : Maj + clic droit avec l'autre main vide (le glyphe revient).
 * Deux fois le meme glyphe = effet plus fort. Les glyphes se fabriquent (glyphe vierge + ingredient) ou tombent des elfes.
 */
@Lemopemodv2ModElements.ModElement.Tag
public class ArcsSylve extends Lemopemodv2ModElements.ModElement {
	public static final int MAX_GLYPHES = 3;
	static final String CLE = "GlyphesSylve";

	/** Les glyphes : id, nom, couleur du texte, ce qu'ils font. */
	public enum Glyphe {
		RONCE("ronce", "Ronce", TextFormatting.DARK_GREEN, "poison et lenteur"),
		RACINES("racines", "Racines", TextFormatting.GOLD, "cloue la cible au sol"),
		FLORAISON("floraison", "Floraison", TextFormatting.LIGHT_PURPLE, "fait pousser les plantes où la flèche tombe"),
		ECLAT("eclat", "Éclat", TextFormatting.WHITE, "+2 flèches en éventail"),
		LUCIOLE("luciole", "Luciole", TextFormatting.YELLOW, "fait briller les créatures autour de l'impact"),
		BOURRASQUE("bourrasque", "Bourrasque", TextFormatting.AQUA, "projette la cible en arrière et en l'air"),
		SEVE("seve", "Sève", TextFormatting.RED, "te soigne à chaque touche"),
		SPORES("spores", "Spores", TextFormatting.DARK_PURPLE, "nuage de spores empoisonnées");

		public final String id, nom, effet;
		public final TextFormatting couleur;
		public Item item;

		Glyphe(String id, String nom, TextFormatting couleur, String effet) {
			this.id = id;
			this.nom = nom;
			this.couleur = couleur;
			this.effet = effet;
		}

		@Nullable
		static Glyphe de(String id) {
			for (Glyphe g : values())
				if (g.id.equals(id))
					return g;
			return null;
		}
	}

	public static Item arc, glypheVierge;

	public ArcsSylve(Lemopemodv2ModElements instance) {
		super(instance, 9425);
		MinecraftForge.EVENT_BUS.register(this);
	}

	@Override
	public void initElements() {
		elements.items.add(() -> arc = new ArcSylveItem().setRegistryName("arc_sylve"));
		elements.items.add(() -> glypheVierge = new Item(new Item.Properties().group(ElfesSylveItemGroup.tab)).setRegistryName("glyphe_vierge"));
		for (Glyphe g : Glyphe.values())
			elements.items.add(() -> g.item = new GlypheItem(g).setRegistryName("glyphe_" + g.id));
	}

	// ------------------------------------------------------------------ glyphes graves dans un arc
	public static List<Glyphe> glyphes(ItemStack arc) {
		List<Glyphe> l = new ArrayList<>();
		CompoundNBT t = arc.getTag();
		if (t == null)
			return l;
		ListNBT ln = t.getList(CLE, 8);
		for (int i = 0; i < ln.size(); i++) {
			Glyphe g = Glyphe.de(ln.getString(i));
			if (g != null)
				l.add(g);
		}
		return l;
	}

	static void ecrire(ItemStack arc, List<Glyphe> l) {
		ListNBT ln = new ListNBT();
		for (Glyphe g : l)
			ln.add(StringNBT.valueOf(g.id));
		arc.getOrCreateTag().put(CLE, ln);
	}

	static int niveau(List<String> l, Glyphe g) {
		int n = 0;
		for (String s : l)
			if (g.id.equals(s))
				n++;
		return n;
	}

	public static class GlypheItem extends Item {
		public final Glyphe glyphe;

		GlypheItem(Glyphe g) {
			super(new Item.Properties().group(ElfesSylveItemGroup.tab).maxStackSize(16));
			this.glyphe = g;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(glyphe.couleur + glyphe.effet));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Arc de la Sylve en main, ce glyphe dans l'autre main : Maj + clic droit pour le graver."));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}
	}

	public static class ArcSylveItem extends BowItem {
		/** La derniere fleche tiree (pour l'eventail de l'Eclat). */
		private static final ThreadLocal<AbstractArrowEntity> DERNIERE = new ThreadLocal<>();

		ArcSylveItem() {
			super(new Item.Properties().group(ElfesSylveItemGroup.tab).maxDamage(600));
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity p, Hand main) {
			ItemStack arc = p.getHeldItem(main);
			if (main == Hand.MAIN_HAND && p.isSecondaryUseActive()) {
				ItemStack autre = p.getHeldItemOffhand();
				List<Glyphe> l = glyphes(arc);
				if (autre.getItem() instanceof GlypheItem) {
					if (!w.isRemote) {
						if (l.size() >= MAX_GLYPHES)
							p.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "L'arc porte déjà " + MAX_GLYPHES + " glyphes. Maj + clic droit, autre main vide : retirer le dernier."), true);
						else {
							Glyphe g = ((GlypheItem) autre.getItem()).glyphe;
							l.add(g);
							ecrire(arc, l);
							if (!p.abilities.isCreativeMode)
								autre.shrink(1);
							w.playSound(null, p.getPosition(), SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.PLAYERS, 1F, 1.4F);
							((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, p.getPosX(), p.getPosYHeight(0.7), p.getPosZ(), 12, 0.4, 0.4, 0.4, 0);
							p.sendStatusMessage(new StringTextComponent(g.couleur + "Glyphe " + g.nom + " gravé (" + l.size() + "/" + MAX_GLYPHES + ")."), true);
						}
					}
					return ActionResult.func_233538_a_(arc, w.isRemote);
				}
				if (autre.isEmpty() && !l.isEmpty()) {
					if (!w.isRemote) {
						Glyphe g = l.remove(l.size() - 1);
						ecrire(arc, l);
						if (!p.inventory.addItemStackToInventory(new ItemStack(g.item)))
							p.dropItem(new ItemStack(g.item), false);
						w.playSound(null, p.getPosition(), SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.PLAYERS, 0.6F, 1.6F);
						p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Glyphe " + g.nom + " retiré."), true);
					}
					return ActionResult.func_233538_a_(arc, w.isRemote);
				}
			}
			return super.onItemRightClick(w, p, main);
		}

		@Override
		public AbstractArrowEntity customArrow(AbstractArrowEntity fleche) {
			Entity tireur = fleche.func_234616_v_();
			if (tireur instanceof LivingEntity) {
				ItemStack arc = ((LivingEntity) tireur).getActiveItemStack();
				if (!(arc.getItem() instanceof ArcSylveItem))
					arc = ((LivingEntity) tireur).getHeldItemMainhand();
				marquer(fleche, glyphes(arc));
			}
			DERNIERE.set(fleche);
			return fleche;
		}

		@Override
		public void onPlayerStoppedUsing(ItemStack arc, World w, LivingEntity tireur, int reste) {
			DERNIERE.remove();
			super.onPlayerStoppedUsing(arc, w, tireur, reste);
			AbstractArrowEntity f = DERNIERE.get();
			DERNIERE.remove();
			if (w.isRemote || f == null || !f.isAlive())
				return;
			int eclat = (int) glyphes(arc).stream().filter(g -> g == Glyphe.ECLAT).count();
			if (eclat <= 0)
				return;
			// eventail : 2 fleches de plus par Eclat, sans l'Eclat (pas de reaction en chaine), qu'on ne ramasse pas
			List<Glyphe> autres = glyphes(arc);
			autres.removeIf(g -> g == Glyphe.ECLAT);
			Vector3d v = f.getMotion();
			for (int i = 1; i <= eclat; i++) {
				for (int s = -1; s <= 1; s += 2) {
					double a = Math.toRadians(8 * i * s);
					Vector3d d = new Vector3d(v.x * Math.cos(a) - v.z * Math.sin(a), v.y, v.x * Math.sin(a) + v.z * Math.cos(a));
					AbstractArrowEntity c = (AbstractArrowEntity) f.getType().create(w);
					if (c == null)
						continue;
					c.setShooter(tireur);
					c.setPosition(f.getPosX(), f.getPosY(), f.getPosZ());
					c.setMotion(d);
					c.setDamage(f.getDamage() * 0.6);
					c.setIsCritical(f.getIsCritical());
					c.pickupStatus = AbstractArrowEntity.PickupStatus.CREATIVE_ONLY;
					marquer(c, autres);
					w.addEntity(c);
				}
			}
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			List<Glyphe> l = glyphes(s);
			t.add(new StringTextComponent(TextFormatting.GRAY + "Glyphes : " + l.size() + "/" + MAX_GLYPHES));
			for (Glyphe g : l)
				t.add(new StringTextComponent(g.couleur + " • " + g.nom + TextFormatting.GRAY + " : " + g.effet));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Glyphe dans l'autre main + Maj + clic droit : graver."));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Autre main vide + Maj + clic droit : retirer le dernier."));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return !glyphes(s).isEmpty() || super.hasEffect(s);
		}
	}

	static void marquer(AbstractArrowEntity f, List<Glyphe> l) {
		if (l.isEmpty())
			return;
		ListNBT ln = new ListNBT();
		for (Glyphe g : l)
			ln.add(StringNBT.valueOf(g.id));
		f.getPersistentData().put(CLE, ln);
	}

	// ------------------------------------------------------------------ impact des fleches gravees
	@SubscribeEvent
	public void impact(ProjectileImpactEvent.Arrow event) {
		AbstractArrowEntity f = event.getArrow();
		if (f.world.isRemote || !f.getPersistentData().contains(CLE))
			return;
		ListNBT ln = f.getPersistentData().getList(CLE, 8);
		f.getPersistentData().remove(CLE); // une seule fois (la fleche peut rebondir)
		List<String> l = new ArrayList<>();
		for (int i = 0; i < ln.size(); i++)
			l.add(ln.getString(i));
		ServerWorld w = (ServerWorld) f.world;
		RayTraceResult r = event.getRayTraceResult();
		Entity tireur = f.func_234616_v_();
		LivingEntity lanceur = tireur instanceof LivingEntity ? (LivingEntity) tireur : null;
		LivingEntity cible = null;
		if (r instanceof EntityRayTraceResult && ((EntityRayTraceResult) r).getEntity() instanceof LivingEntity)
			cible = (LivingEntity) ((EntityRayTraceResult) r).getEntity();
		if (cible != null && cible == lanceur)
			return;
		Vector3d p = r.getHitVec();
		BlockPos bp = r instanceof BlockRayTraceResult ? ((BlockRayTraceResult) r).getPos().offset(((BlockRayTraceResult) r).getFace()) : new BlockPos(p);

		int n;
		if ((n = niveau(l, Glyphe.RONCE)) > 0 && cible != null) {
			cible.addPotionEffect(new EffectInstance(Effects.POISON, 50 * n, n - 1));
			cible.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 60 * n, n - 1));
			nuage(w, ParticleTypes.ITEM_SLIME, p, 12);
		}
		if ((n = niveau(l, Glyphe.RACINES)) > 0 && cible != null && lanceur != null)
			ElfeEntity.racines(lanceur, cible, 1.0F + n, 30 + 25 * n);
		if ((n = niveau(l, Glyphe.FLORAISON)) > 0) {
			int k = ElfeEntity.fairePousser(w, bp, 1 + n, 3 * n, w.rand);
			nuage(w, ParticleTypes.HAPPY_VILLAGER, p, 10 + 6 * k);
		}
		if ((n = niveau(l, Glyphe.LUCIOLE)) > 0) {
			double ray = 4 + 4 * n;
			for (LivingEntity e : w.getEntitiesWithinAABB(LivingEntity.class, new net.minecraft.util.math.AxisAlignedBB(p, p).grow(ray), e -> e != lanceur))
				e.addPotionEffect(new EffectInstance(Effects.GLOWING, 200 * n, 0));
			nuage(w, ParticleTypes.END_ROD, p, 20);
		}
		if ((n = niveau(l, Glyphe.BOURRASQUE)) > 0 && cible != null) {
			Vector3d d = f.getMotion().mul(1, 0, 1).normalize();
			cible.setMotion(cible.getMotion().add(d.x * 0.9 * n, 0.35 + 0.15 * n, d.z * 0.9 * n));
			cible.velocityChanged = true;
			nuage(w, ParticleTypes.CLOUD, p, 14);
			w.playSound(null, cible.getPosition(), SoundEvents.ENTITY_PHANTOM_FLAP, SoundCategory.PLAYERS, 1F, 1.4F);
		}
		if ((n = niveau(l, Glyphe.SEVE)) > 0 && cible != null && lanceur != null) {
			lanceur.heal(1.5F * n);
			w.spawnParticle(ParticleTypes.HEART, lanceur.getPosX(), lanceur.getPosYHeight(0.9), lanceur.getPosZ(), n, 0.3, 0.2, 0.3, 0);
		}
		if ((n = niveau(l, Glyphe.SPORES)) > 0) {
			AreaEffectCloudEntity c = new AreaEffectCloudEntity(w, p.x, p.y, p.z);
			if (lanceur != null)
				c.setOwner(lanceur);
			c.setParticleData(ParticleTypes.MYCELIUM);
			c.setRadius(1.6F + n);
			c.setRadiusOnUse(-0.2F);
			c.setDuration(100 + 40 * n);
			c.setRadiusPerTick(-c.getRadius() / c.getDuration());
			c.setColor(0x7A9A3C);
			c.addEffect(new EffectInstance(Effects.POISON, 60, n - 1));
			w.addEntity(c);
		}
	}

	private static void nuage(ServerWorld w, IParticleData t, Vector3d p, int n) {
		w.spawnParticle(t, p.x, p.y, p.z, n, 0.35, 0.35, 0.35, 0.02);
	}

	// ------------------------------------------------------------------ rendu : l'arc se tend comme un arc normal
	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class Client {
		/** ItemModelsProperties.registerProperty n'est pas public avec ces noms : on passe par la reflexion. */
		private static void propriete(String nom, IItemPropertyGetter g) {
			try {
				java.lang.reflect.Method m = ObfuscationReflectionHelper.findMethod(ItemModelsProperties.class, "func_239418_a_", Item.class,
						ResourceLocation.class, IItemPropertyGetter.class);
				m.invoke(null, arc, new ResourceLocation(nom), g);
			} catch (Exception ex) {
				org.apache.logging.log4j.LogManager.getLogger().warn("Arc de la Sylve : propriete " + nom + " non enregistree", ex);
			}
		}

		@SubscribeEvent
		public static void proprietes(FMLClientSetupEvent event) {
			event.enqueueWork(() -> {
				propriete("pull", (s, w, e) -> e == null || e.getActiveItemStack() != s ? 0F : (s.getUseDuration() - e.getItemInUseCount()) / 20F);
				propriete("pulling", (s, w, e) -> e != null && e.isHandActive() && e.getActiveItemStack() == s ? 1F : 0F);
			});
		}
	}
}
