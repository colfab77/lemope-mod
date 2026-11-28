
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
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.entity.model.BipedModel;

import net.mcreator.lemopemod.itemgroup.SquelettetabsItemGroup;
import net.mcreator.lemopemod.Lemopemodv2ModElements;

import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.mojang.blaze3d.matrix.MatrixStack;

@Lemopemodv2ModElements.ModElement.Tag
public class TetedragonsquellettecasqueItem extends Lemopemodv2ModElements.ModElement {
	@ObjectHolder("lemopemodv2:tetedragonsquellettecasque_helmet")
	public static final Item helmet = null;
	@ObjectHolder("lemopemodv2:tetedragonsquellettecasque_chestplate")
	public static final Item body = null;
	@ObjectHolder("lemopemodv2:tetedragonsquellettecasque_leggings")
	public static final Item legs = null;
	@ObjectHolder("lemopemodv2:tetedragonsquellettecasque_boots")
	public static final Item boots = null;

	public TetedragonsquellettecasqueItem(Lemopemodv2ModElements instance) {
		super(instance, 295);
	}

	@Override
	public void initElements() {
		IArmorMaterial armormaterial = new IArmorMaterial() {
			@Override
			public int getDurability(EquipmentSlotType slot) {
				return new int[]{13, 15, 16, 11}[slot.getIndex()] * 30;
			}

			@Override
			public int getDamageReductionAmount(EquipmentSlotType slot) {
				return new int[]{2, 5, 6, 3}[slot.getIndex()];
			}

			@Override
			public int getEnchantability() {
				return 9;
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
				return "tetedragonsquellettecasque";
			}

			@Override
			public float getToughness() {
				return 3f;
			}

			@Override
			public float getKnockbackResistance() {
				return 0.3f;
			}
		};
		elements.items.add(() -> new ArmorItem(armormaterial, EquipmentSlotType.HEAD, new Item.Properties().group(SquelettetabsItemGroup.tab)) {
			@Override
			@OnlyIn(Dist.CLIENT)
			public BipedModel getArmorModel(LivingEntity living, ItemStack stack, EquipmentSlotType slot, BipedModel defaultModel) {
				BipedModel armorModel = new BipedModel(1);
				armorModel.bipedHead = new Modeltete_dragon_sqelette_casque().head3;
				armorModel.isSneak = living.isSneaking();
				armorModel.isSitting = defaultModel.isSitting;
				armorModel.isChild = living.isChild();
				return armorModel;
			}

			@Override
			public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
				return "lemopemodv2:textures/entities/tete_dragon_squellette_casque.png";
			}
		}.setRegistryName("tetedragonsquellettecasque_helmet"));
	}

	// Made with Blockbench 4.7.4
	// Exported for Minecraft version 1.15 - 1.16 with MCP mappings
	// Paste this class into your mod and generate all required imports
	public static class Modeltete_dragon_sqelette_casque extends EntityModel<Entity> {
		private final ModelRenderer head3;
		private final ModelRenderer cube_r9;
		private final ModelRenderer cube_r9_r1;
		private final ModelRenderer cube_r10;
		private final ModelRenderer cube_r11;
		private final ModelRenderer cube_r11_r1;
		private final ModelRenderer vraistete;
		private final ModelRenderer cube_r12;
		private final ModelRenderer cube_r13;
		private final ModelRenderer cube_r14;
		private final ModelRenderer cube_r14_r1;
		private final ModelRenderer cube_r15;
		private final ModelRenderer cube_r15_r1;
		private final ModelRenderer machinf;
		private final ModelRenderer cube_r16;
		private final ModelRenderer cube_r17;
		private final ModelRenderer cube_r17_r1;

		public Modeltete_dragon_sqelette_casque() {
			textureWidth = 128;
			textureHeight = 128;
			head3 = new ModelRenderer(this);
			head3.setRotationPoint(0.0F, 0.0F, 0.0F);
			cube_r9 = new ModelRenderer(this);
			cube_r9.setRotationPoint(-2.0F, -6.3526F, -50.5295F);
			head3.addChild(cube_r9);
			cube_r9_r1 = new ModelRenderer(this);
			cube_r9_r1.setRotationPoint(1.4F, 10.4526F, 44.7295F);
			cube_r9.addChild(cube_r9_r1);
			setRotationAngle(cube_r9_r1, 0.0F, 0.3927F, 0.0F);
			cube_r9_r1.setTextureOffset(32, 53).addBox(-0.2507F, -12.6F, 7.318F, 2.8F, 8.4F, 12.6F, 0.0F, false);
			cube_r10 = new ModelRenderer(this);
			cube_r10.setRotationPoint(5.0F, 21.6474F, -64.5295F);
			head3.addChild(cube_r10);
			cube_r11 = new ModelRenderer(this);
			cube_r11.setRotationPoint(12.0F, -6.3526F, -50.5295F);
			head3.addChild(cube_r11);
			cube_r11_r1 = new ModelRenderer(this);
			cube_r11_r1.setRotationPoint(-12.6F, 10.4526F, 44.7295F);
			cube_r11.addChild(cube_r11_r1);
			setRotationAngle(cube_r11_r1, 0.0F, -0.3927F, 0.0F);
			cube_r11_r1.setTextureOffset(0, 47).addBox(-2.5493F, -12.6F, 7.5233F, 2.8F, 8.4F, 12.6F, 0.0F, false);
			vraistete = new ModelRenderer(this);
			vraistete.setRotationPoint(5.0F, -4.9526F, -54.7295F);
			head3.addChild(vraistete);
			cube_r12 = new ModelRenderer(this);
			cube_r12.setRotationPoint(0.0F, 0.0F, 0.0F);
			vraistete.addChild(cube_r12);
			cube_r12.setTextureOffset(4, 1).addBox(-9.8F, 1.2966F, 37.7295F, 0.0F, 1.4F, 1.4F, 0.0F, false);
			cube_r12.setTextureOffset(4, 0).addBox(-9.8F, 1.2966F, 37.7295F, 0.0F, 1.4F, 1.4F, 0.0F, false);
			cube_r12.setTextureOffset(0, 0).addBox(-11.2F, -4.3034F, 37.7295F, 11.2F, 5.6F, 23.8F, 0.0F, false);
			cube_r12.setTextureOffset(46, 0).addBox(-11.2F, 1.2966F, 44.2316F, 11.2F, 2.8F, 9.8F, 0.0F, false);
			cube_r12.setTextureOffset(46, 13).addBox(-8.4F, -7.1034F, 37.7295F, 5.6F, 2.8F, 2.8F, 0.0F, false);
			cube_r13 = new ModelRenderer(this);
			cube_r13.setRotationPoint(-2.8F, 5.6F, -16.8F);
			vraistete.addChild(cube_r13);
			cube_r14 = new ModelRenderer(this);
			cube_r14.setRotationPoint(0.0F, -8.4F, -5.6F);
			vraistete.addChild(cube_r14);
			cube_r14_r1 = new ModelRenderer(this);
			cube_r14_r1.setRotationPoint(-5.6F, 17.4526F, 54.5295F);
			cube_r14.addChild(cube_r14_r1);
			setRotationAngle(cube_r14_r1, 0.3927F, 0.0F, 0.0F);
			cube_r14_r1.setTextureOffset(0, 0).addBox(1.4F, -14.0F, 12.6F, 2.8F, 2.8F, 8.4F, 0.0F, false);
			cube_r14_r1.setTextureOffset(0, 11).addBox(-4.2F, -14.0F, 12.6F, 2.8F, 2.8F, 8.4F, 0.0F, false);
			cube_r15 = new ModelRenderer(this);
			cube_r15.setRotationPoint(0.0F, 0.0F, 0.0F);
			vraistete.addChild(cube_r15);
			cube_r15_r1 = new ModelRenderer(this);
			cube_r15_r1.setRotationPoint(-5.6F, 9.0526F, 48.9295F);
			cube_r15.addChild(cube_r15_r1);
			setRotationAngle(cube_r15_r1, 0.3927F, 0.0F, 0.0F);
			cube_r15_r1.setTextureOffset(37, 34).addBox(-4.2F, -14.2131F, 0.7F, 8.4F, 5.6F, 12.6F, 0.0F, false);
			machinf = new ModelRenderer(this);
			machinf.setRotationPoint(0.0F, 1.4F, -4.2F);
			vraistete.addChild(machinf);
			cube_r16 = new ModelRenderer(this);
			cube_r16.setRotationPoint(5.6F, 4.2F, -12.6F);
			machinf.addChild(cube_r16);
			cube_r16.setTextureOffset(0, 3).addBox(-7.0F, -5.6474F, 54.5295F, 0.0F, 2.8F, 1.4F, 0.0F, false);
			cube_r16.setTextureOffset(2, 0).addBox(-7.0F, -2.1474F, 55.2295F, 0.0F, 2.8F, 1.4F, 0.0F, false);
			cube_r16.setTextureOffset(0, 0).addBox(-15.4F, -2.1474F, 55.2295F, 0.0F, 2.8F, 1.4F, 0.0F, false);
			cube_r17 = new ModelRenderer(this);
			cube_r17.setRotationPoint(0.0F, -1.4F, 4.2F);
			machinf.addChild(cube_r17);
			cube_r17_r1 = new ModelRenderer(this);
			cube_r17_r1.setRotationPoint(-5.6F, 9.0526F, 48.9295F);
			cube_r17.addChild(cube_r17_r1);
			setRotationAngle(cube_r17_r1, 0.3927F, 0.0F, 0.0F);
			cube_r17_r1.setTextureOffset(0, 30).addBox(-5.6F, -7.7F, -8.4F, 11.2F, 2.8F, 14.0F, 0.0F, false);
		}

		@Override
		public void render(MatrixStack matrixStack, IVertexBuilder buffer, int packedLight, int packedOverlay, float red, float green, float blue,
				float alpha) {
			head3.render(matrixStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
		}

		public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
			modelRenderer.rotateAngleX = x;
			modelRenderer.rotateAngleY = y;
			modelRenderer.rotateAngleZ = z;
		}

		public void setRotationAngles(Entity e, float f, float f1, float f2, float f3, float f4) {
		}
	}

}
