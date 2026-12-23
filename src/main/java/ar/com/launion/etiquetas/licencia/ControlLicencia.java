package ar.com.launion.etiquetas.licencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PublicKey;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * Decide si el sistema está habilitado. Lee el archivo de permiso
 * (licencia.firma) de la carpeta donde corre el sistema y lo verifica contra
 * la clave pública que viene adentro del programa.
 *
 * Sin un permiso válido y vigente, el sistema queda bloqueado: así nadie lo
 * puede usar sin la aprobación del proveedor (que es quien tiene la clave
 * privada para firmar permisos).
 */
@Component
public class ControlLicencia {

	private static final Logger log = LoggerFactory.getLogger(ControlLicencia.class);
	private static final String CLAVE_PUBLICA = "licencia-publica.txt";
	private static final long REFRESCO_MS = 10_000;

	private final PublicKey publica;
	private final Path archivo;

	private Permiso cache;
	private long leidoEn;
	private long archivoModificado;

	@Autowired
	public ControlLicencia(@Value("${etiquetas.licencia.dir:}") String carpeta) {
		this(cargarClavePublica(), carpetaDe(carpeta));
	}

	ControlLicencia(PublicKey publica, Path carpeta) {
		this.publica = publica;
		this.archivo = carpeta.resolve(Permiso.ARCHIVO);
		if (publica == null) {
			log.error("No se pudo leer la clave pública del permiso ({}). El sistema queda bloqueado.", CLAVE_PUBLICA);
		}
		log.info("Permiso de uso: se controla el archivo {}", this.archivo.toAbsolutePath());
	}

	/** Estado actual del permiso (se relee del disco cada tanto). */
	public synchronized Permiso estado() {
		long ahora = System.currentTimeMillis();
		long modificado = modificado();
		if (cache == null || ahora - leidoEn > REFRESCO_MS || modificado != archivoModificado) {
			cache = calcular();
			leidoEn = ahora;
			archivoModificado = modificado;
		}
		return cache;
	}

	private Permiso calcular() {
		// Sin clave pública no se puede verificar nada: bloqueado.
		if (publica == null) {
			return Permiso.leer("vence=roto", SIEMPRE_FALSA);
		}
		String contenido = null;
		if (Files.isReadable(archivo)) {
			try {
				contenido = Files.readString(archivo, StandardCharsets.UTF_8);
			} catch (IOException e) {
				log.warn("No se pudo leer el permiso: {}", e.getMessage());
			}
		}
		return Permiso.leer(contenido, publica);
	}

	private long modificado() {
		try {
			return Files.isReadable(archivo) ? Files.getLastModifiedTime(archivo).toMillis() : 0L;
		} catch (IOException e) {
			return 0L;
		}
	}

	private static Path carpetaDe(String carpeta) {
		if (carpeta != null && !carpeta.isBlank()) {
			return Path.of(carpeta.trim());
		}
		return Path.of(System.getProperty("user.dir", "."));
	}

	private static PublicKey cargarClavePublica() {
		try {
			ClassPathResource recurso = new ClassPathResource(CLAVE_PUBLICA);
			if (!recurso.exists()) {
				return null;
			}
			String base64 = new String(recurso.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
			return base64.isEmpty() ? null : Licencia.leerPublica(base64);
		} catch (Exception e) {
			return null;
		}
	}

	// Clave pública que no corresponde a ninguna firma: fuerza INVALIDO cuando falta la verdadera.
	private static final PublicKey SIEMPRE_FALSA = Licencia.generarClaves().getPublic();

}
