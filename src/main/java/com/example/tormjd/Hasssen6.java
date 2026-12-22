package com.example.tormjd;

import net.fabricmc.api.ModInitializer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class Hasssen6 implements ModInitializer {

	public static final String MOD_ID = "tormjd";

	@Override
	public void onInitialize() {
		// أمر مخصص /hasssen6 — إجراءات: weather، message
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(Commands.literal("hasssen6")
					.executes(context -> {
						ServerPlayer player = context.getSource().getPlayerOrException();
						player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 240, 1, false, true, true));
						player.getServer().getCommands().performPrefixedCommand(
								player.createCommandSourceStack().withPermission(2), "weather clear");
						context.getSource().sendSuccess(() -> Component.literal("تم!"), true);
						context.getSource().sendSuccess(() -> Component.literal("تم تنفيذ /hasssen6"), true);
						return 1;
					}));
		});
	}

	public static net.minecraft.resources.ResourceLocation id(String path) {
		return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
