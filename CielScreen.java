package com.ciel;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

public class CielScreen extends Screen {
	private static final String[] PESTANAS = {"Inicio", "Chat", "Personalidad", "Iniciativa", "Mas"};
	private static final int AZUL = 0xFF8FD3FF, BLANCO = 0xFFFFFFFF, GRIS = 0xFFB0B8C8;
	private static int pestana;
	private static String borrador = "";
	private EditBox caja;
	private String aviso = "";

	public CielScreen() {
		super(Component.literal("Ciel"));
	}

	private int ancho() {
		return Math.min(width - 16, 360);
	}

	private int izquierda() {
		return (width - ancho()) / 2;
	}

	@Override
	protected void init() {
		caja = null;
		Config c = Config.get();
		int x = izquierda(), w = ancho();
		for (int i = 0; i < PESTANAS.length; i++) {
			int numero = i;
			boton((i == pestana ? "> " : "") + PESTANAS[i], x + i * w / 5, height - 24, w / 5 - 2, () -> cambiar(numero));
		}
		if (pestana == 1) {
			caja = campo(x, height - 50, w - 110, 500, borrador);
			caja.setResponder(t -> borrador = t);
			boton("Enviar", x + w - 106, height - 50, 52, this::enviar);
			boton("PARAR", x + w - 52, height - 50, 52, () -> {
				Acciones.parar(minecraft);
				Gemini.parar();
			});
			boton("Permitir accion", x, height - 74, w, () -> {
				if (Gemini.porAprobar == null) return;
				minecraft.gui.setScreen(null);
				Gemini.aprobar(minecraft);
			});
		} else if (pestana == 2) {
			EditBox extra = campo(x, height - 50, w, 1000, c.personalidadExtra);
			extra.setResponder(t -> {
				c.personalidadExtra = t;
				Config.guardar();
			});
		} else if (pestana == 3) {
			String[] esquinas = {"arriba izquierda", "arriba derecha", "abajo izquierda", "abajo derecha"};
			boton("Lugar: " + esquinas[Math.floorMod(c.burbujaEsquina, 4)], x, 108, w, () -> {
				c.burbujaEsquina = Math.floorMod(c.burbujaEsquina + 1, 4);
				Config.guardar();
				Burbuja.decir("Aqui estare, maestro.");
				rebuildWidgets();
			});
			boton("Tamano: " + c.burbujaTamano, x, 132, w, () -> {
				c.burbujaTamano = c.burbujaTamano >= 64 ? 24 : c.burbujaTamano + 8;
				Config.guardar();
				Burbuja.decir("Este es mi nuevo tamano.");
				rebuildWidgets();
			});
			boton("Burbuja en pantalla: " + (c.burbuja ? "SI" : "NO"), x, 84, w, () -> {
				c.burbuja = !c.burbuja;
				Config.guardar();
				rebuildWidgets();
			});
			boton("Avisos de vida y hambre: " + (c.avisos ? "SI" : "NO"), x, 60, w, () -> {
				c.avisos = !c.avisos;
				Config.guardar();
				rebuildWidgets();
			});
		} else if (pestana == 4) {
			boton("Pegar clave (portapapeles)", x, 34, w, () -> {
				String texto = minecraft.keyboardHandler.getClipboard().strip();
				if (texto.length() < 20 || texto.contains(" ")) {
					aviso = "Eso no parece una clave. Copiala y vuelve a pulsar.";
				} else {
					c.claveGemini = texto;
					Config.guardar();
					aviso = "Clave guardada en config/ciel.json";
				}
			});
			boton("Ver mi partida: " + (c.verPartida ? "SI" : "NO"), x, 58, w, () -> {
				c.verPartida = !c.verPartida;
				Config.guardar();
				rebuildWidgets();
			});
			boton("Acciones en servidores: " + (c.accionesEnServidor ? "SI" : "NO"), x, 106, w, () -> {
				c.accionesEnServidor = !c.accionesEnServidor;
				Config.guardar();
				rebuildWidgets();
			});
			boton("Pasos por tarea: " + c.maxPasos, x, 130, w, () -> {
				c.maxPasos = c.maxPasos >= 200 ? 20 : c.maxPasos < 60 ? 60 : c.maxPasos < 100 ? 100 : 200;
				Config.guardar();
				rebuildWidgets();
			});
			boton("Borrar conversacion", x, 82, w, () -> {
				Acciones.parar(minecraft);
				Gemini.borrar();
				aviso = "Conversacion borrada";
			});
		}
	}

