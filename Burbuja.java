package com.ciel;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/** Burbuja sobre el juego con el logo de Ciel mientras piensa o habla. */
public class Burbuja {
	private static final Identifier LOGO = Identifier.fromNamespaceAndPath("ciel", "textures/logo.png");
	private static String texto = "";
	private static long hasta;

	/** Muestra el texto el tiempo suficiente para leerlo. */
	public static void decir(String nuevo) {
		texto = nuevo;
		hasta = System.currentTimeMillis() + Math.max(4000, Math.min(15000, nuevo.length() * 70L));
	}

	public static void ocultar() {
		hasta = 0;
	}

	public static void registrar() {
		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ciel", "burbuja"), (graphics, delta) -> {
			if (!Config.get().burbuja) return;
			boolean hablando = System.currentTimeMillis() < hasta;
			if (!hablando && !Gemini.pensando() && !Acciones.ocupada()) return;

			var fuente = Minecraft.getInstance().font;
			int lado = Math.max(24, Math.min(64, Config.get().burbujaTamano));
			int esquina = Config.get().burbujaEsquina;
			boolean derecha = esquina == 1 || esquina == 3;
			boolean abajo = esquina >= 2;

			String mostrar = hablando ? texto : Gemini.pensando() ? "Analizando..." : "Ejecutando...";
			int ancho = Math.min(180, graphics.guiWidth() - lado - 30);
			List<FormattedCharSequence> lineas = fuente.split(Component.literal(mostrar), ancho);
			int n = Math.min(6, lineas.size());
			int alto = Math.max(lado, n * 10 + 6);

			int x = derecha ? graphics.guiWidth() - lado - 8 : 8;
			// Abajo deja libre la barra de objetos y el chat
			int y = abajo ? graphics.guiHeight() - alto - 52 : 8;
			graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, x, y, 0, 0, lado, lado, lado, lado);

			int tx = derecha ? x - ancho - 8 : x + lado + 8;
			graphics.fill(tx - 4, y, tx + ancho + 4, y + n * 10 + 6, 0xC0101424);
			for (int i = 0; i < n; i++) {
				graphics.text(fuente, lineas.get(i), tx, y + 4 + i * 10, 0xFFFFFFFF, true);
			}
		});
	}
}
