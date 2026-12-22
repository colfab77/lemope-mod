package net.mcreator.lemopemod.noel;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Rarity;
import net.minecraft.loot.LootContext;
import net.minecraft.loot.LootParameterSets;
import net.minecraft.loot.LootTable;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.items.ItemHandlerHelper;

/** Cadeau de Noel : clic droit pour le deballer (contenu : loot_tables/noel). */
public class CadeauObjet extends Item {
	private final boolean grand;

	public CadeauObjet(String nom, boolean grand) {
		super(new Item.Properties().group(ClanNoel.onglet).maxStackSize(16).rarity(grand ? Rarity.EPIC : Rarity.UNCOMMON));
		this.grand = grand;
		setRegistryName(nom);
	}

	@Override
	public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> infos, ITooltipFlag flag) {
		infos.add(new StringTextComponent(TextFormatting.GRAY + "Clic droit pour le déballer."));
		if (stack.hasTag() && stack.getTag().getBoolean("Traineau"))
			infos.add(new StringTextComponent(TextFormatting.GOLD + "On entend tinter un grelot à l'intérieur..."));
	}

	@Override
	public ActionResult<ItemStack> onItemRightClick(World world, PlayerEntity joueur, Hand main) {
		ItemStack s = joueur.getHeldItem(main);
		if (!world.isRemote) {
			ServerWorld sw = (ServerWorld) world;
			boolean grelot = s.hasTag() && s.getTag().getBoolean("Traineau");
			s.shrink(1);
			LootTable t = sw.getServer().getLootTableManager()
					.getLootTableFromLocation(new ResourceLocation("lemopemodv2", grand ? "noel/grand_cadeau" : "noel/cadeau"));
			for (ItemStack butin : t.generate(new LootContext.Builder(sw).withRandom(sw.rand).build(LootParameterSets.EMPTY)))
				ItemHandlerHelper.giveItemToPlayer(joueur, butin);
			if (grelot)
				ItemHandlerHelper.giveItemToPlayer(joueur, new ItemStack(ClanNoel.grelot));
			sw.spawnParticle(ParticleTypes.FIREWORK, joueur.getPosX(), joueur.getPosYHeight(0.7), joueur.getPosZ(), grand ? 50 : 20, 0.4, 0.4, 0.4, 0.08);
			world.playSound(null, joueur.getPosition(), SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.6F, grand ? 0.9F : 1.5F);
		}
		return ActionResult.resultSuccess(s);
	}
}
