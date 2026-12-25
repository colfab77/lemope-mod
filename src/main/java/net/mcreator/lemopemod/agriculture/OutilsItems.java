package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.RayTraceContext;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.Direction;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.tags.FluidTags;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.ListNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.BoneMealItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.IGrowable;
import net.minecraft.block.FarmlandBlock;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.LinkedHashMap;

/** Les outils du jardinier : faucille, arrosoir, sac de graines, engrais. */
public final class OutilsItems {
	private OutilsItems() {
	}

	/** Faucille : clic droit, recolte toutes les plantes mures autour (3x3) et les laisse repousser. */
	public static class Faucille extends Item {
		public Faucille(Item.Properties p) {
			super(p.maxDamage(500));
			setRegistryName("faucille");
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			BlockPos c = ctx.getPos();
			int n = 0;
			for (BlockPos p : BlockPos.getAllInBoxMutable(c.add(-1, -1, -1), c.add(1, 1, 1)))
				if (Recolte.recolter((ServerWorld) w, p.toImmutable()))
					n++;
			if (n == 0)
				return ActionResultType.PASS;
			PlayerEntity j = ctx.getPlayer();
			if (j != null)
				ctx.getItem().damageItem(n, j, e -> e.sendBreakAnimation(ctx.getHand()));
			w.playSound(null, c, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, 0.8f);
			return ActionResultType.SUCCESS;
		}
	}

	/** Arrosoir : se remplit dans l'eau ; arrose 3x3 (terre humide et les plantes poussent un peu). 20 arrosages. */
	public static class Arrosoir extends Item {
		public static final int MAX = 20;

		public Arrosoir(Item.Properties p) {
			super(p.maxStackSize(1));
			setRegistryName("arrosoir");
		}

		static int eau(ItemStack s) {
			return s.hasTag() ? s.getTag().getInt("eau") : 0;
		}

