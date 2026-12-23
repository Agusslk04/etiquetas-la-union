package ar.com.launion.etiquetas.licencia;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.PrivateKey;
import java.time.LocalDate;

/**
 * Herramienta del proveedor (se usa SOLO en la compu del proveedor).
 *
 *   claves                 Crea el par de claves la primera vez.
 *                          La privada (clave-privada-licencia.txt) queda acá y NO se comparte.
 *                          La pública (src/main/resources/licencia-publica.txt) va dentro del programa.
 *
 *   permiso 30             Genera un permiso que vale 30 días (archivo licencia.firma).
 *   permiso siempre        Genera un permiso sin vencimiento.
 *
 * Se invoca desde "Generar permiso.bat". Sin la clave privada, nadie más puede
 * generar permisos, así que el sistema no se puede habilitar sin tu aprobación.
 */
public final class HerramientaLicencia {

	private static final Path CLAVE_PRIVADA = Path.of("clave-privada-licencia.txt");
	private static final Path CLAVE_PUBLICA = Path.of("src", "main", "resources", "licencia-publica.txt");

	private HerramientaLicencia() {
	}

	public static void main(String[] args) throws Exception {
		String accion = args.length > 0 ? args[0].toLowerCase() : "ayuda";
		switch (accion) {
			case "claves" -> crearClaves(args);
			case "permiso" -> generarPermiso(args);
			default -> ayuda();
		}
	}

	private static void crearClaves(String[] args) throws Exception {
		boolean forzar = args.length > 1 && args[1].equalsIgnoreCase("--forzar");
		if (Files.exists(CLAVE_PRIVADA) && !forzar) {
			System.out.println("Ya existe " + CLAVE_PRIVADA + ".");
			System.out.println("Si generás claves nuevas, los permisos ya entregados dejan de servir.");
			System.out.println("Para rehacerlas igual: Generar permiso.bat claves --forzar");
			return;
		}
		KeyPair par = Licencia.generarClaves();
		Files.writeString(CLAVE_PRIVADA, Licencia.exportar(par.getPrivate()) + System.lineSeparator(), StandardCharsets.UTF_8);
		Files.createDirectories(CLAVE_PUBLICA.getParent());
		Files.writeString(CLAVE_PUBLICA, Licencia.exportar(par.getPublic()) + System.lineSeparator(), StandardCharsets.UTF_8);
		System.out.println("Claves creadas.");
		System.out.println("  Privada (NO compartir, guardá una copia): " + CLAVE_PRIVADA.toAbsolutePath());
		System.out.println("  Pública (va dentro del programa):         " + CLAVE_PUBLICA.toAbsolutePath());
	}

	private static void generarPermiso(String[] args) throws Exception {
		if (!Files.exists(CLAVE_PRIVADA)) {
			System.out.println("Falta la clave privada (" + CLAVE_PRIVADA + ").");
			System.out.println("Generá las claves una vez con: Generar permiso.bat claves");
			System.exit(2);
			return;
		}
		if (args.length < 2) {
			System.out.println("Decime cuántos días vale el permiso, o \"siempre\".");
			System.out.println("Ejemplos:  permiso 30    ·    permiso siempre");
			System.exit(2);
			return;
		}
		PrivateKey privada = Licencia.leerPrivada(Files.readString(CLAVE_PRIVADA, StandardCharsets.UTF_8));

		String pedido = args[1].trim().toLowerCase();
		String valorVence;
		if (pedido.equals("siempre") || pedido.equals("para-siempre")) {
			valorVence = Permiso.SIEMPRE;
		} else {
			long dias;
			try {
				dias = Long.parseLong(pedido);
			} catch (NumberFormatException e) {
				System.out.println("No entendí \"" + pedido + "\". Poné un número de días o \"siempre\".");
				System.exit(2);
				return;
			}
			if (dias < 1) {
				System.out.println("Los días tienen que ser 1 o más.");
				System.exit(2);
				return;
			}
			valorVence = LocalDate.now().plusDays(dias).toString();
		}

		Path salida = Path.of(args.length > 2 ? args[2] : Permiso.ARCHIVO);
		Files.writeString(salida, Permiso.escribir(privada, valorVence), StandardCharsets.UTF_8);

		System.out.println("Permiso generado: " + salida.toAbsolutePath());
		if (valorVence.equals(Permiso.SIEMPRE)) {
			System.out.println("Vale: sin vencimiento.");
		} else {
			System.out.println("Vale hasta: " + valorVence + ".");
		}
		System.out.println("Copialo al pendrive y usalo con \"Habilitar.bat\" en la compu del súper.");
	}

	private static void ayuda() {
		System.out.println("Uso:");
		System.out.println("  claves              crea el par de claves (una sola vez)");
		System.out.println("  permiso <dias>      permiso por esa cantidad de días");
		System.out.println("  permiso siempre     permiso sin vencimiento");
	}

}
