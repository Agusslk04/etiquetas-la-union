package ar.com.launion.etiquetas.licencia;

import java.io.IOException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Corta TODO el sistema cuando no hay un permiso válido y vigente: muestra una
 * pantalla de "Sistema detenido" en lugar de las páginas. Es lo primero que se
 * ejecuta en cada pedido, así no se puede ver ni imprimir nada sin permiso.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class FiltroBloqueo extends OncePerRequestFilter {

	private final ControlLicencia control;

	public FiltroBloqueo(ControlLicencia control) {
		this.control = control;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest pedido, HttpServletResponse respuesta, FilterChain cadena)
			throws ServletException, IOException {
		Permiso permiso = control.estado();
		if (permiso.isActivo()) {
			cadena.doFilter(pedido, respuesta);
			return;
		}
		respuesta.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE); // 503
		respuesta.setContentType("text/html; charset=UTF-8");
		respuesta.setHeader("Cache-Control", "no-store");
		respuesta.getWriter().write(pagina(permiso));
	}

	private static String pagina(Permiso permiso) {
		String detalle;
		if (permiso.getEstado() == Permiso.Estado.VENCIDO) {
			detalle = "El permiso de uso venció el " + permiso.venceTexto() + ".";
		} else {
			detalle = "El sistema está temporalmente fuera de servicio.";
		}
		return """
				<!DOCTYPE html>
				<html lang="es">
				<head>
					<meta charset="UTF-8">
					<meta name="viewport" content="width=device-width, initial-scale=1">
					<title>Sistema detenido · Etiquetas La Unión</title>
					<style>
						* { box-sizing: border-box; }
						body {
							margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center;
							padding: 24px; background: #FFF8EE;
							font-family: 'Segoe UI', system-ui, Arial, sans-serif; color: #273172;
						}
						.caja {
							max-width: 520px; width: 100%; text-align: center; background: #fff;
							border: 3px solid #ED672B; border-radius: 20px; padding: 40px 32px;
							box-shadow: 0 20px 50px rgba(39, 49, 114, .14);
						}
						.marca { font-size: 26px; font-weight: 800; letter-spacing: -.01em; }
						.marca span { color: #ED672B; }
						.candado { font-size: 56px; margin: 18px 0 6px; }
						h1 { font-size: 26px; margin: 6px 0 10px; }
						p { font-size: 17px; line-height: 1.5; margin: 8px 0; }
						.detalle { color: #ED672B; font-weight: 700; }
						.pie { margin-top: 22px; font-size: 14px; color: #6b7280; }
					</style>
				</head>
				<body>
					<div class="caja">
						<div class="marca">LA <span>UNIÓN</span></div>
						<div class="candado">🔒</div>
						<h1>Sistema detenido</h1>
						<p class="detalle">__DETALLE__</p>
						<p>Comunicate con el proveedor para volver a habilitarlo.</p>
						<p class="pie">Los productos y los datos están guardados.</p>
					</div>
				</body>
				</html>
				""".replace("__DETALLE__", escapar(detalle));
	}

	private static String escapar(String texto) {
		return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

}
