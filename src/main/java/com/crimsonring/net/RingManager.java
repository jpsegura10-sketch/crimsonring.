package com.crimsonring.net;

import com.crimsonring.data.ModAttachments;
import com.crimsonring.data.RingData;
import com.crimsonring.item.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.*;

/** Toda la lógica del lado servidor: invocar/retirar armadura y espada. */
public final class RingManager {
	public static final int STEP = 8; // ticks entre pieza y pieza
	public static final int TRANSFORM_TICKS = 4 * STEP + 8; // 40 ticks = 2 segundos

	private static final EquipmentSlot[] ORDER = {
			EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
	private static final Map<UUID, Integer> TRANSFORM = new HashMap<>();
	private static final DustParticleEffect RED_DUST = new DustParticleEffect(DustParticleEffect.RED, 1.0f);

	// ------------------------------------------------------------------ utilidades

	public static RingData data(ServerPlayerEntity p) {
		return p.getAttachedOrElse(ModAttachments.RING_DATA, RingData.EMPTY);
	}

	private static void set(ServerPlayerEntity p, RingData d) {
		p.setAttached(ModAttachments.RING_DATA, d);
	}

	private static Item pieceFor(EquipmentSlot slot) {
		return switch (slot) {
			case FEET -> ModItems.BOOTS;
			case LEGS -> ModItems.LEGGINGS;
			case CHEST -> ModItems.CHESTPLATE;
			default -> ModItems.HELMET;
		};
	}

	public static boolean hasRing(ServerPlayerEntity p) {
		PlayerInventory inv = p.getInventory();
		for (int i = 0; i < inv.size(); i++) {
			if (inv.getStack(i).isOf(ModItems.RING)) return true;
		}
		return false;
	}

	private static boolean hasSword(ServerPlayerEntity p) {
		PlayerInventory inv = p.getInventory();
		for (int i = 0; i < inv.size(); i++) {
			if (inv.getStack(i).isOf(ModItems.SWORD)) return true;
		}
		return false;
	}

	private static void msg(ServerPlayerEntity p, String key) {
		p.sendMessage(Text.translatable(key), true);
	}

	private static RingSyncPayload payloadFor(ServerPlayerEntity p, int effect) {
		RingData d = data(p);
		return new RingSyncPayload(p.getUuid(), d.armorActive(), d.swordActive(), effect);
	}

	private static void sync(ServerPlayerEntity p, int effect) {
		RingSyncPayload payload = payloadFor(p, effect);
		ServerPlayNetworking.send(p, payload);
		for (ServerPlayerEntity other : PlayerLookup.tracking(p)) {
			ServerPlayNetworking.send(other, payload);
		}
	}

	private static void burst(ServerPlayerEntity p, int count) {
		ServerWorld w = (ServerWorld) p.getWorld();
		w.spawnParticles(RED_DUST, p.getX(), p.getY() + 1.0, p.getZ(), count, 0.4, 0.8, 0.4, 0.05);
		w.spawnParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), count / 2, 0.4, 0.8, 0.4, 0.02);
	}

	// ------------------------------------------------------------------ armadura

	public static void toggleArmor(ServerPlayerEntity p) {
		if (!hasRing(p)) {
			msg(p, "message.crimsonring.no_ring");
			return;
		}
		if (p.getItemCooldownManager().isCoolingDown(ModItems.RING)) return;
		p.getItemCooldownManager().set(ModItems.RING, 50);

		if (data(p).armorActive()) {
			deactivateArmor(p, true);
		} else {
			activateArmor(p);
		}
	}

	private static void activateArmor(ServerPlayerEntity p) {
		List<ItemStack> saved = new ArrayList<>();
		for (EquipmentSlot slot : ORDER) {
			saved.add(p.getEquippedStack(slot).copy());
			p.equipStack(slot, ItemStack.EMPTY);
		}
		set(p, new RingData(true, data(p).swordActive(), saved));
		TRANSFORM.put(p.getUuid(), 0);
		p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.BLOCK_BEACON_ACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.5f);
		burst(p, 30);
		sync(p, 0);
	}

	private static void deactivateArmor(ServerPlayerEntity p, boolean effects) {
		RingData d = data(p);
		TRANSFORM.remove(p.getUuid());
		removeSummoned(p, true, true);

		List<ItemStack> saved = d.savedArmor();
		for (int i = 0; i < ORDER.length && i < saved.size(); i++) {
			ItemStack s = saved.get(i).copy();
			if (s.isEmpty()) continue;
			if (p.getEquippedStack(ORDER[i]).isEmpty()) {
				p.equipStack(ORDER[i], s);
			} else {
				p.getInventory().offerOrDrop(s);
			}
		}
		set(p, RingData.EMPTY);

		if (effects) {
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.BLOCK_BEACON_DEACTIVATE, SoundCategory.PLAYERS, 1.0f, 0.7f);
			burst(p, 25);
			sync(p, 1);
		} else {
			sync(p, -1);
		}
	}

	/** Quita piezas invocadas del inventario. includeArmorSlots: también de las ranuras de armadura. */
	private static void removeSummoned(ServerPlayerEntity p, boolean includeSword, boolean includeArmorSlots) {
		PlayerInventory inv = p.getInventory();
		for (int i = 0; i < inv.main.size(); i++) {
			ItemStack s = inv.main.get(i);
			if (ModItems.isSummonedArmor(s) || (includeSword && s.isOf(ModItems.SWORD))) {
				inv.main.set(i, ItemStack.EMPTY);
			}
		}
		for (int i = 0; i < inv.offHand.size(); i++) {
			ItemStack s = inv.offHand.get(i);
			if (ModItems.isSummonedArmor(s) || (includeSword && s.isOf(ModItems.SWORD))) {
				inv.offHand.set(i, ItemStack.EMPTY);
			}
		}
		if (includeArmorSlots) {
			for (EquipmentSlot slot : ORDER) {
				if (ModItems.isSummonedArmor(p.getEquippedStack(slot))) {
					p.equipStack(slot, ItemStack.EMPTY);
				}
			}
		}
		ItemStack cursor = p.currentScreenHandler.getCursorStack();
		if (ModItems.isSummonedArmor(cursor) || (includeSword && cursor.isOf(ModItems.SWORD))) {
			p.currentScreenHandler.setCursorStack(ItemStack.EMPTY);
		}
	}

	// ------------------------------------------------------------------ espada

	public static void toggleSword(ServerPlayerEntity p) {
		if (!hasRing(p)) {
			msg(p, "message.crimsonring.no_ring");
			return;
		}
		if (TRANSFORM.containsKey(p.getUuid())) return;
		if (p.getItemCooldownManager().isCoolingDown(ModItems.SWORD)) return;
		p.getItemCooldownManager().set(ModItems.SWORD, 15);

		RingData d = data(p);

		// Guardar la espada (con o sin armadura)
		if (d.swordActive()) {
			removeSummoned(p, true, false);
			set(p, d.withSword(false));
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.ITEM_ARMOR_EQUIP_CHAIN.value(), SoundCategory.PLAYERS, 1.0f, 0.6f);
			sync(p, 3);
			return;
		}

		PlayerInventory inv = p.getInventory();
		if (d.armorActive()) {
			// Armadura puesta: la espada aparece en la espalda y en un slot libre (no el seleccionado)
			int slot = findFreeSlot(p);
			if (slot < 0) {
				msg(p, "message.crimsonring.inventory_full");
				return;
			}
			inv.setStack(slot, new ItemStack(ModItems.SWORD));
			set(p, d.withSword(true));
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.ITEM_TRIDENT_RETURN, SoundCategory.PLAYERS, 1.0f, 0.8f);
			burst(p, 10);
			sync(p, 2);
		} else {
			// Sin armadura: la espada se materializa directo en la mano, con el antebrazo blindado
			int sel = inv.selectedSlot;
			ItemStack current = inv.main.get(sel);
			if (!current.isEmpty()) {
				int free = findFreeSlot(p);
				if (free < 0) {
					msg(p, "message.crimsonring.inventory_full");
					return;
				}
				inv.main.set(free, current);
			}
			inv.main.set(sel, new ItemStack(ModItems.SWORD));
			set(p, d.withSword(true));
			p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.BLOCK_BEACON_POWER_SELECT, SoundCategory.PLAYERS, 1.0f, 1.2f);
			burst(p, 18);
			sync(p, 2);
		}
	}

	/** Primero hotbar (sin la ranura que el jugador tiene seleccionada), luego la mochila. */
	private static int findFreeSlot(ServerPlayerEntity p) {
		PlayerInventory inv = p.getInventory();
		for (int i = 0; i < 9; i++) {
			if (i != inv.selectedSlot && inv.main.get(i).isEmpty()) return i;
		}
		for (int i = 9; i < inv.main.size(); i++) {
			if (inv.main.get(i).isEmpty()) return i;
		}
		return -1;
	}

	// ------------------------------------------------------------------ tick

	private static void tick(ServerPlayerEntity p) {
		Integer boxed = TRANSFORM.get(p.getUuid());
		if (boxed != null) {
			int t = boxed + 1;
			ServerWorld w = (ServerWorld) p.getWorld();

			// Espiral de partículas alrededor del jugador
			double ang = t * 0.6;
			double h = (t / (double) TRANSFORM_TICKS) * 2.0;
			for (int k = 0; k < 2; k++) {
				double a = ang + k * Math.PI;
				double x = p.getX() + Math.cos(a) * 0.9;
				double z = p.getZ() + Math.sin(a) * 0.9;
				w.spawnParticles(RED_DUST, x, p.getY() + h, z, 2, 0.05, 0.05, 0.05, 0.0);
				w.spawnParticles(ParticleTypes.SMOKE, x, p.getY() + h, z, 1, 0.0, 0.0, 0.0, 0.01);
			}

			// Va equipando pieza por pieza: botas, grebas, peto, casco
			if (t % STEP == 0 && t / STEP <= ORDER.length) {
				EquipmentSlot slot = ORDER[t / STEP - 1];
				p.equipStack(slot, new ItemStack(pieceFor(slot)));
				w.playSound(null, p.getX(), p.getY(), p.getZ(),
						SoundEvents.ITEM_ARMOR_EQUIP_NETHERITE.value(), SoundCategory.PLAYERS, 1.0f, 0.8f + 0.1f * (t / STEP));
				burst(p, 12);
			}
			if (t >= TRANSFORM_TICKS) {
				TRANSFORM.remove(p.getUuid());
				w.playSound(null, p.getX(), p.getY(), p.getZ(),
						SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 0.5f, 1.4f);
				burst(p, 40);
			} else {
				TRANSFORM.put(p.getUuid(), t);
			}
			return;
		}

		if (p.age % 20 == 0) maintain(p);
	}

	/** Revisión de 1 vez por segundo: evita duplicados, piezas perdidas o sobrantes. */
	private static void maintain(ServerPlayerEntity p) {
		RingData d = data(p);
		if (!d.armorActive()) {
			// Sin armadura activa no puede haber piezas de armadura; la espada solo si fue invocada (modo parcial)
			removeSummoned(p, !d.swordActive(), true);
			if (d.swordActive() && !hasSword(p)) {
				set(p, d.withSword(false));
				sync(p, -1);
			}
			return;
		}
		removeSummoned(p, !d.swordActive(), false);
		for (EquipmentSlot slot : ORDER) {
			Item expected = pieceFor(slot);
			ItemStack cur = p.getEquippedStack(slot);
			if (!cur.isOf(expected)) {
				if (!cur.isEmpty()) p.getInventory().offerOrDrop(cur.copy());
				p.equipStack(slot, new ItemStack(expected));
			}
		}
		if (d.swordActive() && !hasSword(p)) {
			set(p, d.withSword(false));
			sync(p, -1);
		}
	}

	private static void finishTransform(ServerPlayerEntity p) {
		if (TRANSFORM.remove(p.getUuid()) != null) {
			for (EquipmentSlot slot : ORDER) p.equipStack(slot, new ItemStack(pieceFor(slot)));
		}
	}

	// ------------------------------------------------------------------ eventos

	public static void registerEvents() {
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) tick(p);
		});

		// Invulnerable mientras dura la transformación
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity instanceof ServerPlayerEntity p && TRANSFORM.containsKey(p.getUuid())));

		// Al morir se devuelve la armadura original y no se suelta nada del anillo
		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayerEntity p && data(p).armorActive()) {
				deactivateArmor(p, false);
			}
			return true;
		});

		// Las piezas invocadas no se pueden tirar al suelo
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof ItemEntity item && ModItems.isSummoned(item.getStack())) {
				item.discard();
			}
		});

		EntityTrackingEvents.START_TRACKING.register((tracked, viewer) -> {
			if (tracked instanceof ServerPlayerEntity tp) {
				ServerPlayNetworking.send(viewer, payloadFor(tp, -1));
			}
		});
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
				ServerPlayNetworking.send(handler.player, payloadFor(handler.player, -1)));
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> finishTransform(handler.player));
	}

	private RingManager() {}
}
