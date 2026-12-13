package net.mcreator.lemopemod.itemgroup;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;

import net.mcreator.lemopemod.Lemopemodv2ModElements;

/** Onglet creatif "Créatures" : les oeufs d'apparition des créatures des biomes, élémentaires et compagnons, et leurs nids. */
@Lemopemodv2ModElements.ModElement.Tag
public class CreaturesItemGroup extends Lemopemodv2ModElements.ModElement {
	public CreaturesItemGroup(Lemopemodv2ModElements instance) {
		super(instance, 938);
	}

	@Override
	public void initElements() {
		tab = new ItemGroup("tabcreatures") {
			@OnlyIn(Dist.CLIENT)
			@Override
			public ItemStack createIcon() {
				Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation("lemopemodv2", "pinguin_spawn_egg"));
				return new ItemStack(i != null && i != Items.AIR ? i : Items.EGG);
			}
		};
	}

	public static ItemGroup tab;
}
