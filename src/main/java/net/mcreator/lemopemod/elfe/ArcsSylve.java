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
 * Graver et retirer : sur l'autel de la Sylve (AutelSylve), l'arc au centre et les glyphes dans les 3 encoches.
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
		SPORES("spores", "Spores", TextFormatting.DARK_PURPLE, "nuage de spores empoisonnées"),
		GRAPPIN("grappin", "Grappin", TextFormatting.GRAY, "la flèche s'accroche : tu es tiré jusqu'à elle"),
		PASSAGE("passage", "Passage", TextFormatting.DARK_AQUA, "tu es téléporté là où la flèche tombe"),
		ECHANGE("echange", "Échange", TextFormatting.GREEN, "tu échanges ta place avec la créature touchée"),
		PUISSANCE("puissance", "Puissance", TextFormatting.GOLD, "+40 % de dégâts et plus de recul"),
		CHERCHEUSE("chercheuse", "Chercheuse", TextFormatting.RED, "la flèche suit la créature la plus proche");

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
			t.add(new StringTextComponent(TextFormatting.GRAY + "Se grave dans l'arc de la Sylve, sur l'autel de la Sylve."));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return true;
		}
	}

	public static class ArcSylveItem extends BowItem {
		/** La seve (mana de l'arc) : chaque tir en coute, elle remonte toute seule. Plus de fleches. */
		public static final int SEVE_MAX = 120;
		static final String CLE_SEVE = "SeveArc";

		ArcSylveItem() {
			super(new Item.Properties().group(ElfesSylveItemGroup.tab).maxStackSize(1));
		}

		public static int seve(ItemStack arc) {
			CompoundNBT t = arc.getTag();
			return t == null || !t.contains(CLE_SEVE) ? SEVE_MAX : t.getInt(CLE_SEVE);
		}

		static void seve(ItemStack arc, int v) {
			arc.getOrCreateTag().putInt(CLE_SEVE, Math.max(0, Math.min(SEVE_MAX, v)));
		}

		/** Un tir bien tendu coute 4 de seve, plus 2 par glyphe grave (retour du 13 decembre : l'arc se dechargeait trop vite). */
		public static int cout(ItemStack arc) {
			return 4 + 2 * glyphes(arc).size();
		}

		/** Un tir a moitie tendu coute moins (au moins 40 %). */
		static int cout(ItemStack arc, float force) {
			return Math.max(1, Math.round(cout(arc) * Math.max(0.4F, Math.min(1F, force))));
		}

		@Override
		public void inventoryTick(ItemStack arc, World w, Entity e, int slot, boolean enMain) {
			if (w.isRemote || e.ticksExisted % 20 != 0 || seve(arc) >= SEVE_MAX)
				return;
			int gain = 3;
			if (w.isDaytime() && w.canSeeSky(e.getPosition()))
				gain++; // la seve monte plus vite au soleil
			net.minecraft.world.biome.Biome.Category c = w.getBiome(e.getPosition()).getCategory();
			if (c == net.minecraft.world.biome.Biome.Category.FOREST || c == net.minecraft.world.biome.Biome.Category.JUNGLE)
				gain += 2; // et encore plus en foret
			seve(arc, seve(arc) + gain);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			ItemStack arc = j.getHeldItem(main);
			if (!j.abilities.isCreativeMode && seve(arc) < cout(arc, 0.4F)) {
				// plus de gros message : la jauge sous le viseur suffit (client/JaugeSeve), juste un petit bruit sec
				if (w.isRemote)
					j.playSound(SoundEvents.BLOCK_WOOD_STEP, 0.6F, 1.6F);
				return ActionResult.resultFail(arc);
			}
			j.setActiveHand(main);
			return ActionResult.resultConsume(arc);
		}

		/** Tir : une flèche de lumière, sans flèche dans le sac, payée en sève. */
		@Override
		public void onPlayerStoppedUsing(ItemStack arc, World w, LivingEntity tireur, int reste) {
			if (!(tireur instanceof PlayerEntity))
				return;
			PlayerEntity j = (PlayerEntity) tireur;
			float force = getArrowVelocity(getUseDuration(arc) - reste);
			if (force < 0.1F)
				return;
			if (!j.abilities.isCreativeMode && seve(arc) < cout(arc, force))
				return;
			if (!w.isRemote) {
				List<Glyphe> l = glyphes(arc);
				AbstractArrowEntity f = fleche(w, j, l);
				f.func_234612_a_(j, j.rotationPitch, j.rotationYaw, 0.0F, force * 3.0F, 1.0F);
				if (force >= 1.0F)
					f.setIsCritical(true);
				int p = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.enchantment.Enchantments.POWER, arc);
				if (p > 0)
					f.setDamage(f.getDamage() + p * 0.5 + 0.5);
				int k = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.enchantment.Enchantments.PUNCH, arc);
				if (k > 0) // la Puissance a deja mis son recul : on l'ajoute au Frappe
					f.setKnockbackStrength(k + (int) l.stream().filter(g -> g == Glyphe.PUISSANCE).count());
				if (net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel(net.minecraft.enchantment.Enchantments.FLAME, arc) > 0)
					f.setFire(100);
				w.addEntity(f);
				// Eclat : 2 fleches de plus par Eclat, sans l'Eclat (pas de reaction en chaine)
				int eclat = (int) l.stream().filter(g -> g == Glyphe.ECLAT).count();
				List<Glyphe> autres = new ArrayList<>(l);
				autres.removeIf(g -> g == Glyphe.ECLAT || g == Glyphe.PASSAGE || g == Glyphe.GRAPPIN || g == Glyphe.ECHANGE);
				Vector3d v = f.getMotion();
				for (int i = 1; i <= eclat; i++)
					for (int s = -1; s <= 1; s += 2) {
						double a = Math.toRadians(8 * i * s);
						AbstractArrowEntity c = fleche(w, j, autres);
						c.setPosition(f.getPosX(), f.getPosY(), f.getPosZ());
						c.setMotion(new Vector3d(v.x * Math.cos(a) - v.z * Math.sin(a), v.y, v.x * Math.sin(a) + v.z * Math.cos(a)));
						c.setDamage(f.getDamage() * 0.6);
						c.setIsCritical(f.getIsCritical());
						w.addEntity(c);
					}
				if (!j.abilities.isCreativeMode)
					seve(arc, seve(arc) - cout(arc, force));
				arc.damageItem(1, j, x -> x.sendBreakAnimation(j.getActiveHand()));
			}
			w.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 1.0F,
					1.0F / (random.nextFloat() * 0.4F + 1.2F) + force * 0.5F);
			w.playSound(null, j.getPosX(), j.getPosY(), j.getPosZ(), SoundEvents.BLOCK_NOTE_BLOCK_CHIME, SoundCategory.PLAYERS, 0.5F, 1.6F);
			j.addStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
		}

		/** Une fleche de lumiere : on ne la ramasse pas, elle laisse une traine. */
		private static AbstractArrowEntity fleche(World w, PlayerEntity j, List<Glyphe> l) {
			net.minecraft.entity.projectile.ArrowEntity f = new net.minecraft.entity.projectile.ArrowEntity(w, j);
			f.pickupStatus = AbstractArrowEntity.PickupStatus.DISALLOWED;
			f.getPersistentData().putBoolean("lumiere_sylve", true);
			marquer(f, l);
			TRAINEES.add(f);
			return f;
		}

		/** Pour les elfes (qui tirent avec cet arc) : les glyphes de l'arc passent dans la fleche. */
		@Override
		public AbstractArrowEntity customArrow(AbstractArrowEntity fleche) {
			Entity tireur = fleche.func_234616_v_();
			if (tireur instanceof LivingEntity) {
				ItemStack arc = ((LivingEntity) tireur).getActiveItemStack();
				if (!(arc.getItem() instanceof ArcSylveItem))
					arc = ((LivingEntity) tireur).getHeldItemMainhand();
				marquer(fleche, glyphes(arc));
			}
			return fleche;
		}

		// la barre sous l'icone montre la seve
		@Override
		public boolean showDurabilityBar(ItemStack s) {
			return seve(s) < SEVE_MAX || super.showDurabilityBar(s);
		}

		@Override
		public double getDurabilityForDisplay(ItemStack s) {
			return 1.0 - seve(s) / (double) SEVE_MAX;
		}

		@Override
		public int getRGBDurabilityForDisplay(ItemStack s) {
			return 0x6FE04A;
		}

		@Override
		@OnlyIn(Dist.CLIENT)
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			List<Glyphe> l = glyphes(s);
			t.add(new StringTextComponent(TextFormatting.GREEN + "Sève : " + seve(s) + "/" + SEVE_MAX + TextFormatting.GRAY + " (un tir : " + cout(s) + ")"));
			t.add(new StringTextComponent(TextFormatting.DARK_GREEN + "Tire des flèches de lumière : pas besoin de flèches."));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Glyphes : " + l.size() + "/" + MAX_GLYPHES));
			for (Glyphe g : l)
				t.add(new StringTextComponent(g.couleur + " • " + g.nom + TextFormatting.GRAY + " : " + g.effet));
			t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "Graver ou retirer les glyphes : sur l'autel de la Sylve."));
		}

		@Override
		public boolean hasEffect(ItemStack s) {
			return !glyphes(s).isEmpty() || super.hasEffect(s);
		}
	}

	static void marquer(AbstractArrowEntity f, List<Glyphe> l) {
		if (l.isEmpty())
			return;
		int puissance = (int) l.stream().filter(g -> g == Glyphe.PUISSANCE).count();
		if (puissance > 0) {
			f.setDamage(f.getDamage() * (1.0 + 0.4 * puissance));
			f.setKnockbackStrength(puissance);
		}
		int chercheuse = (int) l.stream().filter(g -> g == Glyphe.CHERCHEUSE).count();
		if (chercheuse > 0) {
			f.getPersistentData().putInt("chercheuse", chercheuse);
			TRAINEES.add(f);
		}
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
		if (niveau(l, Glyphe.GRAPPIN) > 0 && lanceur != null && lanceur.isAlive() && lanceur.getDistanceSq(p) < 48 * 48) {
			n = niveau(l, Glyphe.GRAPPIN);
			Vector3d d = p.subtract(lanceur.getPositionVec());
			double dist = d.length();
			Vector3d v = d.normalize().scale(Math.min(3.2, 0.9 + dist * (0.11 + 0.03 * n)));
			lanceur.setMotion(v.x, Math.max(v.y + 0.35, 0.45), v.z);
			lanceur.velocityChanged = true;
			lanceur.fallDistance = 0;
			lanceur.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 40, 0, false, false));
			w.spawnParticle(ParticleTypes.CRIT, p.x, p.y, p.z, 10, 0.2, 0.2, 0.2, 0.1);
			w.playSound(null, lanceur.getPosition(), SoundEvents.ENTITY_FISHING_BOBBER_RETRIEVE, SoundCategory.PLAYERS, 1F, 0.8F);
		}
		if (niveau(l, Glyphe.PASSAGE) > 0 && lanceur != null && lanceur.isAlive() && lanceur.world == w && lanceur.getDistanceSq(p) < 64 * 64) {
			BlockPos arrivee = cible != null ? cible.getPosition() : bp;
			if (w.isAirBlock(arrivee) && w.isAirBlock(arrivee.up()) || !w.getBlockState(arrivee).getMaterial().blocksMovement()
					&& !w.getBlockState(arrivee.up()).getMaterial().blocksMovement()) {
				nuage(w, ParticleTypes.PORTAL, lanceur.getPositionVec().add(0, 1, 0), 30);
				lanceur.setPositionAndUpdate(arrivee.getX() + 0.5, arrivee.getY(), arrivee.getZ() + 0.5);
				lanceur.fallDistance = 0;
				nuage(w, ParticleTypes.PORTAL, lanceur.getPositionVec().add(0, 1, 0), 30);
				w.playSound(null, arrivee, SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8F, 1.3F);
			}
		}
		if (niveau(l, Glyphe.ECHANGE) > 0 && cible != null && lanceur != null && lanceur.isAlive() && cible.isNonBoss() && lanceur.world == w
				&& lanceur.getDistanceSq(cible) < 64 * 64) {
			Vector3d a = lanceur.getPositionVec(), b = cible.getPositionVec();
			lanceur.setPositionAndUpdate(b.x, b.y, b.z);
			cible.setPositionAndUpdate(a.x, a.y, a.z);
			lanceur.fallDistance = 0;
			cible.fallDistance = 0;
			nuage(w, ParticleTypes.HAPPY_VILLAGER, a.add(0, 1, 0), 15);
			nuage(w, ParticleTypes.HAPPY_VILLAGER, b.add(0, 1, 0), 15);
			w.playSound(null, lanceur.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.8F, 1.6F);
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

	// ------------------------------------------------------------------ fleches de lumiere : traine et fleche chercheuse
	static final java.util.Set<AbstractArrowEntity> TRAINEES = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	@SubscribeEvent
	public void guider(net.minecraftforge.event.TickEvent.ServerTickEvent e) {
		if (e.phase != net.minecraftforge.event.TickEvent.Phase.END || TRAINEES.isEmpty())
			return;
		java.util.Iterator<AbstractArrowEntity> it = TRAINEES.iterator();
		while (it.hasNext()) {
			AbstractArrowEntity f = it.next();
			Vector3d v = f.getMotion();
			if (!f.isAlive() || f.world.isRemote || v.lengthSquared() < 0.01 || f.ticksExisted > 200) {
				it.remove();
				continue;
			}
			ServerWorld w = (ServerWorld) f.world;
			if (f.getPersistentData().getBoolean("lumiere_sylve") && f.ticksExisted % 2 == 0)
				w.spawnParticle(ParticleTypes.HAPPY_VILLAGER, f.getPosX(), f.getPosY(), f.getPosZ(), 1, 0.02, 0.02, 0.02, 0);
			int n = f.getPersistentData().getInt("chercheuse");
			if (n <= 0 || f.ticksExisted < 3)
				continue;
			Entity tireur = f.func_234616_v_();
			LivingEntity cible = null;
			double meilleur = Double.MAX_VALUE;
			Vector3d dir = v.normalize();
			for (LivingEntity c : w.getEntitiesWithinAABB(LivingEntity.class, f.getBoundingBox().grow(10 + 4 * n),
					c -> c.isAlive() && c != tireur && !(c instanceof PlayerEntity) && !(tireur != null && c.isOnSameTeam(tireur))
							&& !(c instanceof net.minecraft.entity.passive.TameableEntity && ((net.minecraft.entity.passive.TameableEntity) c).isTamed()))) {
				Vector3d vers = c.getPositionVec().add(0, c.getHeight() * 0.5, 0).subtract(f.getPositionVec());
				double d = vers.lengthSquared();
				if (d < 0.01 || vers.normalize().dotProduct(dir) < 0.3)
					continue; // seulement devant elle
				if (!(c instanceof net.minecraft.entity.monster.IMob))
					d *= 4; // elle prefere les monstres
				if (d < meilleur) {
					meilleur = d;
					cible = c;
				}
			}
			if (cible == null)
				continue;
			Vector3d vers = cible.getPositionVec().add(0, cible.getHeight() * 0.5, 0).subtract(f.getPositionVec()).normalize();
			double force = Math.min(0.6, 0.18 * n);
			Vector3d nv = dir.scale(1 - force).add(vers.scale(force)).normalize().scale(v.length());
			f.setMotion(nv);
			f.velocityChanged = true;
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
