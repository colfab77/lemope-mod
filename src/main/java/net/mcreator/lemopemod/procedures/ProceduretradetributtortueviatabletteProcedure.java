package net.mcreator.lemopemod.procedures;

import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.minecraft.entity.Entity;
import net.minecraft.world.IWorld;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.Slot;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.block.Blocks;

import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.block.IrisvioletteBlock;
import net.mcreator.lemopemod.block.IrisrougeBlock;
import net.mcreator.lemopemod.block.IrisroseBlock;
import net.mcreator.lemopemod.block.IrisorangeBlock;
import net.mcreator.lemopemod.block.IrisjauneBlock;
import net.mcreator.lemopemod.block.IrisbleuBlock;
import net.mcreator.lemopemod.block.IrisblancheBlock;
import net.mcreator.lemopemod.block.HibiscusrougeBlock;
import net.mcreator.lemopemod.block.HibiscusbleuBlock;
import net.mcreator.lemopemod.block.FleuredelotusBlock;
import net.mcreator.lemopemod.block.DentecielrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantvioletBlock;
import net.mcreator.lemopemod.block.AvalvivantrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantnoirBlock;
import net.mcreator.lemopemod.block.AvalvivantjauneBlock;
import net.mcreator.lemopemod.block.AvalvivantbleuBlock;
import net.mcreator.lemopemod.block.AvalvivantblancheBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.function.Supplier;
import java.util.Map;

public class ProceduretradetributtortueviatabletteProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		Object entity = dependencies.get("entity");
		if (entity instanceof Entity)
			ReputationTortue.offrir((Entity) entity);
	}
}
