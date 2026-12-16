package net.mcreator.lemopemod.familier;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.CreaturesItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/** L'orbe des liens, vide ou habitee par un familier. La capture se fait dans {@link Familiers} (avant les autres clics). */
public class OrbeDesLiens extends Item {
	static final String TAG = "Familier";
	private final boolean pleine;

	public OrbeDesLiens(String nom, boolean pleine) {
		super(new Item.Properties().group(CreaturesItemGroup.tab).maxStackSize(pleine ? 1 : 16).rarity(pleine ? Rarity.RARE : Rarity.UNCOMMON));
		this.pleine = pleine;
		setRegistryName(nom);
	}

	@Override
	public ITextComponent getDisplayName(ItemStack stack) {
		CompoundNBT f = stack.getChildTag(TAG);
		if (this.pleine && f != null)
			return new StringTextComponent("Orbe des liens : " + f.getString("Nom"));
		return super.getDisplayName(stack);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		CompoundNBT f = stack.getChildTag(TAG);
		if (this.pleine && f != null) {
			tooltip.add(new StringTextComponent(TextFormatting.AQUA + "Abrite : " + TextFormatting.WHITE + f.getString("Nom")));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Vie : " + Math.round(f.getFloat("Vie")) + " / " + Math.round(f.getFloat("VieMax"))));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur un bloc pour le faire sortir, dans n'importe quelle dimension."));
		} else {
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur un de tes familiers ou une de tes montures : il entre dans l'orbe."));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Emporte-le ainsi à travers les portails."));
		}
	}

	@Override
	public boolean hasEffect(ItemStack stack) {
		return this.pleine;
	}

	// Une orbe habitee ne disparait pas au sol et ne brule pas : on ne perd pas son familier.
	@Override
	public int getEntityLifespan(ItemStack stack, World world) {
		return this.pleine ? Integer.MAX_VALUE : super.getEntityLifespan(stack, world);
	}

	@Override
	public boolean onEntityItemUpdate(ItemStack stack, ItemEntity e) {
		if (this.pleine && !e.isInvulnerable())
			e.setInvulnerable(true);
		return false;
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		if (!this.pleine)
			return ActionResultType.PASS;
		if (ctx.getWorld().isRemote)
			return ActionResultType.SUCCESS;
		BlockPos p = ctx.getPos().offset(ctx.getFace());
		return liberer(ctx.getWorld(), ctx.getPlayer(), ctx.getHand(), ctx.getItem(), p.getX() + 0.5, p.getY(), p.getZ() + 0.5)
				? ActionResultType.CONSUME
				: ActionResultType.FAIL;
	}

	/** En l'air (en vol, sur l'eau) : il sort a deux pas devant soi. */
	@Override
	public ActionResult<ItemStack> onItemRightClick(World w, PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (!this.pleine)
			return ActionResult.resultPass(s);
		if (w.isRemote)
			return ActionResult.resultSuccess(s);
		Vector3d v = joueur.getLookVec();
		double l = Math.max(0.01, Math.sqrt(v.x * v.x + v.z * v.z));
		boolean ok = liberer(w, joueur, main, s, joueur.getPosX() + v.x / l * 2, joueur.getPosY(), joueur.getPosZ() + v.z / l * 2);
		return ok ? ActionResult.resultConsume(joueur.getHeldItem(main)) : ActionResult.resultFail(s);
	}

	private static boolean liberer(World w, @Nullable PlayerEntity joueur, Hand main, ItemStack s, double x, double y, double z) {
		CompoundNBT f = s.getChildTag(TAG);
		if (f == null || !f.contains("Entite"))
			return false;
		CompoundNBT donnees = f.getCompound("Entite").copy();
		Entity e = EntityType.loadEntityAndExecute(donnees, w, en -> {
			en.setLocationAndAngles(x, y, z, en.rotationYaw, en.rotationPitch);
			return en;
		});
		if (e == null) {
			if (joueur != null)
				Familiers.dire(joueur, TextFormatting.RED + "Ce familier n'existe plus dans le mod : il ne peut pas sortir.");
			return false;
		}
		e.setMotion(Vector3d.ZERO);
		e.fallDistance = 0;
		// meme familier deja present (orbe copiee en creatif) : il lui faut un autre identifiant
		if (w instanceof ServerWorld && ((ServerWorld) w).getEntityByUuid(e.getUniqueID()) != null)
			e.setUniqueId(MathHelper.getRandomUUID(w.rand));
		if (!w.addEntity(e))
			return false;
		if (w instanceof ServerWorld)
			((ServerWorld) w).spawnParticle(ParticleTypes.PORTAL, e.getPosX(), e.getPosY() + e.getHeight() / 2, e.getPosZ(), 60, e.getWidth() / 2,
					e.getHeight() / 2, e.getWidth() / 2, 0.3);
		w.playSound(null, e.getPosition(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 1F, 0.9F);
		ItemStack vide = new ItemStack(Familiers.orbe);
		if (joueur != null) {
			joueur.setHeldItem(main, vide);
			Familiers.dire(joueur, TextFormatting.AQUA + f.getString("Nom") + " sort de l'orbe.");
		} else {
			s.shrink(1);
		}
		return true;
	}
}
