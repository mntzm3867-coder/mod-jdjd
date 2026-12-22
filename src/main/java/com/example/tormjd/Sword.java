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
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;

public class Sword implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) 
	// النمط: عنصر + التأثير: بدون + نمط التفعيل: عند الحمل

	public static class SWORDEnch extends Item {
		public SWORDEnch(Item.Properties properties) { super(properties); }
		@Override
		public ItemStack getDefaultInstance() {
			ItemStack stack = super.getDefaultInstance();
			stackEnchant(REGISTRY_LOOKUP, stack);
			return stack;
		}
	}


	public static final Item SWORD_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("sword"),
			new SWORDEnch(new Item.Properties()));
	// مخزن موفر السجلات — يُملأ عند إقلاع السيرفر لترجمة مفاتيح التعويذات المثبتة
	public static HolderLookup.Provider REGISTRY_LOOKUP = null;

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> {
				ItemStack tabStack = new ItemStack(SWORD_ITEM);
				stackEnchant(entries.getContext().holders(), tabStack);
				entries.accept(tabStack);
				});
		// F13: مخزن السجلات للتعويضات المثبتة (يعمل على السيرفر المدمج أيضاً)
		ServerLifecycleEvents.SERVER_STARTED.register(server -> REGISTRY_LOOKUP = server.registryAccess());
		// F12/F14: غنائم العالم — صناديق الكنوز وغنيمة البوس
		LootTableEvents.MODIFY.register((tableKey, tableBuilder, source) -> {
			if (tableKey.equals(BuiltInLootTables.ABANDONED_MINESHAFT)
					|| tableKey.equals(BuiltInLootTables.ANCIENT_CITY)
					|| tableKey.equals(BuiltInLootTables.ANCIENT_CITY_ICE_BOX)
					|| tableKey.equals(BuiltInLootTables.IGLOO_CHEST)
					|| tableKey.equals(BuiltInLootTables.JUNGLE_TEMPLE)
					|| tableKey.equals(BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER)
					|| tableKey.equals(BuiltInLootTables.NETHER_BRIDGE)
					|| tableKey.equals(BuiltInLootTables.SIMPLE_DUNGEON)) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(0.30F))
						.add(LootItem.lootTableItem(SWORD_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
			if (tableKey.equals(EntityType.WARDEN.getDefaultLootTable())) {
				tableBuilder.withPool(LootPool.lootPool()
						.setRolls(ConstantValue.exactly(1))
						.when(LootItemRandomChanceCondition.randomChance(1.00F))
						.add(LootItem.lootTableItem(SWORD_ITEM).setWeight(1)
								.apply(SetItemCountFunction.setCount(ConstantValue.exactly(1)))));
			}
		});
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(SWORD_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell tormjd:sword x1"));
		// التأثير عند حمل العنصر باليد
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				ItemStack held = player.getMainHandItem();
				ItemStack off = player.getOffhandItem();
				if (held.getItem() == SWORD_ITEM || off.getItem() == SWORD_ITEM) {

				}
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void stackEnchant(HolderLookup.Provider lookup, ItemStack stack) {
		if (lookup == null) { return; }
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION), 100);
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_PROTECTION), 100);
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FIRE_ASPECT), 10);
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), 10);
	}
}
