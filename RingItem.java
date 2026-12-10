package com.crimsonring.item;

import com.crimsonring.net.RingManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** Click derecho con el anillo = activar / desactivar la armadura. */
public class RingItem extends Item {
	public RingItem(Settings settings) {
		super(settings);
	}

	@Override
	public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);
		if (!world.isClient && user instanceof ServerPlayerEntity player) {
			RingManager.toggleArmor(player);
		}
		return TypedActionResult.success(stack, world.isClient);
	}
}
