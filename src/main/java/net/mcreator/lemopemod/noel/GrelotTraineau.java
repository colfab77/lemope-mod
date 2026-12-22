package net.mcreator.lemopemod.noel;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.Rarity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

/** Le grelot du traineau : clic droit au sol pour appeler le traineau et ses deux rennes. */
public class GrelotTraineau extends Item {
	public GrelotTraineau() {
		super(new Item.Properties().group(ClanNoel.onglet).maxStackSize(1).rarity(Rarity.EPIC));
		setRegistryName("grelot_traineau");
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> infos, ITooltipFlag flag) {
		infos.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit au sol : appelle le traîneau (2 places)."));
		infos.add(new StringTextComponent(TextFormatting.GRAY + "Espace : s'envoler et monter. Ctrl : descendre."));
		infos.add(new StringTextComponent(TextFormatting.GRAY + "Un coup (à pied) : il redevient un grelot."));
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		if (ctx.getPlayer() == null)
			return ActionResultType.PASS;
		if (!w.isRemote) {
			BlockPos p = ctx.getPos().offset(ctx.getFace());
			Traineau t = ClanNoel.traineau.create(w);
			if (t == null)
				return ActionResultType.PASS;
			float yaw = ctx.getPlayer().rotationYaw;
			t.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0F);
			t.renderYawOffset = yaw;
			t.rotationYawHead = yaw;
			if (!w.hasNoCollisions(t, t.getBoundingBox())) {
				ctx.getPlayer().sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Pas assez de place pour le traîneau."), true);
				return ActionResultType.FAIL;
			}
			t.enablePersistence();
			w.addEntity(t);
			w.playSound(null, p, SoundEvents.BLOCK_BELL_USE, SoundCategory.NEUTRAL, 1F, 1.6F);
			((ServerWorld) w).spawnParticle(ParticleTypes.ITEM_SNOWBALL, t.getPosX(), t.getPosY() + 1, t.getPosZ(), 60, 1.5, 0.8, 1.5, 0.1);
			if (!ctx.getPlayer().abilities.isCreativeMode)
				ctx.getItem().shrink(1);
		}
		return ActionResultType.func_233537_a_(w.isRemote);
	}
}
