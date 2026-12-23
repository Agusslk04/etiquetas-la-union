# =========================================================
#  Etiquetas La Unión · generar el permiso de uso (del proveedor)
#
#  La primera vez crea el par de claves (privada + pública). La privada queda
#  en esta compu (clave-privada-licencia.txt) y NO se comparte; con ella se
#  firman los permisos. Sin esa clave, nadie puede habilitar el sistema.
# =========================================================
param(
	[string]$Dias
)

$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
$clasesTool = 'target\classes\ar\com\launion\etiquetas\licencia\HerramientaLicencia.class'

function Escribir([string]$t, [string]$c = 'Gray') { Write-Host $t -ForegroundColor $c }

Push-Location $raiz
try {
	# Compila las clases si hacen falta (para usar la herramienta)
	if (-not (Test-Path $clasesTool)) {
		Escribir 'Preparando la herramienta (puede tardar un minuto)...' 'Yellow'
		& (Join-Path $raiz 'mvnw.cmd') -q -DskipTests compile
		if ($LASTEXITCODE -ne 0) { throw 'No se pudo compilar la herramienta.' }
	}

	$java = (Get-Command java -ErrorAction Stop).Source
	$cp = Join-Path $raiz 'target\classes'
	$tool = 'ar.com.launion.etiquetas.licencia.HerramientaLicencia'

	# Solo generar las claves y salir
	if ($Dias -and $Dias.Trim().ToLower() -eq 'claves') {
		& $java -cp $cp $tool claves
		return
	}

	# Primera vez: crear las claves
	$primeraVez = -not (Test-Path (Join-Path $raiz 'clave-privada-licencia.txt'))
	if ($primeraVez) {
		& $java -cp $cp $tool claves
		Escribir ''
		Escribir 'Se crearon las claves por primera vez.' 'Green'
		Escribir 'GUARDA UNA COPIA de clave-privada-licencia.txt en un lugar seguro (sin esa clave no podes generar mas permisos).' 'Yellow'
		Escribir 'Ademas, compila y actualiza el sistema (commit/push) para que tome la clave publica nueva.' 'Yellow'
		Escribir ''
	}

	if (-not $Dias) {
		Escribir ''
		Escribir 'Cuantos dias vale el permiso?  Escribi un numero (ej: 30)  o la palabra  siempre' 'Cyan'
		$Dias = Read-Host 'Dias'
	}

	& $java -cp $cp $tool permiso $Dias
	if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

	Escribir ''
	Escribir 'Siguiente paso:' 'Cyan'
	Escribir '  1) Copia el archivo "licencia.firma" (de esta carpeta) a un pendrive.' 'Gray'
	Escribir '  2) En la compu del super, pegalo en la carpeta del sistema.' 'Gray'
	Escribir '  3) Ejecuta "Habilitar.bat".' 'Gray'
} finally {
	Pop-Location
}
