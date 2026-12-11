package net.mcreator.lemopemod.nain;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.ForgeHooks;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.DamageSource;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.potion.Effects;
import net.minecraft.potion.EffectInstance;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.block.BlockState;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.nain.Runes.Rune;

import java.util.Optional;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.ArrayDeque;

/** Ce que font les runes gravees sur les armes, les outils et les armures. */
public class EffetsRunes {
	private static final String FOUDRE = "lemope_rune_foudre";
	private static final String ANCETRES = "lemope_rune_ancetres";
	/** Vrai pendant qu'une rune casse des blocs en plus (pour ne pas relancer les runes sur ces blocs). */
	private static boolean enCours = false;

	private static int niv(ItemStack s, Rune r) {
		return Runes.niveau(s, r);
	}

	/** Somme des niveaux de la rune sur toutes les pieces d'armure portees. */
	private static int armure(LivingEntity e, Rune r) {
		int n = 0;
		for (ItemStack s : e.getArmorInventoryList())
			n += niv(s, r);
		return n;
	}

	private static int meilleurArmure(LivingEntity e, Rune r) {
		int n = 0;
		for (ItemStack s : e.getArmorInventoryList())
			n = Math.max(n, niv(s, r));
		return n;
	}

	// ================================================================== armes

	/** Tonnerre : sur un coup critique, la foudre tombe (les degats sont ajoutes au coup lui-meme). */
	@SubscribeEvent
	public void critique(CriticalHitEvent e) {
		PlayerEntity p = e.getPlayer();
		if (p.world.isRemote || !(e.getTarget() instanceof LivingEntity))
			return;
		boolean crit = e.getResult() == Event.Result.ALLOW || (e.getResult() == Event.Result.DEFAULT && e.isVanillaCritical());
		int n = niv(p.getHeldItemMainhand(), Rune.TONNERRE);
		if (!crit || n == 0)
			return;
		float chance = n >= 3 ? 1F : n == 2 ? 0.65F : 0.35F;
		if (p.getRNG().nextFloat() >= chance)
			return;
		LivingEntity c = (LivingEntity) e.getTarget();
		LightningBoltEntity b = EntityType.LIGHTNING_BOLT.create(p.world);
		if (b != null) {
			b.setPosition(c.getPosX(), c.getPosY(), c.getPosZ());
			b.setEffectOnly(true);
			p.world.addEntity(b);
		}
		c.getPersistentData().putInt(FOUDRE, n);
	}

