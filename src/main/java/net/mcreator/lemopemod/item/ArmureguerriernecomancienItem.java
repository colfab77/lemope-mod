
package net.mcreator.lemopemod.item;

import net.minecraftforge.registries.ObjectHolder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.util.ResourceLocation;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.ArmorItem;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.chevalier.client.ModeleArmurePiece;
import net.mcreator.lemopemod.Lemopemodv2ModElements;


@Lemopemodv2ModElements.ModElement.Tag
public class ArmureguerriernecomancienItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:armureguerriernecomancien_boots")
	public static final Item boots = null;

	public ArmureguerriernecomancienItem(Lemopemodv2ModElements instance) {
		super(instance, 291);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 140;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{6, 9, 11, 6}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 40;
			}

			@Override
			public net.minecraft.util.SoundEvent getSoundEvent() {
				return (net.minecraft.util.SoundEvent) ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(""));
			}

			@Override
			public Ingredient getRepairMaterial() {
				return Ingredient.EMPTY;
			}

			@OnlyIn(Dist.CLIENT)
			@Override
			public String getName() {
				return "armureguerriernecomancien";
			}

			@Override
			public float getToughness() {
				return 5f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.2f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				return ModeleArmurePiece.pour("armureguerriernecomancien", slot, living);
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/pieces/armureguerriernecomancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_helmet"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.CHEST, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				return ModeleArmurePiece.pour("armureguerriernecomancien", slot, living);
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/pieces/armureguerriernecomancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_chestplate"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.LEGS, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				return ModeleArmurePiece.pour("armureguerriernecomancien", slot, living);
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/pieces/armureguerriernecomancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_leggings"));
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.FEET, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				return ModeleArmurePiece.pour("armureguerriernecomancien", slot, living);
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/pieces/armureguerriernecomancien.png";
			}
		}.setRegistryName("armureguerriernecomancien_boots"));
	}
}
