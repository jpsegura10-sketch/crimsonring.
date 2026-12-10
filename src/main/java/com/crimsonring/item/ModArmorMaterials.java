package com.crimsonring.item;

import com.crimsonring.CrimsonRing;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.EnumMap;
import java.util.List;

public final class ModArmorMaterials {
	public static final RegistryEntry<ArmorMaterial> CRIMSON = Registry.registerReference(
			Registries.ARMOR_MATERIAL,
			Identifier.of(CrimsonRing.MOD_ID, "crimson"),
			new ArmorMaterial(
					Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
						map.put(ArmorItem.Type.BOOTS, 3);
						map.put(ArmorItem.Type.LEGGINGS, 6);
						map.put(ArmorItem.Type.CHESTPLATE, 8);
						map.put(ArmorItem.Type.HELMET, 3);
						map.put(ArmorItem.Type.BODY, 11);
					}),
					15,
					SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE,
					() -> Ingredient.ofItems(Items.NETHERITE_INGOT),
					List.of(new ArmorMaterial.Layer(Identifier.of(CrimsonRing.MOD_ID, "crimson"))),
					3.0f,
					0.1f));

	public static void register() {}

	private ModArmorMaterials() {}
}
