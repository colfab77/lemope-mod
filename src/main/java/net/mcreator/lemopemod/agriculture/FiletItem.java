package net.mcreator.lemopemod.agriculture;

import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.BlockState;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Filet a insectes : clic droit sur des fleurs (ou des feuilles, ou la flore du Nether) pour attraper l'insecte de la region.
 * Marche aussi sur les abeilles de Minecraft. L'espece depend du biome, de l'heure et de la plante.
 */
public class FiletItem extends Item {
	public FiletItem(Item.Properties p) {
		super(p.maxStackSize(1).maxDamage(200));
		setRegistryName("filet_insectes");
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		World w = ctx.getWorld();
		BlockPos p = ctx.getPos();
		PlayerEntity j = ctx.getPlayer();
		BlockState s = w.getBlockState(p);
		Fleurs.Famille f = Fleurs.famille(s);
		if (f == null || j == null)
			return ActionResultType.PASS;
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		ctx.getItem().damageItem(1, j, e -> e.sendBreakAnimation(ctx.getHand()));
		w.playSound(null, p, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.PLAYERS, 0.5f, 1.6f);
		if (j.getCooldownTracker().hasCooldown(this))
			return ActionResultType.SUCCESS;
		j.getCooldownTracker().setCooldown(this, 10);
		if (w.isRaining() && w.isRainingAt(p.up())) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Il pleut : les insectes sont à l'abri."), true);
			return ActionResultType.SUCCESS;
		}
		Insecte e = Insecte.sauvage(w, p, f, w.rand);
		if (e == null || w.rand.nextFloat() > 0.3f) {
			j.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + (e == null ? "Aucun insecte ne vit ici à cette heure." : "Raté ! Réessaie.")), true);
			return ActionResultType.SUCCESS;
		}
		donner(j, e, w.rand.nextFloat() < 0.35f);
		((ServerWorld) w).spawnParticle(ParticleTypes.FALLING_NECTAR, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0);
		return ActionResultType.SUCCESS;
	}

	@Override
	public ActionResultType itemInteractionForEntity(ItemStack s, PlayerEntity j, LivingEntity cible, Hand main) {
		if (!(cible instanceof BeeEntity))
			return ActionResultType.PASS;
		if (j.world.isRemote)
			return ActionResultType.SUCCESS;
		Insecte e = Insecte.sauvage(j.world, cible.getPosition(), Fleurs.Famille.COMMUNE, j.world.rand);
		if (e == null || e.type != Insecte.Type.ABEILLE)
			e = Insecte.PRES;
		donner(j, e, j.world.rand.nextFloat() < 0.4f);
		cible.remove();
		s.damageItem(1, j, x -> x.sendBreakAnimation(main));
		return ActionResultType.SUCCESS;
	}

	private static void donner(PlayerEntity j, Insecte e, boolean reine) {
		ItemStack it = InsecteItem.creer(reine ? Apiculture.reine : Apiculture.male, e);
		if (!j.inventory.addItemStackToInventory(it))
			j.dropItem(it, false);
		j.world.playSound(null, j.getPosition(), SoundEvents.ENTITY_BEE_POLLINATE, SoundCategory.PLAYERS, 1f, 1.2f);
		j.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Attrapé : " + (reine ? e.type.femelle : e.type.male) + " · " + e.nom), true);
		Herbier.decouvreInsecte(j, e);
	}

	@Override
	public void addInformation(ItemStack s, @Nullable World w, List<ITextComponent> t, ITooltipFlag f) {
		t.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur des fleurs, des feuilles ou une abeille."));
		t.add(new StringTextComponent(TextFormatting.DARK_GRAY + "L'insecte dépend de la région et de l'heure."));
	}
}