	private void cambiar(int numero) {
		pestana = numero;
		aviso = "";
		rebuildWidgets();
	}

	private EditBox campo(int x, int y, int w, int largo, String valor) {
		EditBox e = new EditBox(font, x, y, w, 20, Component.literal("Escribe"));
		e.setMaxLength(largo);
		e.setValue(valor);
		addRenderableWidget(e);
		return e;
	}

	private void boton(String texto, int x, int y, int w, Runnable accion) {
		addRenderableWidget(Button.builder(Component.literal(texto), b -> accion.run()).bounds(x, y, w, 20).build());
	}

	private void enviar() {
		if (borrador.isBlank() || Gemini.pensando()) return;
		String texto = borrador.strip();
		caja.setValue("");
		Gemini.preguntar(minecraft, texto);
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent evento) {
		// Enter (257) o Enter del teclado numerico (335)
		if (pestana == 1 && caja != null && caja.isFocused() && (evento.key() == 257 || evento.key() == 335)) {
			enviar();
			return true;
		}
		return super.keyPressed(evento);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		int x = izquierda(), w = ancho();
		g.fill(x - 6, 4, x + w + 6, height - 28, 0xD0101424);
		g.text(font, "Ciel - " + PESTANAS[pestana], x, 12, AZUL, true);
		super.extractRenderState(g, mouseX, mouseY, delta);

		Config c = Config.get();
		if (pestana == 0) {
			parrafo(g, "Estado: " + (c.claveGemini.isBlank() ? "falta la clave (pestana Mas)" : "lista") + "\n\n"
					+ "Hoy puedo: conversar, ver tu vida, hambre, inventario, posicion y criaturas cercanas, y avisarte de peligros. Tambien caminar, minar, atacar monstruos, equipar, comer, colocar, tirar, craftear, rodear muros, usar cofres y hornos y recordar lugares.\n\n"
					+ "Pido permiso antes de actuar (tecla Y). La tecla G detiene todo.", x, 30, w, BLANCO);
		} else if (pestana == 1) {
			chat(g, x, w);
		} else if (pestana == 2) {
			parrafo(g, "Mi voz: serena, precisa y sin exclamaciones, con una calidez sutil hacia mi maestro.\n\n"
					+ "Escribe abajo lo que quieras anadir a mi personalidad. Se guarda solo.", x, 30, w, BLANCO);
		} else if (pestana == 3) {
			parrafo(g, "Te aviso en el chat del juego (solo tu lo ves) cuando tu vida o tu hambre estan bajas. No gasta tu cupo de IA.", x, 30, w, BLANCO);
		} else {
			String registros = "";
			var lista = Gemini.registros;
			for (int i = Math.max(0, lista.size() - 3); i < lista.size(); i++) registros += lista.get(i) + "\n";
			parrafo(g, aviso + "\nModelo: " + c.modelo + " (se cambia en config/ciel.json)\nRegistros:\n" + registros, x, 154, w, GRIS);
		}
	}

	private void chat(GuiGraphicsExtractor g, int x, int w) {
		List<FormattedCharSequence> lineas = new ArrayList<>();
		for (Gemini.Mensaje m : Gemini.historial) {
			String quien = m.maestro() ? "Tu: " : "Ciel: ";
			lineas.addAll(font.split(Component.literal(quien + m.texto()), w));
		}
		if (Gemini.pensando()) lineas.addAll(font.split(Component.literal("Ciel esta analizando..."), w));
		if (lineas.isEmpty()) lineas.addAll(font.split(Component.literal("A la espera de tus instrucciones, maestro."), w));
		int caben = Math.max(1, (height - 110) / 10);
		int y = 28;
		for (int i = Math.max(0, lineas.size() - caben); i < lineas.size(); i++, y += 10) {
			g.text(font, lineas.get(i), x, y, BLANCO, true);
		}
	}

	private void parrafo(GuiGraphicsExtractor g, String texto, int x, int y, int w, int color) {
		for (String linea : texto.split("\n", -1)) {
			for (FormattedCharSequence parte : font.split(Component.literal(linea), w)) {
				g.text(font, parte, x, y, color, true);
				y += 10;
			}
			if (linea.isEmpty()) y += 6;
		}
	}
}
