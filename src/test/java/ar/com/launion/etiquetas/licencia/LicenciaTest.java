package ar.com.launion.etiquetas.licencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LicenciaTest {

	@Test
	void unaFirmaSoloValeConSuClavePublica() {
		KeyPair par = Licencia.generarClaves();
		KeyPair otro = Licencia.generarClaves();
		String texto = "vence=2027-01-31";

		String firma = Licencia.firmar(par.getPrivate(), texto);

		assertTrue(Licencia.verificar(par.getPublic(), texto, firma), "la firma válida tiene que verificar");
		assertFalse(Licencia.verificar(par.getPublic(), "vence=2099-01-01", firma), "no sirve para otro texto");
		assertFalse(Licencia.verificar(otro.getPublic(), texto, firma), "no sirve con otra clave");
	}

	@Test
	void lasClavesSeExportanYSeVuelvenALeer() {
		KeyPair par = Licencia.generarClaves();
		var publica = Licencia.leerPublica(Licencia.exportar(par.getPublic()));
		var privada = Licencia.leerPrivada(Licencia.exportar(par.getPrivate()));
		String firma = Licencia.firmar(privada, "vence=siempre");
		assertTrue(Licencia.verificar(publica, "vence=siempre", firma));
	}

	@Test
	void permisoParaSiempreQuedaActivo() {
		KeyPair par = Licencia.generarClaves();
		Permiso p = Permiso.leer(Permiso.escribir(par.getPrivate(), Permiso.SIEMPRE), par.getPublic());
		assertEquals(Permiso.Estado.ACTIVO, p.getEstado());
		assertTrue(p.isParaSiempre());
		assertEquals("sin vencimiento", p.venceTexto());
	}

	@Test
	void permisoConFechaFuturaEstaActivoYConFechaPasadaVence() {
		KeyPair par = Licencia.generarClaves();

		String futura = LocalDate.now().plusDays(10).toString();
		Permiso vigente = Permiso.leer(Permiso.escribir(par.getPrivate(), futura), par.getPublic());
		assertEquals(Permiso.Estado.ACTIVO, vigente.getEstado());
		assertTrue(vigente.isActivo());

		String pasada = LocalDate.now().minusDays(1).toString();
		Permiso vencido = Permiso.leer(Permiso.escribir(par.getPrivate(), pasada), par.getPublic());
		assertEquals(Permiso.Estado.VENCIDO, vencido.getEstado());
		assertFalse(vencido.isActivo());
	}

	@Test
	void sinArchivoNoHayPermisoYUnArchivoAdulteradoEsInvalido() {
		KeyPair par = Licencia.generarClaves();
		assertEquals(Permiso.Estado.SIN_PERMISO, Permiso.leer(null, par.getPublic()).getEstado());
		assertEquals(Permiso.Estado.SIN_PERMISO, Permiso.leer("   ", par.getPublic()).getEstado());

		// Alguien cambia la fecha a mano pero la firma sigue siendo la vieja → inválido
		String permiso = Permiso.escribir(par.getPrivate(), LocalDate.now().plusDays(5).toString());
		String adulterado = permiso.replace("vence=" + LocalDate.now().plusDays(5), "vence=2099-12-31");
		assertEquals(Permiso.Estado.INVALIDO, Permiso.leer(adulterado, par.getPublic()).getEstado());

		assertEquals(Permiso.Estado.INVALIDO, Permiso.leer("vence=2099-01-01\nfirma=basura", par.getPublic()).getEstado());
	}

	@Test
	void elControlLeeElPermisoDeLaCarpeta(@TempDir Path carpeta) throws Exception {
		KeyPair par = Licencia.generarClaves();

		// Sin archivo todavía: bloqueado
		ControlLicencia control = new ControlLicencia(par.getPublic(), carpeta);
		assertEquals(Permiso.Estado.SIN_PERMISO, control.estado().getEstado());
		assertFalse(control.estado().isActivo());

		// Aparece un permiso válido: habilitado (se relee porque cambió el archivo)
		Files.writeString(carpeta.resolve(Permiso.ARCHIVO), Permiso.escribir(par.getPrivate(), Permiso.SIEMPRE),
				StandardCharsets.UTF_8);
		assertTrue(control.estado().isActivo());

		// Se borra el permiso (bloquear): vuelve a quedar bloqueado
		Files.delete(carpeta.resolve(Permiso.ARCHIVO));
		assertFalse(control.estado().isActivo());
	}

	@Test
	void sinClavePublicaElSistemaQuedaBloqueado(@TempDir Path carpeta) throws Exception {
		KeyPair par = Licencia.generarClaves();
		Files.writeString(carpeta.resolve(Permiso.ARCHIVO), Permiso.escribir(par.getPrivate(), Permiso.SIEMPRE),
				StandardCharsets.UTF_8);
		// Si el programa no tiene clave pública, no puede verificar nada: no se habilita
		ControlLicencia control = new ControlLicencia(null, carpeta);
		assertFalse(control.estado().isActivo());
	}

	@Test
	void elFiltroDejaPasarSoloConPermisoActivo(@TempDir Path carpeta) throws Exception {
		KeyPair par = Licencia.generarClaves();
		ControlLicencia control = new ControlLicencia(par.getPublic(), carpeta);
		FiltroBloqueo filtro = new FiltroBloqueo(control);

		// Bloqueado: responde 503 y NO sigue la cadena
		var pedido = new org.springframework.mock.web.MockHttpServletRequest("GET", "/");
		var respuesta = new org.springframework.mock.web.MockHttpServletResponse();
		boolean[] siguio = { false };
		filtro.doFilter(pedido, respuesta, (req, res) -> siguio[0] = true);
		assertEquals(503, respuesta.getStatus());
		assertFalse(siguio[0], "sin permiso no tiene que llegar al sistema");
		assertTrue(respuesta.getContentAsString().contains("Sistema detenido"));

		// Con permiso válido: deja pasar
		Files.writeString(carpeta.resolve(Permiso.ARCHIVO), Permiso.escribir(par.getPrivate(), Permiso.SIEMPRE),
				StandardCharsets.UTF_8);
		var pedido2 = new org.springframework.mock.web.MockHttpServletRequest("GET", "/");
		var respuesta2 = new org.springframework.mock.web.MockHttpServletResponse();
		boolean[] siguio2 = { false };
		filtro.doFilter(pedido2, respuesta2, (req, res) -> siguio2[0] = true);
		assertTrue(siguio2[0], "con permiso tiene que llegar al sistema");

		assertNull(null);
	}

}
