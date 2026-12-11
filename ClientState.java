package com.crimsonring.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Estado (armadura/espada) de los jugadores visibles, enviado por el servidor. */
public final class ClientState {
	private static final Map<UUID, boolean[]> STATE = new HashMap<>();

	public static void set(UUID id, boolean armor, boolean sword) {
		if (!armor && !sword) STATE.remove(id);
		else STATE.put(id, new boolean[]{armor, sword});
	}

	public static boolean armorActive(UUID id) {
		boolean[] s = STATE.get(id);
		return s != null && s[0];
	}

	public static boolean swordActive(UUID id) {
		boolean[] s = STATE.get(id);
		return s != null && s[1];
	}

	public static void clear() {
		STATE.clear();
	}

	private ClientState() {}
}
