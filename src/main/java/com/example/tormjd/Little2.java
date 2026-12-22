package com.example.tormjd;


import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public class Little2 implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	// ---- الميزة المولدة تلقائياً ----
	// الوصف: (من خيارات v9) تعويذة جديدة «little»
	// النمط: تعويذة (وزن 5، حد أقصى 3 مستويات) + التأثير: بدون

	@Override
	public void onInitialize() {
		// التعويذة معرفة كملف بيانات: data/tormjd/enchantment/little_2.json (وزن 5، حد أقصى 3 مستويات)
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
