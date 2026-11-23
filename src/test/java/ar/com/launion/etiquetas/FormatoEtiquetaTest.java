package ar.com.launion.etiquetas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ar.com.launion.etiquetas.util.FormatoEtiqueta;

class FormatoEtiquetaTest {

	@Test
	void reconoceElTamanioYPorDefectoEsElGrande() {
		assertEquals(FormatoEtiqueta.CHICA, FormatoEtiqueta.de("chica"));
		assertEquals(FormatoEtiqueta.CHICA, FormatoEtiqueta.de(" CHICA "));
		assertEquals(FormatoEtiqueta.MINI, FormatoEtiqueta.de("mini"));
		assertEquals(FormatoEtiqueta.OFERTA_A4, FormatoEtiqueta.de("oferta-a4"));
		assertEquals(FormatoEtiqueta.MEDIA_OFERTA, FormatoEtiqueta.de("media-oferta"));
		assertEquals(FormatoEtiqueta.MEDIA, FormatoEtiqueta.de("media"));
		assertEquals(FormatoEtiqueta.A4, FormatoEtiqueta.de("a4"));
		assertEquals(FormatoEtiqueta.SUPEROFERTA_A4, FormatoEtiqueta.de("superoferta-a4"));
		assertEquals(FormatoEtiqueta.MEDIA_SUPEROFERTA, FormatoEtiqueta.de("media-superoferta"));
		assertEquals(FormatoEtiqueta.OFERTAS_LOCAS_A4, FormatoEtiqueta.de("ofertas-locas-a4"));
		assertEquals(FormatoEtiqueta.MEDIA_OFERTAS_LOCAS, FormatoEtiqueta.de("media-ofertas-locas"));
		assertEquals(FormatoEtiqueta.GRANDE, FormatoEtiqueta.de("grande"));
		assertEquals(FormatoEtiqueta.GRANDE, FormatoEtiqueta.de(null));
		assertEquals(FormatoEtiqueta.GRANDE, FormatoEtiqueta.de("cualquier cosa"));
	}

	@Test
	void cuentaLasHojasA4() {
		// 13 x 8: 4 por hoja horizontal
		assertEquals(4, FormatoEtiqueta.GRANDE.getPorHoja());
		assertFalse(FormatoEtiqueta.GRANDE.isHojaVertical());
		assertEquals(498, FormatoEtiqueta.GRANDE.hojasPara(1989));

		// 9 x 5: 10 por hoja vertical (2 columnas x 5 filas)
		assertEquals(10, FormatoEtiqueta.MINI.getPorHoja());
		assertTrue(FormatoEtiqueta.MINI.isHojaVertical());
		assertEquals(199, FormatoEtiqueta.MINI.hojasPara(1989));

		// 6,5 x 3: 27 por hoja vertical (3 columnas x 9 filas)
		assertEquals(27, FormatoEtiqueta.CHICA.getPorHoja());
		assertTrue(FormatoEtiqueta.CHICA.isHojaVertical());
		assertEquals(1, FormatoEtiqueta.CHICA.hojasPara(27));
		assertEquals(2, FormatoEtiqueta.CHICA.hojasPara(28));
		assertEquals(74, FormatoEtiqueta.CHICA.hojasPara(1989));

		// Carteles: A4 entero (horizontal) y media A4 (2 por hoja vertical; uno solo usa media hoja)
		assertEquals(3, FormatoEtiqueta.OFERTA_A4.hojasPara(3));
		assertFalse(FormatoEtiqueta.OFERTA_A4.isHojaVertical());
		assertEquals(1, FormatoEtiqueta.MEDIA.hojasPara(1));
		assertEquals(2, FormatoEtiqueta.MEDIA_OFERTA.hojasPara(3));
		assertTrue(FormatoEtiqueta.MEDIA.isHojaVertical());
		for (FormatoEtiqueta f : List.of(FormatoEtiqueta.A4, FormatoEtiqueta.SUPEROFERTA_A4, FormatoEtiqueta.OFERTAS_LOCAS_A4)) {
			assertEquals(1, f.getPorHoja());
			assertFalse(f.isHojaVertical());
			assertEquals(3, f.hojasPara(3));
		}
		assertEquals(2, FormatoEtiqueta.MEDIA_SUPEROFERTA.getPorHoja());
		assertTrue(FormatoEtiqueta.MEDIA_SUPEROFERTA.isHojaVertical());
		assertEquals(1, FormatoEtiqueta.MEDIA_SUPEROFERTA.hojasPara(2));
		assertEquals(2, FormatoEtiqueta.MEDIA_SUPEROFERTA.hojasPara(3));
		assertEquals(2, FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.getPorHoja());
		assertTrue(FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.isHojaVertical());
		assertEquals(1, FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.hojasPara(2));
		assertEquals(2, FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.hojasPara(3));
	}

