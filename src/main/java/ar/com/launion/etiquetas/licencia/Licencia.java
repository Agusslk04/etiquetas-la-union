package ar.com.launion.etiquetas.licencia;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * Firma y verificación del permiso de uso.
 *
 * Usa Ed25519 (firma digital): hay una clave PRIVADA, que queda solo en la
 * compu del proveedor y sirve para FIRMAR permisos, y una clave PÚBLICA, que
 * viaja dentro del programa y solo sirve para VERIFICAR. Con la pública no se
 * puede fabricar un permiso: aunque el código sea público, nadie puede
 * habilitar el sistema sin la clave privada.
 */
public final class Licencia {

	private static final String ALGORITMO = "Ed25519";

	private Licencia() {
	}

	/** Genera un par de claves nuevo (privada para firmar, pública para verificar). */
	public static KeyPair generarClaves() {
		try {
			return KeyPairGenerator.getInstance(ALGORITMO).generateKeyPair();
		} catch (Exception e) {
			throw new IllegalStateException("No se pudieron generar las claves: " + e.getMessage(), e);
		}
	}

	/** Firma un texto con la clave privada y devuelve la firma en Base64. */
	public static String firmar(PrivateKey privada, String texto) {
		try {
			Signature firma = Signature.getInstance(ALGORITMO);
			firma.initSign(privada);
			firma.update(texto.getBytes(StandardCharsets.UTF_8));
			return Base64.getEncoder().encodeToString(firma.sign());
		} catch (Exception e) {
			throw new IllegalStateException("No se pudo firmar: " + e.getMessage(), e);
		}
	}

	/** Verifica que la firma (Base64) corresponda a ese texto y a esa clave pública. */
	public static boolean verificar(PublicKey publica, String texto, String firmaBase64) {
		try {
			Signature firma = Signature.getInstance(ALGORITMO);
			firma.initVerify(publica);
			firma.update(texto.getBytes(StandardCharsets.UTF_8));
			return firma.verify(Base64.getDecoder().decode(firmaBase64));
		} catch (Exception e) {
			return false;
		}
	}

	public static String exportar(PublicKey publica) {
		return Base64.getEncoder().encodeToString(publica.getEncoded());
	}

	public static String exportar(PrivateKey privada) {
		return Base64.getEncoder().encodeToString(privada.getEncoded());
	}

	public static PublicKey leerPublica(String base64) {
		try {
			byte[] bytes = Base64.getDecoder().decode(base64.trim());
			return KeyFactory.getInstance(ALGORITMO).generatePublic(new X509EncodedKeySpec(bytes));
		} catch (Exception e) {
			throw new IllegalArgumentException("Clave pública inválida: " + e.getMessage(), e);
		}
	}

	public static PrivateKey leerPrivada(String base64) {
		try {
			byte[] bytes = Base64.getDecoder().decode(base64.trim());
			return KeyFactory.getInstance(ALGORITMO).generatePrivate(new PKCS8EncodedKeySpec(bytes));
		} catch (Exception e) {
			throw new IllegalArgumentException("Clave privada inválida: " + e.getMessage(), e);
		}
	}

}
