package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.ActionResultType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

/** Le pollen des ruches : sur une plante a qualites, il peut faire gagner un point (de plus en plus dur pres de 10). */
public class PollenItem extends Item {
	public PollenItem(Item.Properties p) {
		super(p);
		setRegistryName("pollen_ruche");
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext c) {
		World w = c.getWorld();
		BlockPos p = PlanteBlock.base(w, c.getPos());
		BlockState s = w.getBlockState(p);
		TileEntity te = w.getTileEntity(p);
		if (!(s.getBlock() instanceof PlanteBlock) || !(te instanceof PlanteTE))
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		PlayerEntity j = c.getPlayer();
		Stats st = ((PlanteTE) te).stats;
		int[] v = {st.vigueur, st.recolte, st.resistance};
		String[] noms = {"Vigueur", "Récolte", "Résistance"};
		List<Integer> possibles = new ArrayList<>();
		for (int i = 0; i < 3; i++)
			if (v[i] < Stats.MAX)
				possibles.add(i);
		if (possibles.isEmpty()) {
			dire(j, TextFormatting.GOLD + "Cette plante est déjà parfaite.");
			return ActionResultType.CONSUME;
		}
		Random r = w.rand;
		int q = possibles.get(r.nextInt(possibles.size()));
		boolean ok = r.nextFloat() < (Stats.MAX - v[q]) / 9f;
		if (ok) {
			v[q]++;
			((PlanteTE) te).stats = new Stats(v[0], v[1], v[2]);
			te.markDirty();
			dire(j, TextFormatting.GREEN + noms[q] + " : " + v[q] + " / " + Stats.MAX);
		} else
			dire(j, TextFormatting.GRAY + "Le pollen n'a pas pris cette fois.");
		((ServerWorld) w).spawnParticle(ok ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 8, 0.3,
				0.3, 0.3, 0.01);
		w.playSound(null, p, SoundEvents.ITEM_CROP_PLANT, SoundCategory.BLOCKS, 1f, ok ? 1.5f : 0.7f);
		if (j == null || !j.abilities.isCreativeMode)
			c.getItem().shrink(1);
		return ActionResultType.CONSUME;
	}

	private static void dire(@Nullable PlayerEntity j, String texte) {
		if (j != null)
			j.sendStatusMessage(new StringTextComponent(texte), true);
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GOLD + "Améliore une qualité de la plante (clic droit)"));
		t.add(new StringTextComponent(TextFormatting.GRAY + "Plus la qualité est haute, plus c'est difficile."));
	}
}
