package net.mcreator.lemopemod.procedures;

import net.mcreator.lemopemod.tortue.ReputationTortue;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import net.minecraft.world.World;
import net.minecraft.world.IWorld;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.PacketBuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.inventory.container.INamedContainerProvider;
import net.minecraft.inventory.container.Container;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.Entity;

import net.mcreator.lemopemod.item.TigedorfruitItem;
import net.mcreator.lemopemod.item.SoupeortieItem;
import net.mcreator.lemopemod.item.SaladeseedItem;
import net.mcreator.lemopemod.item.RacinedetigedorItem;
import net.mcreator.lemopemod.item.PiecetortueItem;
import net.mcreator.lemopemod.item.PiecedelareinetortueItem;
import net.mcreator.lemopemod.item.MenthegraineItem;
import net.mcreator.lemopemod.item.MandragoreseedItem;
import net.mcreator.lemopemod.item.LivrenecromancienfermiersquelettiqueItem;
import net.mcreator.lemopemod.item.GingembreItem;
import net.mcreator.lemopemod.item.AmulettemananecromancienItem;
import net.mcreator.lemopemod.gui.GUItribuetortuetablediplomatique3Gui;
import net.mcreator.lemopemod.block.Statuewarriortortue2Block;
import net.mcreator.lemopemod.block.Statuewarriortortue1Block;
import net.mcreator.lemopemod.block.AvalvivantvioletBlock;
import net.mcreator.lemopemod.block.AvalvivantrougeBlock;
import net.mcreator.lemopemod.block.AvalvivantnoirBlock;
import net.mcreator.lemopemod.block.AvalvivantjauneBlock;
import net.mcreator.lemopemod.block.AvalvivantbleuBlock;
import net.mcreator.lemopemod.Lemopemodv2ModVariables;
import net.mcreator.lemopemod.Lemopemodv2Mod;

import java.util.stream.Stream;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.AbstractMap;

import io.netty.buffer.Unpooled;

public class ProcedureniveautributtoetueProcedure {

	public static void executeProcedure(Map<String, Object> dependencies) {
		Object entity = dependencies.get("entity");
		if (entity instanceof Entity)
			ReputationTortue.afficherRang((Entity) entity);
	}
}
