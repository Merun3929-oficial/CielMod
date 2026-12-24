package com.ciel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Se guarda en config/ciel.json, en tu PC. La clave nunca va dentro del mod. */
public class Config {
	public String claveGemini = "";
	public String modelo = "gemini-flash-latest";
	public String personalidadExtra = "";
	public boolean verPartida = true;
	public boolean avisos = true;
	public boolean accionesEnServidor = false;
	public int maxPasos = 60;
	public boolean burbuja = true;
	/** 0 arriba izquierda, 1 arriba derecha, 2 abajo izquierda, 3 abajo derecha */
	public int burbujaEsquina = 0;
	public int burbujaTamano = 40;
	public java.util.Map<String, String> lugares = new java.util.HashMap<>();

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instancia;

	private static Path archivo() {
		return FabricLoader.getInstance().getConfigDir().resolve("ciel.json");
	}

	public static Config get() {
		if (instancia == null) {
			boolean existe = Files.exists(archivo());
			try {
				if (existe) instancia = GSON.fromJson(Files.readString(archivo()), Config.class);
			} catch (Exception e) {
				System.err.println("[Ciel] config/ciel.json no se pudo leer: " + e.getClass().getSimpleName());
			}
			if (instancia == null) {
				instancia = new Config();
				if (!existe) guardar();
			}
		}
		return instancia;
	}

	public static void guardar() {
		try {
			Files.writeString(archivo(), GSON.toJson(instancia));
		} catch (Exception e) {
			System.err.println("[Ciel] No se pudo guardar: " + e.getClass().getSimpleName());
		}
	}
}
