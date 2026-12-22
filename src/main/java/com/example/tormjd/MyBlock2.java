package com.example.tormjd;


import net.fabricmc.api.ModInitializer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public class MyBlock2 implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) 
	// النمط: بلوك (سلوك المشي فوقه: استدعاء برق) + التأثير: بدون + نمط التفعيل: عند المشي/الوقوف

	public static final Block MY_BLOCK_2_BLOCK = Registry.register(BuiltInRegistries.BLOCK,
			id("my_block_2"),
			new Block(BlockBehaviour.Properties.of().strength(1.5F, 6.0F).sound(SoundType.STONE)));
	public static final BlockItem MY_BLOCK_2_BLOCK_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_block_2"),
			new BlockItem(MY_BLOCK_2_BLOCK, new Item.Properties()));

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// تبويب إبداع مخصص — كل عناصر المود تُعرض هنا بدل تبويبات اللعبة الافتراضية
	public static final CreativeModeTab CUSTOM_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
			id("main"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup." + MOD_ID + ".main"))
					.icon(() -> new ItemStack(MY_BLOCK_2_BLOCK))
					.displayItems((parameters, output) -> {
						output.accept(MY_BLOCK_2_BLOCK);
					})
					.build());

	@Override
	public void onInitialize() {
		// تحقق بيانات التسجيل — المفتاح في سجل التبويبات الرسمي + عدد التبويبات
		LOGGER.info("[ModForge] custom creative tab registered: {} order={} — registryKey={} allTabs={} serverTabs={}", MOD_ID + ":main", "auto", BuiltInRegistries.CREATIVE_MODE_TAB.getKey(CUSTOM_TAB), CreativeModeTabs.allTabs().size(), CreativeModeTabs.tabs().size());
		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_BLOCK_2_BLOCK_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell tormjd:my_block_2 x1"));
		// التأثير وسلوك البلوك عند الوقوف/المشي فوقه
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 20 != 0) {
				return;
			}
			for (var player : server.getPlayerList().getPlayers()) {
				if (player.level().getBlockState(player.blockPosition().below()).is(MY_BLOCK_2_BLOCK)) {
					spawnEntityAt((ServerLevel) player.level(), "minecraft:lightning_bolt", player.blockPosition(), 1);
				}
			}
		});
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void spawnEntityAt(ServerLevel level, String entityId, BlockPos pos, int count) {
		for (int i = 0; i < count; i++) {
			EntityType.byString(entityId).ifPresent(type -> {
				Entity e = type.create(level);
				if (e != null) {
					e.moveTo(pos, 0.0F, 0.0F);
					level.addFreshEntity(e);
				}
			});
		}
	}
}
