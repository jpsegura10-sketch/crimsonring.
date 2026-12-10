package com.crimsonring.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterials;

public class CrimsonSwordItem extends SwordItem {
	public CrimsonSwordItem(Settings settings) {
		// Espada pesada: más daño que la de netherita, pero más lenta.
		super(ToolMaterials.NETHERITE, settings.attributeModifiers(
				SwordItem.createAttributeModifiers(ToolMaterials.NETHERITE, 5, -2.8f)));
	}

	@Override
	public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		target.setOnFireFor(3);
		return super.postHit(stack, target, attacker);
	}
}