	/** Fracas : un coup bien charge fait une onde de choc qui projette les monstres autour de la cible. */
	@SubscribeEvent
	public void attaque(AttackEntityEvent e) {
		PlayerEntity p = e.getPlayer();
		if (p.world.isRemote || !(e.getTarget() instanceof LivingEntity))
			return;
		int n = niv(p.getHeldItemMainhand(), Rune.FRACAS);
		if (n == 0 || p.getCooledAttackStrength(0.5F) < 0.9F)
			return;
		LivingEntity cible = (LivingEntity) e.getTarget();
		ServerWorld w = (ServerWorld) p.world;
		double rayon = 2 + n;
		AxisAlignedBB zone = cible.getBoundingBox().grow(rayon, 1.5, rayon);
		for (LivingEntity o : w.getEntitiesWithinAABB(LivingEntity.class, zone)) {
			if (o == p || o == cible || !o.isAlive())
				continue;
			if (o instanceof TameableEntity && ((TameableEntity) o).isOwner(p))
				continue;
			if (!(o instanceof IMob) && o.getType() != cible.getType())
				continue;
			double dx = o.getPosX() - cible.getPosX(), dz = o.getPosZ() - cible.getPosZ();
			o.attackEntityFrom(DamageSource.causePlayerDamage(p), 2F + 1.5F * n);
			o.applyKnockback(0.6F + 0.3F * n, -dx, -dz);
			o.setMotion(o.getMotion().add(0, 0.35 + 0.1 * n, 0));
			o.velocityChanged = true;
		}
		for (int i = 0; i < 16; i++) {
			double a = Math.PI * 2 * i / 16;
			w.spawnParticle(ParticleTypes.CLOUD, cible.getPosX() + Math.cos(a) * rayon * 0.7, cible.getPosY() + 0.1, cible.getPosZ() + Math.sin(a) * rayon * 0.7, 2,
					0.1, 0.05, 0.1, 0.02);
		}
		w.spawnParticle(ParticleTypes.EXPLOSION, cible.getPosX(), cible.getPosY() + 0.2, cible.getPosZ(), 1, 0, 0, 0, 0);
		w.playSound(null, cible.getPosX(), cible.getPosY(), cible.getPosZ(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.6F, 0.5F);
	}

	/** Brise-bouclier : desarme le bouclier d'un joueur qui se protege. */
	@SubscribeEvent
	public void avantCoup(LivingAttackEvent e) {
		Entity src = e.getSource().getImmediateSource();
		if (!(src instanceof PlayerEntity) || !(e.getEntityLiving() instanceof PlayerEntity) || src.world.isRemote)
			return;
		int n = niv(((PlayerEntity) src).getHeldItemMainhand(), Rune.BRISE_BOUCLIER);
		PlayerEntity cible = (PlayerEntity) e.getEntityLiving();
		if (n == 0 || !cible.isActiveItemStackBlocking())
			return;
		cible.getCooldownTracker().setCooldown(cible.getActiveItemStack().getItem(), 60 + 40 * n);
		cible.resetActiveHand();
		cible.world.setEntityState(cible, (byte) 30);
	}

	@SubscribeEvent
	public void coup(LivingHurtEvent e) {
		LivingEntity cible = e.getEntityLiving();
		if (cible.world.isRemote)
			return;
		DamageSource src = e.getSource();
		// --- armures : Montagne
		int montagne = armure(cible, Rune.MONTAGNE);
		if (montagne > 0 && src != DamageSource.OUT_OF_WORLD)
			e.setAmount(e.getAmount() * (1F - Math.min(0.45F, 0.05F * montagne)));
		// --- armes (corps a corps seulement)
		if (!(src.getImmediateSource() instanceof PlayerEntity))
			return;
		PlayerEntity p = (PlayerEntity) src.getImmediateSource();
		ItemStack arme = p.getHeldItemMainhand();
		CompoundNBT d = cible.getPersistentData();
		if (d.contains(FOUDRE)) {
			int n = d.getInt(FOUDRE);
			d.remove(FOUDRE);
			e.setAmount(e.getAmount() + 3F + 2F * n);
			cible.setFire(2);
		}
		if (arme.getTag() == null)
			return;
		int braise = niv(arme, Rune.BRAISE);
		if (braise > 0) {
			cible.setFire(3 * braise);
			for (EquipmentSlotType slot : new EquipmentSlotType[]{EquipmentSlotType.HEAD, EquipmentSlotType.CHEST, EquipmentSlotType.LEGS,
					EquipmentSlotType.FEET}) {
				ItemStack a = cible.getItemStackFromSlot(slot);
				if (!a.isEmpty() && a.isDamageable())
					a.damageItem(2 * braise, cible, x -> x.sendBreakAnimation(slot));
			}
		}
		int brise = niv(arme, Rune.BRISE_BOUCLIER);
		if (brise > 0) {
			float protection = Math.min(0.8F, cible.getTotalArmorValue() * 0.04F);
			e.setAmount(e.getAmount() * (1F + protection * 0.15F * brise));
		}
	}

	// ================================================================== armures

	/** Racine-de-pierre : moins de recul (plus du tout a partir de 90 %). */
	@SubscribeEvent
	public void recul(LivingKnockBackEvent e) {
		int n = armure(e.getEntityLiving(), Rune.RACINE);
		if (n == 0)
			return;
		float r = Math.min(1F, 0.3F * n);
		if (r >= 0.9F)
			e.setCanceled(true);
		else
			e.setStrength(e.getStrength() * (1F - r));
	}

	/** Ancetres : sauve de la mort, puis doit se recharger (un jour, 3/4 de jour ou une demi-journee). */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public void mort(LivingDeathEvent e) {
		if (!(e.getEntityLiving() instanceof PlayerEntity) || e.getEntityLiving().world.isRemote)
			return;
		PlayerEntity p = (PlayerEntity) e.getEntityLiving();
		int n = meilleurArmure(p, Rune.ANCETRES);
		if (n == 0 || e.getSource() == DamageSource.OUT_OF_WORLD)
			return;
		CompoundNBT d = p.getPersistentData().getCompound(PlayerEntity.PERSISTED_NBT_TAG);
		p.getPersistentData().put(PlayerEntity.PERSISTED_NBT_TAG, d);
		long maintenant = p.world.getGameTime();
		long dernier = d.getLong(ANCETRES);
		long recharge = n >= 3 ? 12000 : n == 2 ? 18000 : 24000;
		if (dernier > 0 && maintenant >= dernier && maintenant - dernier < recharge) {
			long reste = (recharge - (maintenant - dernier)) / 1200;
			p.sendStatusMessage(new StringTextComponent(TextFormatting.DARK_GRAY + "Les ancêtres se taisent... (encore " + reste + " min)"), false);
			return;
		}
		e.setCanceled(true);
		d.putLong(ANCETRES, maintenant);
		p.setHealth(4F + 2F * n);
		p.clearActivePotions();
		p.addPotionEffect(new EffectInstance(Effects.REGENERATION, 200, 1));
		p.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 200, n));
		p.addPotionEffect(new EffectInstance(Effects.FIRE_RESISTANCE, 400, 0));
		p.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 100, 1));
		p.world.setEntityState(p, (byte) 35);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Les ancêtres de Forge-Noire te relèvent !"), false);
	}

	// ================================================================== outils

	public static boolean estMinerai(BlockState s) {
		if (s.isIn(Tags.Blocks.ORES))
			return true;
		if (s.getBlock().getRegistryName() == null)
			return false;
		String n = s.getBlock().getRegistryName().getPath();
		return n.startsWith("minerai_") || n.endsWith("_ore");
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public void casse(BlockEvent.BreakEvent e) {
		if (enCours || e.isCanceled() || !(e.getPlayer() instanceof ServerPlayerEntity) || !(e.getWorld() instanceof ServerWorld))
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.getPlayer();
		ItemStack outil = p.getHeldItemMainhand();
		if (p.isCreative() || outil.getTag() == null)
			return;
		int filon = niv(outil, Rune.FILON), galerie = niv(outil, Rune.GALERIE), fonte = niv(outil, Rune.FONTE);
		if (filon + galerie + fonte == 0)
			return;
		ServerWorld w = (ServerWorld) e.getWorld();
		BlockPos pos = e.getPos();
		BlockState st = e.getState();
		boolean minerai = estMinerai(st);
		List<BlockPos> autres = new ArrayList<>();
		if (!p.isSneaking()) {
			if (filon > 0 && minerai)
				autres = veine(w, pos, st.getBlock(), 8 << (filon - 1));
			else if (galerie > 0)
				autres = tunnel(p, w, pos, galerie, st.getBlockHardness(w, pos));
		}
		enCours = true;
		try {
			if (fonte > 0 && minerai && ForgeHooks.canHarvestBlock(st, p, w, pos)) {
				e.setCanceled(true);
				casser(p, w, pos, outil, true);
			}
			for (BlockPos q : autres) {
				if (outil.isEmpty() || p.getHeldItemMainhand() != outil)
					break;
				casser(p, w, q, outil, fonte > 0);
			}
		} finally {
			enCours = false;
		}
	}

	/** Les blocs identiques relies (meme en diagonale), sans le premier. */
	private static List<BlockPos> veine(World w, BlockPos depart, Block b, int max) {
		List<BlockPos> l = new ArrayList<>();
		Set<BlockPos> vus = new HashSet<>();
		ArrayDeque<BlockPos> file = new ArrayDeque<>();
		file.add(depart);
		vus.add(depart);
		while (!file.isEmpty() && l.size() < max) {
			BlockPos c = file.poll();
			for (int dx = -1; dx <= 1; dx++)
				for (int dy = -1; dy <= 1; dy++)
					for (int dz = -1; dz <= 1; dz++) {
						BlockPos q = c.add(dx, dy, dz);
						if (vus.contains(q) || l.size() >= max)
							continue;
						vus.add(q);
						if (w.getBlockState(q).getBlock() == b) {
							l.add(q);
							file.add(q);
						}
					}
		}
		return l;
	}

	/** Le tunnel autour du bloc vise : 3x3, 3x3 sur 2 de fond, ou 5x5. */
	private static List<BlockPos> tunnel(PlayerEntity p, World w, BlockPos pos, int n, float durete) {
		List<BlockPos> l = new ArrayList<>();
		RayTraceResult r = p.pick(6.0D, 1F, false);
		Direction face = r instanceof BlockRayTraceResult ? ((BlockRayTraceResult) r).getFace() : Direction.getFacingDirections(p)[0].getOpposite();
		Direction fond = face.getOpposite();
		Direction u, v;
		if (face.getAxis() == Direction.Axis.Y) {
			u = Direction.EAST;
			v = Direction.SOUTH;
		} else {
			u = Direction.UP;
			v = face.rotateY();
		}
		int rayon = n >= 3 ? 2 : 1, profondeur = n == 2 ? 2 : 1;
		for (int k = 0; k < profondeur; k++)
			for (int a = -rayon; a <= rayon; a++)
				for (int b = -rayon; b <= rayon; b++) {
					if (k == 0 && a == 0 && b == 0)
						continue;
					BlockPos q = pos.offset(fond, k).offset(u, a).offset(v, b);
					BlockState s = w.getBlockState(q);
					float h = s.getBlockHardness(w, q);
					if (s.isAir(w, q) || h < 0 || h > Math.max(durete, 0.5F) * 2F + 1F)
						continue;
					l.add(q);
				}
		return l;
	}

	/** Casse un bloc comme le joueur l'aurait fait (butin, experience, usure de l'outil), fondu si besoin. */
	private static void casser(ServerPlayerEntity p, ServerWorld w, BlockPos pos, ItemStack outil, boolean fonte) {
		BlockState st = w.getBlockState(pos);
		if (st.isAir(w, pos) || st.getBlockHardness(w, pos) < 0)
			return;
		if (!ForgeHooks.canHarvestBlock(st, p, w, pos) || outil.getDestroySpeed(st) <= 1F)
			return;
		TileEntity te = w.getTileEntity(pos);
		if (te != null)
			return;
		int fortune = EnchantmentHelper.getEnchantmentLevel(Enchantments.FORTUNE, outil);
		int soie = EnchantmentHelper.getEnchantmentLevel(Enchantments.SILK_TOUCH, outil);
		List<ItemStack> butin = Block.getDrops(st, w, pos, null, p, outil);
		int xp = st.getExpDrop(w, pos, fortune, soie);
		boolean fondre = fonte && estMinerai(st);
		ItemStack copie = outil.copy();
		w.destroyBlock(pos, false, p);
		float xpFour = 0;
		for (ItemStack d : butin) {
			if (fondre) {
				Optional<FurnaceRecipe> rec = w.getRecipeManager().getRecipe(IRecipeType.SMELTING, new Inventory(d), w);
				if (rec.isPresent()) {
					ItemStack f = rec.get().getRecipeOutput().copy();
					f.setCount(f.getCount() * d.getCount());
					xpFour += rec.get().getExperience() * d.getCount();
					d = f;
				}
			}
			Block.spawnAsEntity(w, pos, d);
		}
		xp += MathHelper.floor(xpFour) + (w.rand.nextFloat() < xpFour - MathHelper.floor(xpFour) ? 1 : 0);
		if (xp > 0)
			w.addEntity(new ExperienceOrbEntity(w, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, xp));
		st.spawnAdditionalDrops(w, pos, copie);
		if (fondre)
			w.spawnParticle(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.01);
		outil.onBlockDestroyed(w, st, pos, p);
		if (outil.isEmpty())
			p.sendBreakAnimation(Hand.MAIN_HAND);
	}

	/** Echo : accroupi avec l'outil en main, indique le minerai le plus proche (toutes les 2 secondes). */
	@SubscribeEvent
	public void echo(TickEvent.PlayerTickEvent e) {
		if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayerEntity) || !e.player.isSneaking() || e.player.ticksExisted % 40 != 0)
			return;
		ServerPlayerEntity p = (ServerPlayerEntity) e.player;
		int n = niv(p.getHeldItemMainhand(), Rune.ECHO);
		if (n == 0)
			return;
		ServerWorld w = p.getServerWorld();
		int r = 4 + 4 * n;
		BlockPos centre = p.getPosition();
		BlockPos meilleur = null;
		double best = Double.MAX_VALUE;
		int compte = 0;
		BlockPos.Mutable q = new BlockPos.Mutable();
		for (int dx = -r; dx <= r; dx++)
			for (int dy = -r; dy <= r; dy++)
				for (int dz = -r; dz <= r; dz++) {
					q.setPos(centre.getX() + dx, centre.getY() + dy, centre.getZ() + dz);
					if (!estMinerai(w.getBlockState(q)))
						continue;
					compte++;
					double d = dx * dx + dy * dy + dz * dz;
					if (d < best) {
						best = d;
						meilleur = q.toImmutable();
					}
				}
		if (meilleur == null) {
			p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Écho : aucun minerai à " + r + " blocs."), true);
			return;
		}
		int dx = meilleur.getX() - centre.getX(), dy = meilleur.getY() - centre.getY(), dz = meilleur.getZ() - centre.getZ();
		String ns = dz < -1 ? "nord" : dz > 1 ? "sud" : "", eo = dx > 1 ? "est" : dx < -1 ? "ouest" : "";
		String horiz = ns.isEmpty() ? eo : eo.isEmpty() ? ns : ns + "-" + eo;
		String dir = (dy < -1 ? "en bas" : dy > 1 ? "en haut" : "à ta hauteur") + (horiz.isEmpty() ? "" : ", " + horiz);
		p.sendStatusMessage(new StringTextComponent(TextFormatting.LIGHT_PURPLE + "Écho : ").append(w.getBlockState(meilleur).getBlock().getTranslatedName())
				.appendString(TextFormatting.LIGHT_PURPLE + " à " + (int) Math.round(Math.sqrt(best)) + " blocs (" + dir + "). " + compte + " minerai"
						+ (compte > 1 ? "s" : "") + " autour."), true);
		w.spawnParticle(p, ParticleTypes.END_ROD, true, meilleur.getX() + 0.5, meilleur.getY() + 0.5, meilleur.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0.01);
	}
}
