# Fondo Ofertas locas

Archivo: `src/main/resources/static/img/cartel-ofertas-locas.png`. Se usa en A4 horizontal completa (29,7 × 21 cm, uno por hoja) y media A4 (21 × 14,85 cm, dos por hoja A4 vertical).

Se preparó a partir de `Plantilla de ofertas locas del supermercado.png`, enviada por el usuario, con la herramienta integrada ImageGen. Se retiraron el nombre de ejemplo y el símbolo de moneda fijo, conservando el diseño. El original no se modificó.

El sistema coloca el nombre en negro sobre blanco y el precio en negro sobre rojo. El campo «Unidades de la oferta» conserva el comportamiento de Superoferta: 1 muestra solo el precio; de 2 a 99 agrega la cantidad y «×». El precio ingresado es el total de la oferta. Ambos tamaños comparten el fondo y el ajuste automático de texto.

## Prompt utilizado

> Use case: precise-object-edit. Asset type: reusable A4 landscape supermarket print background. Input image 1 is the edit target. Remove ONLY the black placeholder text 'NOMBRE DEL PRODUCTO' inside the narrow white rounded product-name panel with its red border, and the white '$' symbol inside the large red price panel below it. Reconstruct clean seamless blank white and red panel interiors respectively, preserving their exact gradients, gloss, rounded borders and yellow outer trim. Both panels must be completely empty, to receive dynamic product and price text from software. Preserve everything else as closely as possible: LA UNIÓN SUPERMERCADO logo and text, OFERTAS LOCAS title, PRECIOS INSUPERABLES banner, all decorative rays, dots, shapes, colors, gradients, panel positions and sizes. Keep the complete original landscape A4 composition and aspect ratio edge to edge. No cropping, no new text, no currency symbols, no added objects, no redesign. Clean high-resolution print-quality output.
