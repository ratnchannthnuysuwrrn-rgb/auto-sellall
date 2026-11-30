package com.autosell;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class AutoSellAllClient implements ClientModInitializer {

	private static final String COMMAND = "sellall";
	private static final int COOLDOWN_TICKS = 100;
	private static final int MAX_FAILED_ATTEMPTS = 3;
	private static final int MAIN_SLOTS = 36;

	private KeyMapping toggleKey;
	private boolean enabled = true;
	private int cooldown = 0;
	private int failedAttempts = 0;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("autosellall", "main"));

		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.autosellall.toggle",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_K,
				category));

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null) {
			return;
		}

		while (toggleKey.consumeClick()) {
			enabled = !enabled;
			failedAttempts = 0;
			player.sendSystemMessage(Component.literal(
					"[Auto SellAll] " + (enabled ? "ON" : "OFF")));
		}

		if (!enabled) {
			return;
		}

		if (cooldown > 0) {
			cooldown--;
		}

		if (!isInventoryFull(player)) {
			failedAttempts = 0;
			return;
		}

		if (cooldown > 0 || failedAttempts >= MAX_FAILED_ATTEMPTS) {
			return;
		}

		player.connection.sendCommand(COMMAND);
		cooldown = COOLDOWN_TICKS;
		failedAttempts++;
	}

	private static boolean isInventoryFull(LocalPlayer player) {
		Inventory inventory = player.getInventory();
		for (int i = 0; i < MAIN_SLOTS; i++) {
			if (inventory.getItem(i).isEmpty()) {
				return false;
			}
		}
		return true;
	}
}
