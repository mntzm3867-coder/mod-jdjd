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
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.crafting.Ingredient;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.Items;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.Enchantments;

public class MyTool implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) سيف · درجة ماسي · متانة 5088 · speed
	// النمط: أداة (سيف، درجة ماسي) — عند الضرب: تنفيذ الأمر /summon minecraft:lightning_bolt ~ ~ ~ (عند هدف الضرب) + التأثير: بدون

	public static final Tier MY_TOOL_TIER = new Tier() {
		// متانة مخصصة: 5088 استخدام — بقية الخصائص من درجة ماسي
		public int getUses() { return 5088; }
		public float getSpeed() { return Tiers.DIAMOND.getSpeed(); }
		public float getAttackDamageBonus() { return Tiers.DIAMOND.getAttackDamageBonus(); }
		public TagKey<Block> getIncorrectBlocksForDrops() { return Tiers.DIAMOND.getIncorrectBlocksForDrops(); }
		public int getEnchantmentValue() { return Tiers.DIAMOND.getEnchantmentValue(); }
		public Ingredient getRepairIngredient() { return Tiers.DIAMOND.getRepairIngredient(); }
	};

	public static class MY_TOOLTool extends SwordItem {
		public MY_TOOLTool(Tier tier, Item.Properties properties) {
			super(tier, properties);
		}
		@Override
		public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
			if (!attacker.level().isClientSide) {
				if (attacker instanceof ServerPlayer sp) {
					sp.getServer().getCommands().performPrefixedCommand(
							sp.createCommandSourceStack().withPermission(2).withPosition(target.position()), "summon minecraft:lightning_bolt ~ ~ ~");
				}

			}
			return super.hurtEnemy(stack, target, attacker);
		}
		@Override
		public ItemStack getDefaultInstance() {
			ItemStack stack = super.getDefaultInstance();
			stackEnchant(REGISTRY_LOOKUP, stack);
			return stack;
		}
	}

	public static final Item MY_TOOL_ITEM = Registry.register(BuiltInRegistries.ITEM,
			id("my_tool"),
			new MY_TOOLTool(MY_TOOL_TIER, new Item.Properties()
					.attributes(SwordItem.createAttributes(MY_TOOL_TIER, 3, -2.4F))));
	// مخزن موفر السجلات — يُملأ عند إقلاع السيرفر لترجمة مفاتيح التعويذات المثبتة
	public static HolderLookup.Provider REGISTRY_LOOKUP = null;

	@Override
	public void onInitialize() {
		// إضافة العنصر/البلوك إلى تبويب الإبداع
		ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, id("main")))
				.register(entries -> {
				ItemStack tabStack = new ItemStack(MY_TOOL_ITEM);
				stackEnchant(entries.getContext().holders(), tabStack);
				entries.accept(tabStack);
				});
		// F13: مخزن السجلات للتعويضات المثبتة (يعمل على السيرفر المدمج أيضاً)
		ServerLifecycleEvents.SERVER_STARTED.register(server -> REGISTRY_LOOKUP = server.registryAccess());

		// تاجر قروي مخصص — صفقة جديدة لمهنة موجودة (تظهر ضمن صفقات المستوى عشوائياً مثل فانيليا)
		TradeOfferHelper.registerVillagerOffers(VillagerProfession.FARMER, 1, factories ->
				factories.add((entity, random) -> new MerchantOffer(
						new ItemCost(Items.EMERALD, 1), new ItemStack(MY_TOOL_ITEM, 1),
						12, 2, 0.05F)));
		ServerLifecycleEvents.SERVER_STARTED.register(server -> LOGGER.info("[ModForge] villager-trade registered: profession={} level={} trade={}", "farmer", 1, "buy minecraft:emerald x1 -> sell tormjd:my_tool x1"));
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void stackEnchant(HolderLookup.Provider lookup, ItemStack stack) {
		if (lookup == null) { return; }
		stack.enchant(lookup.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 100);
	}
}
