package net.mcreator.lemopemod.block;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.item.Item;
import net.minecraft.item.BlockItem;
import net.minecraft.client.renderer.RenderTypeLookup;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.block.SoundType;
import net.minecraft.block.Block;

import net.mcreator.lemopemod.itemgroup.MajbiomeItemGroup;
import net.mcreator.lemopemod.aliments.BlocAliment;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Plat qui se mange en 4 parts (voir BlocAliment). */
@Lemopemodv2ModElements.ModElement.Tag
public class PainAuChocoBlock extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:pain_au_choco")
	public static final Block block = null;

	public PainAuChocoBlock(Lemopemodv2ModElements instance) {
		super(instance, 985);
	}

	@Override
	public void initElements() {
		elements.blocks.add(() -> new CustomBlock());
		elements.items.add(() -> new BlockItem(block, new Item.Properties().group(net.mcreator.lemopemod.agriculture.Agriculture.tab).maxStackSize(16))
				.setRegistryName(block.getRegistryName()));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void clientLoad(FMLClientSetupEvent event) {
		RenderTypeLookup.setRenderLayer(block, RenderType.getCutout());
	}

	public static class CustomBlock extends BlocAliment {
		public CustomBlock() {
			super("pain_au_choco", SoundType.SWEET_BERRY_BUSH, 2, 0.5f, false, 1, 1, 15, 4, 15);
		}
	}
}
