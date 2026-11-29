package net.mcreator.lemopemod;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Rarity;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Item;

/** Disques de musique pour ecouter les musiques des boss dans un juke-box. */
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class LemopeDisques {
	private static final String[] MORCEAUX = {"boss_empereur", "boss_reine", "boss_bete", "boss_mage"};

	@SubscribeEvent
	public static void registerItems(RegistryEvent.Register<Item> event) {
		int signal = 11;
		for (String nom : MORCEAUX) {
			final ResourceLocation son = new ResourceLocation("lemopemodv2", nom);
			Item disque = new MusicDiscItem(signal++, () -> ForgeRegistries.SOUND_EVENTS.getValue(son),
					new Item.Properties().group(net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup.tab).maxStackSize(1).rarity(Rarity.RARE));
			event.getRegistry().register(disque.setRegistryName("lemopemodv2", "disque_" + nom));
		}
	}
}