		static void remplir(World w, PlayerEntity j, ItemStack s, BlockPos p) {
			s.getOrCreateTag().putInt("eau", MAX);
			w.playSound(null, p, SoundEvents.ITEM_BUCKET_FILL, SoundCategory.PLAYERS, 1f, 1.2f);
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			ItemStack s = j.getHeldItem(main);
			BlockRayTraceResult r = rayTrace(w, j, RayTraceContext.FluidMode.SOURCE_ONLY);
			if (r.getType() == RayTraceResult.Type.BLOCK && w.getFluidState(r.getPos()).isTagged(FluidTags.WATER)) {
				if (!w.isRemote)
					remplir(w, j, s, r.getPos());
				return new ActionResult<>(ActionResultType.SUCCESS, s);
			}
			return new ActionResult<>(ActionResultType.PASS, s);
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			ItemStack s = ctx.getItem();
			BlockPos c = ctx.getPos();
			if (w.getFluidState(c.offset(ctx.getFace())).isTagged(FluidTags.WATER) || w.getFluidState(c).isTagged(FluidTags.WATER)) {
				if (!w.isRemote)
					remplir(w, ctx.getPlayer(), s, c);
				return ActionResultType.func_233537_a_(w.isRemote);
			}
			if (eau(s) <= 0) {
				if (!w.isRemote && ctx.getPlayer() != null)
					ctx.getPlayer().sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "L'arrosoir est vide : remplis-le dans l'eau."), true);
				return ActionResultType.FAIL;
			}
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			ServerWorld sw = (ServerWorld) w;
			for (BlockPos p : BlockPos.getAllInBoxMutable(c.add(-1, -1, -1), c.add(1, 1, 1))) {
				BlockPos q = p.toImmutable();
				BlockState st = sw.getBlockState(q);
				if (st.getBlock() instanceof FarmlandBlock && st.get(FarmlandBlock.MOISTURE) < 7)
					sw.setBlockState(q, st.with(FarmlandBlock.MOISTURE, 7), 2);
				else if (st.getBlock() instanceof IGrowable || st.ticksRandomly() && net.mcreator.lemopemod.outils.Cultures.estCulture(st)) {
					if (sw.rand.nextFloat() < 0.5f)
						st.randomTick(sw, q, sw.rand);
				}
			}
			sw.spawnParticle(ParticleTypes.SPLASH, c.getX() + 0.5, c.getY() + 1.1, c.getZ() + 0.5, 30, 1.0, 0.1, 1.0, 0.1);
			w.playSound(null, c, SoundEvents.ITEM_BUCKET_EMPTY, SoundCategory.BLOCKS, 0.4f, 1.6f);
			if (ctx.getPlayer() == null || !ctx.getPlayer().abilities.isCreativeMode)
				s.getOrCreateTag().putInt("eau", eau(s) - 1);
			return ActionResultType.SUCCESS;
		}

		@Override
		public boolean showDurabilityBar(ItemStack s) {
			return true;
		}

		@Override
		public double getDurabilityForDisplay(ItemStack s) {
			return 1.0 - eau(s) / (double) MAX;
		}

		@Override
		public int getRGBDurabilityForDisplay(ItemStack s) {
			return 0x3A8ADF;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.AQUA + "Eau : " + eau(s) + "/" + MAX));
		}
	}

	/**
	 * Sac de graines : clic droit en l'air = range toutes les graines de l'inventaire (avec leurs qualites) ;
	 * accroupi en l'air = les rend ; clic droit sur une terre labouree = seme en 3x3.
	 */
	public static class SacGraines extends Item {
		public static final int MAX = 576;

		public SacGraines(Item.Properties p) {
			super(p.maxStackSize(1));
			setRegistryName("sac_graines");
		}

		static ListNBT liste(ItemStack s) {
			return s.getOrCreateTag().getList("graines", 10);
		}

		static int total(ItemStack s) {
			int n = 0;
			ListNBT l = liste(s);
			for (int i = 0; i < l.size(); i++)
				n += l.getCompound(i).getInt("Count");
			return n;
		}

		@Override
		public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity j, Hand main) {
			ItemStack sac = j.getHeldItem(main);
			if (w.isRemote)
				return new ActionResult<>(ActionResultType.SUCCESS, sac);
			ListNBT l = liste(sac);
			if (j.isSneaking()) {
				for (int i = 0; i < l.size(); i++) {
					ItemStack g = lire(l.getCompound(i));
					while (!g.isEmpty()) {
						ItemStack part = g.split(g.getMaxStackSize());
						if (!j.inventory.addItemStackToInventory(part))
							j.dropItem(part, false);
					}
				}
				sac.getTag().put("graines", new ListNBT());
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "Sac vidé."), true);
			} else {
				int place = MAX - total(sac), rangees = 0;
				for (int i = 0; i < j.inventory.mainInventory.size() && place > 0; i++) {
					ItemStack g = j.inventory.mainInventory.get(i);
					if (!(g.getItem() instanceof GraineItem))
						continue;
					int n = Math.min(place, g.getCount());
					ItemStack part = g.split(n);
					ajouter(l, part);
					place -= n;
					rangees += n;
				}
				sac.getTag().put("graines", l);
				j.sendStatusMessage(new StringTextComponent(TextFormatting.GOLD + "" + rangees + " graine(s) rangée(s) - " + total(sac) + "/" + MAX), true);
			}
			return new ActionResult<>(ActionResultType.SUCCESS, sac);
		}

		/** Ajoute en regroupant avec une pile identique (meme graine, memes qualites). */
		static void ajouter(ListNBT l, ItemStack g) {
			for (int i = 0; i < l.size(); i++) {
				ItemStack x = lire(l.getCompound(i));
				if (ItemStack.areItemsEqual(x, g) && ItemStack.areItemStackTagsEqual(x, g)) {
					x.grow(g.getCount());
					CompoundNBT c = x.write(new CompoundNBT());
					c.putInt("Count", x.getCount()); // une pile du sac peut depasser 64
					l.set(i, c);
					return;
				}
			}
			CompoundNBT c = g.write(new CompoundNBT());
			c.putInt("Count", g.getCount());
			l.add(c);
		}

		static ItemStack lire(CompoundNBT c) {
			CompoundNBT d = c.copy();
			d.putByte("Count", (byte) 1);
			ItemStack s = ItemStack.read(d);
			s.setCount(Math.max(1, c.getInt("Count")));
			return s;
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			ItemStack sac = ctx.getItem();
			ListNBT l = liste(sac);
			if (l.isEmpty())
				return ActionResultType.PASS;
			if (w.isRemote)
				return ActionResultType.SUCCESS;
			BlockPos c = ctx.getPos();
			int semees = 0;
			for (BlockPos p : BlockPos.getAllInBoxMutable(c.add(-1, 0, -1), c.add(1, 0, 1))) {
				if (l.isEmpty())
					break;
				BlockPos q = p.toImmutable();
				ItemStack g = lire(l.getCompound(0));
				if (GraineItem.planter(w, q, Direction.UP, g)) {
					semees++;
					g.shrink(1);
					if (g.isEmpty())
						l.remove(0);
					else {
						CompoundNBT cc = g.write(new CompoundNBT());
						cc.putInt("Count", g.getCount());
						l.set(0, cc);
					}
				}
			}
			sac.getTag().put("graines", l);
			return semees > 0 ? ActionResultType.SUCCESS : ActionResultType.PASS;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			if (!s.hasTag()) {
				t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit en l'air : range tes graines"));
				return;
			}
			Map<String, Integer> n = new LinkedHashMap<>();
			ListNBT l = s.getTag().getList("graines", 10);
			for (int i = 0; i < l.size(); i++) {
				ItemStack g = lire(l.getCompound(i));
				n.merge(g.getDisplayName().getString(), g.getCount(), Integer::sum);
			}
			t.add(new StringTextComponent(TextFormatting.GOLD + "Graines : " + total(s) + "/" + MAX));
			for (Map.Entry<String, Integer> e : n.entrySet())
				t.add(new StringTextComponent(TextFormatting.GRAY + " " + e.getValue() + " x " + e.getKey()));
		}
	}

	/** Engrais : fait pousser d'un stade et ameliore une qualite (jusqu'a 6 ; au-dela, il faut croiser). */
	public static class Engrais extends Item {
		public static final int PLAFOND = 6;
		final int qualite; // 0 vigueur, 1 recolte, 2 resistance, 3 au hasard
		final String description;

		public Engrais(String nom, int qualite, String description, Item.Properties p) {
			super(p);
			this.qualite = qualite;
			this.description = description;
			setRegistryName(nom);
		}

		@Override
		public ActionResultType onItemUse(ItemUseContext ctx) {
			World w = ctx.getWorld();
			BlockPos pos = PlanteBlock.base(w, ctx.getPos());
			BlockState s = w.getBlockState(pos);
			if (s.getBlock() instanceof PlanteBlock) {
				if (w.isRemote)
					return ActionResultType.SUCCESS;
				net.minecraft.tileentity.TileEntity te = w.getTileEntity(pos);
				if (te instanceof PlanteTE) {
					Stats st = ((PlanteTE) te).stats;
					int q = qualite == 3 ? w.rand.nextInt(3) : qualite;
					int v = q == 0 ? st.vigueur : q == 1 ? st.recolte : st.resistance;
					if (v < PLAFOND)
						v++;
					((PlanteTE) te).stats = new Stats(q == 0 ? v : st.vigueur, q == 1 ? v : st.recolte, q == 2 ? v : st.resistance);
					te.markDirty();
				}
				if (((PlanteBlock) s.getBlock()).peutPousser(w, pos, s))
					w.setBlockState(pos, s.with(PlanteBlock.STADE, s.get(PlanteBlock.STADE) + 1), 2);
				((ServerWorld) w).spawnParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0);
				if (ctx.getPlayer() == null || !ctx.getPlayer().abilities.isCreativeMode)
					ctx.getItem().shrink(1);
				return ActionResultType.SUCCESS;
			}
			if (BoneMealItem.applyBonemeal(ctx.getItem(), w, pos)) {
				if (!w.isRemote)
					w.playEvent(2005, pos, 0);
				return ActionResultType.func_233537_a_(w.isRemote);
			}
			return ActionResultType.PASS;
		}

		@Override
		public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
			t.add(new StringTextComponent(TextFormatting.GREEN + description));
			t.add(new StringTextComponent(TextFormatting.GRAY + "Fait pousser d'un stade. Qualité max par engrais : " + PLAFOND));
		}
	}
}
