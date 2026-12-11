package com.crimsonring.item;

import com.crimsonring.CrimsonRing;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class ModItems {
	public static final Item RING = register("crimson_ring",
			new RingItem(new Item.Settings().maxCount(1).fireproof().rarity(Rarity.EPIC)));

	/** Solo se usa para dibujar el anillo 3D en la mano del jugador. No está en ninguna pestaña creativa. */
	public static final Item RING_WORN = register("ring_worn", new Item(new Item.Settings().maxCount(1)));

	public static final Item HELMET = register("crimson_helmet", armor(ArmorItem.Type.HELMET));
	public static final Item CHESTPLATE = register("crimson_chestplate", armor(ArmorItem.Type.CHESTPLATE));
	public static final Item LEGGINGS = register("crimson_leggings", armor(ArmorItem.Type.LEGGINGS));
	public static final Item BOOTS = register("crimson_boots", armor(ArmorItem.Type.BOOTS));

	public static final Item SWORD = register("crimson_sword",
			new CrimsonSwordItem(new Item.Settings().maxCount(1).fireproof().rarity(Rarity.EPIC)
					.component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true))));

	private static Item armor(ArmorItem.Type type) {
		return new ArmorItem(ModArmorMaterials.CRIMSON, type, new Item.Settings()
				.maxDamage(type.getMaxDamage(37))
				.fireproof()
				.rarity(Rarity.EPIC)
				.component(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(true)));
	}

	private static Item register(String name, Item item) {
		return Registry.register(Registries.ITEM, Identifier.of(CrimsonRing.MOD_ID, name), item);
	}

	/** ¿Es una pieza invocada por el anillo (armadura o espada)? */
	public static boolean isSummoned(ItemStack s) {
		return isSummonedArmor(s) || s.isOf(SWORD);
	}

	public static boolean isSummonedArmor(ItemStack s) {
		return s.isOf(HELMET) || s.isOf(CHESTPLATE) || s.isOf(LEGGINGS) || s.isOf(BOOTS);
	}

	public static void register() {
		ModArmorMaterials.register();
		RegistryKey<ItemGroup> key = RegistryKey.of(RegistryKeys.ITEM_GROUP, Identifier.of(CrimsonRing.MOD_ID, "main"));
		Registry.register(Registries.ITEM_GROUP, key, FabricItemGroup.builder()
				.displayName(Text.translatable("itemGroup.crimsonring"))
				.icon(() -> new ItemStack(RING))
				.entries((ctx, entries) -> entries.add(RING))
				.build());
	}

	private ModItems() {}
}
