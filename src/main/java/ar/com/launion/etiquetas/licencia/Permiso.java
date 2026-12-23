package ar.com.launion.etiquetas.licencia;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * El permiso de uso: hasta cuándo el sistema puede funcionar.
 *
 * Se guarda en un archivo de texto (licencia.firma) con esta forma:
 *
 *     vence=2027-01-31
 *     firma=&lt;firma en Base64 de la línea "vence=2027-01-31"&gt;
 *
 * "vence=siempre" es un permiso sin vencimiento. La firma la hace el proveedor
 * con su clave privada; el sistema la verifica con la clave pública.
 */
public final class Permiso {

	/** Nombre del archivo del permiso (en la carpeta donde corre el sistema). */
	public static final String ARCHIVO = "licencia.firma";

	public static final String SIEMPRE = "siempre";

	private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

	/** En qué estado está el permiso. Solo ACTIVO deja usar el sistema. */
	public enum Estado {
		ACTIVO,       // permiso válido y vigente
		SIN_PERMISO,  // no hay archivo de permiso
		INVALIDO,     // el archivo está roto o la firma no corresponde
		VENCIDO       // la firma es correcta pero la fecha ya pasó
	}

	private final Estado estado;
	private final LocalDate vence; // null si es "para siempre" o si no hay fecha

	private Permiso(Estado estado, LocalDate vence) {
		this.estado = estado;
		this.vence = vence;
	}

	public Estado getEstado() {
		return estado;
	}

	public LocalDate getVence() {
		return vence;
	}

	public boolean isActivo() {
		return estado == Estado.ACTIVO;
	}

	public boolean isParaSiempre() {
		return estado == Estado.ACTIVO && vence == null;
	}

	/** El texto exacto que se firma para un vencimiento dado ("siempre" o una fecha ISO). */
	public static String textoFirmado(String valorVence) {
		return "vence=" + valorVence;
	}

	/** Arma el contenido completo del archivo de permiso, ya firmado. */
	public static String escribir(PrivateKey privada, String valorVence) {
		String firma = Licencia.firmar(privada, textoFirmado(valorVence));
		return "# Permiso de uso de Etiquetas La Union - NO editar ni copiar a mano\n"
				+ "vence=" + valorVence + "\n"
				+ "firma=" + firma + "\n";
	}

	/** Lee y verifica el contenido de un archivo de permiso contra la clave pública. */
	public static Permiso leer(String contenido, PublicKey publica) {
		if (contenido == null || contenido.isBlank()) {
			return new Permiso(Estado.SIN_PERMISO, null);
		}
		String valor = null;
		String firma = null;
		for (String linea : contenido.split("\\r?\\n")) {
			String l = linea.trim();
			if (l.startsWith("#") || l.isEmpty()) {
				continue;
			}
			int igual = l.indexOf('=');
			if (igual < 0) {
				continue;
			}
			String clave = l.substring(0, igual).trim();
			String dato = l.substring(igual + 1).trim();
			if (clave.equals("vence")) {
				valor = dato;
			} else if (clave.equals("firma")) {
				firma = dato;
			}
		}
		if (valor == null || firma == null) {
			return new Permiso(Estado.INVALIDO, null);
		}
		if (!Licencia.verificar(publica, textoFirmado(valor), firma)) {
			return new Permiso(Estado.INVALIDO, null);
		}
		if (SIEMPRE.equalsIgnoreCase(valor)) {
			return new Permiso(Estado.ACTIVO, null);
		}
		LocalDate vence;
		try {
			vence = LocalDate.parse(valor); // ISO: yyyy-MM-dd
		} catch (Exception e) {
			return new Permiso(Estado.INVALIDO, null);
		}
		// El permiso vale hasta el final del día que vence
		if (LocalDate.now().isAfter(vence)) {
			return new Permiso(Estado.VENCIDO, vence);
		}
		return new Permiso(Estado.ACTIVO, vence);
	}

	/** El vencimiento en formato dd/MM/yyyy, o "sin vencimiento". */
	public String venceTexto() {
		return vence == null ? "sin vencimiento" : vence.format(DIA);
	}

}