	@Test
	void separaEtiquetasDeCarteles() {
		assertEquals(List.of(FormatoEtiqueta.GRANDE, FormatoEtiqueta.MINI, FormatoEtiqueta.CHICA), FormatoEtiqueta.grupo(false));
		assertEquals(List.of(FormatoEtiqueta.OFERTA_A4, FormatoEtiqueta.MEDIA_OFERTA,
				FormatoEtiqueta.A4, FormatoEtiqueta.MEDIA, FormatoEtiqueta.SUPEROFERTA_A4,
				FormatoEtiqueta.MEDIA_SUPEROFERTA, FormatoEtiqueta.OFERTAS_LOCAS_A4,
				FormatoEtiqueta.MEDIA_OFERTAS_LOCAS), FormatoEtiqueta.grupo(true));

		// Las dos medidas de cada diseño comparten fondo; los diseños tienen fondos distintos
		assertNull(FormatoEtiqueta.GRANDE.getFondo());
		assertEquals(FormatoEtiqueta.OFERTA_A4.getFondo(), FormatoEtiqueta.MEDIA_OFERTA.getFondo());
		assertFalse(FormatoEtiqueta.MEDIA.getFondo().equals(FormatoEtiqueta.OFERTA_A4.getFondo()));
		assertEquals(FormatoEtiqueta.MEDIA.getFondo(), FormatoEtiqueta.A4.getFondo());
		assertEquals(FormatoEtiqueta.SUPEROFERTA_A4.getFondo(), FormatoEtiqueta.MEDIA_SUPEROFERTA.getFondo());
		assertFalse(FormatoEtiqueta.SUPEROFERTA_A4.getFondo().equals(FormatoEtiqueta.OFERTA_A4.getFondo()));
		assertEquals("cartel cartel-a4 cartel-sin-titulo", FormatoEtiqueta.A4.getClases());
		assertEquals("cartel cartel-a4 cartel-superoferta", FormatoEtiqueta.SUPEROFERTA_A4.getClases());
		assertEquals("cartel cartel-media cartel-superoferta", FormatoEtiqueta.MEDIA_SUPEROFERTA.getClases());
		assertTrue(FormatoEtiqueta.SUPEROFERTA_A4.isSuperoferta());
		assertTrue(FormatoEtiqueta.MEDIA_SUPEROFERTA.isSuperoferta());
		assertFalse(FormatoEtiqueta.A4.isSuperoferta());
		assertFalse(FormatoEtiqueta.OFERTA_A4.isSuperoferta());
		assertEquals(FormatoEtiqueta.OFERTAS_LOCAS_A4.getFondo(), FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.getFondo());
		assertFalse(FormatoEtiqueta.OFERTAS_LOCAS_A4.getFondo().equals(FormatoEtiqueta.SUPEROFERTA_A4.getFondo()));
		assertEquals("cartel cartel-a4 cartel-ofertas-locas", FormatoEtiqueta.OFERTAS_LOCAS_A4.getClases());
		assertEquals("cartel cartel-media cartel-ofertas-locas", FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.getClases());
		for (FormatoEtiqueta f : FormatoEtiqueta.values()) {
			assertEquals(List.of(FormatoEtiqueta.SUPEROFERTA_A4, FormatoEtiqueta.MEDIA_SUPEROFERTA,
					FormatoEtiqueta.OFERTAS_LOCAS_A4, FormatoEtiqueta.MEDIA_OFERTAS_LOCAS).contains(f), f.isOfertaPorCantidad());
		}
	}

	@Test
	void describeLaCantidad() {
		assertEquals("1 etiqueta de 13 × 8 cm", FormatoEtiqueta.GRANDE.cantidad(1));
		assertEquals("12 etiquetas de 9 × 5 cm", FormatoEtiqueta.MINI.cantidad(12));
		assertEquals("1 etiqueta de 6,5 × 3 cm", FormatoEtiqueta.CHICA.cantidad(1));
		assertEquals("28 etiquetas de 6,5 × 3 cm", FormatoEtiqueta.CHICA.cantidad(28));
		assertEquals("1 cartel · A4 · Ofertas de fin de semana", FormatoEtiqueta.OFERTA_A4.cantidad(1));
		assertEquals("3 carteles · Media A4 · Sin título", FormatoEtiqueta.MEDIA.cantidad(3));
		assertEquals("1 cartel · A4 · Sin título", FormatoEtiqueta.A4.cantidad(1));
		assertEquals("1 cartel · A4 · Superoferta", FormatoEtiqueta.SUPEROFERTA_A4.cantidad(1));
		assertEquals("3 carteles · Media A4 · Superoferta", FormatoEtiqueta.MEDIA_SUPEROFERTA.cantidad(3));
		assertEquals("1 cartel · A4 · Ofertas locas", FormatoEtiqueta.OFERTAS_LOCAS_A4.cantidad(1));
		assertEquals("3 carteles · Media A4 · Ofertas locas", FormatoEtiqueta.MEDIA_OFERTAS_LOCAS.cantidad(3));
	}

}
