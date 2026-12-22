package com.example.tormjd;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Tier;

public class Little2Tool implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) أداة سلوك التعويذة little_2
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /particle minecraft:flame ~ ~1 ~ 0.5 0.5 0.5 0.01 40 (عند هدف الضرب) + التأثير: بدون

	public static class LITTLE_2_TOOLTool extends SwordItem {
		public LITTLE_2_TOOLTool(Tier tier, Item.Properties properties) {
			super(tier, properties);
		}
		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide) {
				if (attacker instanceof ServerPlayer sp) {
					sp.getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2).withPosition(target.position()), "particle minecraft:flame ~ ~1 ~ 0.5 0.5 0.5 0.01 40");
				}

			}
			return super.hurtEnemy(stack, target, attacker);
		}
	}

	public static final Item LITTLE_2_TOOL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("little_2_tool"),
			new LITTLE_2_TOOLTool(Tiers.DIAMOND, new Item.Properties()
					.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4F))));

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> entries.accept(LITTLE_2_TOOL_ITEM));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
