package net.mcreator.lemopemod.compagnon;

import net.minecraft.world.World;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.ActionResult;
import net.minecraft.item.Rarity;
import net.minecraft.item.ItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.LivingEntity;

import net.mcreator.lemopemod.itemgroup.PierresMagiquesItemGroup;

import java.util.List;

/**
 * Collier Ligavox : le systeme de communication invente par Aetheria. Il donne des ordres a tous tes compagnons.
 * - clic droit : menu des ordres (metiers, initiative, sac, tenue...) du compagnon le plus proche ;
 * - clic droit sur un de tes compagnons : son menu ;
 * - clic droit sur une creature : tes compagnons l'attaquent ;
 * - accroupi + clic droit sur un bloc : ils y vont et tiennent la position.
 */
public class Ligavox extends Item {
	private static Ligavox instance;

	public Ligavox() {
		super(new Item.Properties().group(PierresMagiquesItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
		instance = this;
	}

	public static Item objet() {
		return instance;
	}

	static List<Compagnon> mesCompagnons(PlayerEntity p) {
		return p.world.getEntitiesWithinAABB(Compagnon.class, p.getBoundingBox().grow(128, 64, 128), c -> c.isAlive() && c.isTamed() && c.isOwner(p));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity p, Hand main) {
		if (!world.isRemote)
			CompagnonModule.ouvrirMenu((ServerPlayerEntity) p, -1);
		return ActionResult.resultSuccess(p.getHeldItem(main));
	}

	@Override
	public ActionResultType onItemUse(ItemUseContext ctx) {
		PlayerEntity p = ctx.getPlayer();
		if (p == null || !p.isSecondaryUseActive())
			return ActionResultType.PASS;
		if (!ctx.getWorld().isRemote) {
			BlockPos lieu = ctx.getPos().offset(ctx.getFace());
			List<Compagnon> l = mesCompagnons(p);
			for (Compagnon c : l)
				c.commander((ServerPlayerEntity) p, Compagnon.ALLER, 0, lieu);
			if (l.isEmpty())
				p.sendStatusMessage(new StringTextComponent(TextFormatting.GRAY + "Le Ligavox grésille : aucun compagnon ne répond."), true);
		}
		return ActionResultType.func_233537_a_(ctx.getWorld().isRemote);
	}

	@Override
	public ActionResultType itemInteractionForEntity(ItemStack st, PlayerEntity p, LivingEntity cible, Hand main) {
		if (p.world.isRemote)
			return ActionResultType.SUCCESS;
		if (cible instanceof Compagnon && ((Compagnon) cible).isTamed() && ((Compagnon) cible).isOwner(p)) {
			CompagnonModule.ouvrirMenu((ServerPlayerEntity) p, cible.getEntityId());
			return ActionResultType.SUCCESS;
		}
		List<Compagnon> l = mesCompagnons(p);
		for (Compagnon c : l)
			c.commander((ServerPlayerEntity) p, Compagnon.ATTAQUER, cible.getEntityId(), null);
		return ActionResultType.SUCCESS;
	}

	@Override
	public void addInformation(ItemStack st, World w, List<ITextComponent> l, ITooltipFlag f) {
		l.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit : ordres de tes compagnons"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Sur une créature : l'attaquer"));
		l.add(new StringTextComponent(TextFormatting.GRAY + "Accroupi sur un bloc : y aller et tenir"));
	}
}
