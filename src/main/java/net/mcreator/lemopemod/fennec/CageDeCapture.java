package net.mcreator.lemopemod.fennec;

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
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.client.util.ITooltipFlag;

import net.mcreator.lemopemod.itemgroup.ClanFennecsItemGroup;

import javax.annotation.Nullable;

import java.util.List;

/**
 * La cage de capture des fennecs : sur un monstre affaibli (un tiers de sa vie ou moins), clic droit = il entre vivant
 * dans la cage. Clic droit sur un bloc avec la cage pleine = il ressort. Le marchand fennec achete les cages pleines.
 */
public class CageDeCapture extends Item {
	private final boolean pleine;

	public CageDeCapture(String nom, boolean pleine) {
		super(new Item.Properties().group(ClanFennecsItemGroup.tab).maxStackSize(pleine ? 1 : 16).rarity(pleine ? Rarity.UNCOMMON : Rarity.COMMON));
		this.pleine = pleine;
		setRegistryName(nom);
	}

	/** Prix en emeraudes d'une bete capturee : selon sa vie maximale. */
	public static int valeur(ItemStack s) {
		CompoundNBT t = s.getChildTag("Bete");
		float vie = t == null ? 10 : t.getFloat("VieMax");
		return Math.max(2, Math.min(32, Math.round(vie / 6F)));
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip, ITooltipFlag flag) {
		CompoundNBT t = stack.getChildTag("Bete");
		if (this.pleine && t != null) {
			tooltip.add(new StringTextComponent(TextFormatting.GOLD + "Prisonnier : " + TextFormatting.WHITE + t.getString("Nom")));
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit sur un bloc pour le libérer. Le marchand fennec en donne " + valeur(stack)
					+ " émeraudes."));
		} else {
			tooltip.add(new StringTextComponent(TextFormatting.GRAY + "Affaiblis un monstre (un tiers de sa vie), puis clic droit dessus pour le capturer vivant."));
		}
	}

	@Override
	public boolean hasEffect(ItemStack stack) {
		return this.pleine;
	}

	@Override
	public ActionResultType itemInteractionForEntity(ItemStack stack, PlayerEntity joueur, LivingEntity cible, Hand main) {
		if (this.pleine || !(cible instanceof MobEntity) || !cible.isAlive())
			return ActionResultType.PASS;
		if (joueur.world.isRemote)
			return ActionResultType.SUCCESS;
		if (!cible.isNonBoss() || cible.isBeingRidden() || cible.isPassenger()) {
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.RED + "Cette créature ne tient pas dans une cage."), true);
			return ActionResultType.CONSUME;
		}
		if (cible.getHealth() > cible.getMaxHealth() / 3F) {
			joueur.sendStatusMessage(new StringTextComponent(TextFormatting.YELLOW + "Elle se débat trop : affaiblis-la d'abord (un tiers de sa vie)."), true);
			return ActionResultType.CONSUME;
		}
		CompoundNBT donnees = new CompoundNBT();
		if (!cible.writeUnlessRemoved(donnees))
			return ActionResultType.PASS;
		donnees.remove("UUID");
		ItemStack prise = new ItemStack(FennecsClan.cagePleine);
		CompoundNBT bete = prise.getOrCreateChildTag("Bete");
		bete.put("Entite", donnees);
		bete.putString("Nom", cible.getDisplayName().getString());
		bete.putFloat("VieMax", cible.getMaxHealth());
		ServerWorld sw = (ServerWorld) joueur.world;
		sw.spawnParticle(ParticleTypes.CLOUD, cible.getPosX(), cible.getPosY() + cible.getHeight() / 2, cible.getPosZ(), 20, 0.4, 0.4, 0.4, 0.02);
		joueur.world.playSound(null, cible.getPosition(), SoundEvents.BLOCK_CHAIN_PLACE, SoundCategory.PLAYERS, 1F, 0.8F);
		cible.remove();
		if (!joueur.abilities.isCreativeMode)
			stack.shrink(1);
		if (!joueur.inventory.addItemStackToInventory(prise))
			joueur.dropItem(prise, false);
		joueur.sendStatusMessage(new StringTextComponent(TextFormatting.GREEN + "Capturé vivant : " + bete.getString("Nom")), true);
		return ActionResultType.CONSUME;
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		if (!this.pleine)
			return ActionResultType.PASS;
		World w = ctx.getWorld();
		PlayerEntity joueur = ctx.getPlayer();
		if (w.isRemote)
			return ActionResultType.SUCCESS;
		CompoundNBT bete = ctx.getItem().getChildTag("Bete");
		if (bete == null)
			return ActionResultType.FAIL;
		BlockPos p = ctx.getPos().offset(ctx.getFace());
		Entity e = EntityType.loadEntityAndExecute(bete.getCompound("Entite"), w, en -> {
			en.setLocationAndAngles(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, en.rotationYaw, en.rotationPitch);
			return en;
		});
		// une monture achetee au marchand (ou prise soi-meme) est a toi : elle n'est plus une bete du clan
		if (joueur != null && e instanceof net.mcreator.lemopemod.rat.MontureTribu && ((net.mcreator.lemopemod.rat.MontureTribu) e).sauvage())
			((net.mcreator.lemopemod.rat.MontureTribu) e).apprivoiser(joueur);
		if (e == null || !w.addEntity(e))
			return ActionResultType.FAIL;
		w.playSound(null, p, SoundEvents.BLOCK_CHAIN_BREAK, SoundCategory.PLAYERS, 1F, 1F);
		ctx.getItem().shrink(1);
		if (joueur != null && !joueur.abilities.isCreativeMode)
			joueur.inventory.placeItemBackInInventory(w, new ItemStack(FennecsClan.cage));
		return ActionResultType.CONSUME;
	}
}
