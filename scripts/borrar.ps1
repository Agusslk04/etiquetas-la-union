# =========================================================
#  Etiquetas La Unión · BORRAR TODO el sistema de esta compu
#
#  Saca la tarea de Windows, borra la base de datos y la carpeta del sistema.
#  Antes hace una copia de respaldo (por las dudas) fuera de la carpeta.
#  Se usa desde "Borrar todo.bat" (como administrador).
# =========================================================
param(
	[switch]$ConRespaldo = $true
)

$ErrorActionPreference = 'Continue'
[Console]::OutputEncoding = [Text.Encoding]::UTF8

$raiz    = Split-Path -Parent $PSScriptRoot
$tarea   = 'Etiquetas La Union'
$carpeta = Join-Path $raiz 'sistema'
$puerto  = 8081
$reglaFirewall = 'Etiquetas La Union (8081)'
$fecha   = Get-Date -Format 'yyyyMMdd-HHmm'

function Escribir([string]$t, [string]$c = 'Gray') { Write-Host $t -ForegroundColor $c }
function Paso([string]$t) { Escribir ''; Escribir $t 'Cyan' }

Escribir ''
Escribir '  BORRAR TODO el sistema de etiquetas de esta compu' 'Red'
Escribir '  =================================================' 'Red'

# ---------- Datos de la base (de application.properties) ----------
function Datos-Base {
	$propsPath = Join-Path $raiz 'src\main\resources\application.properties'
	if (-not (Test-Path $propsPath)) { return $null }
	$props = Get-Content $propsPath -Raw
	$url = [regex]::Match($props, '(?m)^spring\.datasource\.url=jdbc:postgresql://([^:/\s]+)(?::(\d+))?/([^?\s]+)')
	if (-not $url.Success) { return $null }
	[pscustomobject]@{
		Servidor = $url.Groups[1].Value
		Puerto   = if ($url.Groups[2].Success) { $url.Groups[2].Value } else { '5432' }
		Base     = $url.Groups[3].Value
		Usuario  = ([regex]::Match($props, '(?m)^spring\.datasource\.username=(.*)$').Groups[1].Value.Trim())
		Clave    = ([regex]::Match($props, '(?m)^spring\.datasource\.password=(.*)$').Groups[1].Value.Trim())
	}
}

function Buscar-Exe([string]$nombre) {
	$p = Get-ChildItem "$env:ProgramFiles\PostgreSQL\*\bin\$nombre" -ErrorAction SilentlyContinue |
		Sort-Object { [int]($_.Directory.Parent.Name -replace '[^\d]', '') } -Descending |
		Select-Object -First 1 -ExpandProperty FullName
	if (-not $p) { $p = Get-Command $nombre -ErrorAction SilentlyContinue | Select-Object -First 1 -ExpandProperty Source }
	return $p
}

$db = Datos-Base

# ---------- 1. Respaldo (fuera de la carpeta que se borra) ----------
if ($ConRespaldo -and $db) {
	Paso '1/4  Copia de respaldo de los datos...'
	$pgDump = Buscar-Exe 'pg_dump.exe'
	if ($pgDump) {
		$escritorio = [Environment]::GetFolderPath('DesktopDirectory')
		if (-not $escritorio) { $escritorio = $env:SystemDrive + '\' }
		$archivo = Join-Path $escritorio ("$($db.Base)-FINAL-$fecha.dump")
		$env:PGPASSWORD = $db.Clave
		& $pgDump -h $db.Servidor -p $db.Puerto -U $db.Usuario -F c -f $archivo $db.Base 2>$null
		$ok = $LASTEXITCODE -eq 0 -and (Test-Path $archivo) -and (Get-Item $archivo).Length -gt 0
		Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
		if ($ok) {
			Escribir "Respaldo guardado en: $archivo" 'Green'
		} else {
			Remove-Item $archivo -ErrorAction SilentlyContinue
			Escribir 'No se pudo respaldar (¿PostgreSQL apagado?).' 'Yellow'
			$r = Read-Host '¿Borrar igual, sin respaldo? (S/N)'
			if ($r -notmatch '^\s*[sS]') { Escribir 'Cancelado. No se borró nada.' 'Yellow'; exit 1 }
		}
	} else {
		Escribir 'No encontré pg_dump; sigo sin respaldo.' 'Yellow'
	}
} else {
	Paso '1/4  Sin respaldo (a pedido).'
}

# ---------- 2. Sacar del inicio de Windows y apagar ----------
Paso '2/4  Quitando del inicio de Windows y apagando...'
$t = Get-ScheduledTask -TaskName $tarea -ErrorAction SilentlyContinue
if ($t) {
	Stop-ScheduledTask -TaskName $tarea -ErrorAction SilentlyContinue
	Unregister-ScheduledTask -TaskName $tarea -Confirm:$false -ErrorAction SilentlyContinue
	Escribir 'Tarea de Windows eliminada.' 'Green'
} else {
	Escribir 'No había tarea de Windows.' 'Gray'
}
# Cerrar el proceso que use el puerto
$proc = Get-NetTCPConnection -LocalPort $puerto -State Listen -ErrorAction SilentlyContinue |
	Select-Object -ExpandProperty OwningProcess -First 1
if ($proc) { Stop-Process -Id $proc -Force -ErrorAction SilentlyContinue; Start-Sleep -Seconds 2 }
# Sacar la regla del Firewall
if (Get-NetFirewallRule -DisplayName $reglaFirewall -ErrorAction SilentlyContinue) {
	Remove-NetFirewallRule -DisplayName $reglaFirewall -ErrorAction SilentlyContinue
	Escribir 'Regla del Firewall eliminada.' 'Green'
}

# ---------- 3. Borrar la base de datos ----------
Paso '3/4  Borrando la base de datos...'
if ($db) {
	$psql = Buscar-Exe 'psql.exe'
	if ($psql) {
		$env:PGPASSWORD = $db.Clave
		# Cortar las conexiones abiertas y borrar la base
		& $psql -h $db.Servidor -p $db.Puerto -U $db.Usuario -d postgres -q -c `
			"SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname='$($db.Base)' AND pid<>pg_backend_pid();" 2>$null | Out-Null
		& $psql -h $db.Servidor -p $db.Puerto -U $db.Usuario -d postgres -q -c "DROP DATABASE IF EXISTS ""$($db.Base)"";" 2>$null
		$borrada = $LASTEXITCODE -eq 0
		Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
		if ($borrada) { Escribir "Base '$($db.Base)' borrada." 'Green' }
		else { Escribir "No se pudo borrar la base '$($db.Base)' (¿PostgreSQL apagado?). Podés borrarla a mano después." 'Yellow' }
	} else {
		Escribir 'No encontré psql; la base NO se borró. Borrala a mano desde PostgreSQL.' 'Yellow'
	}
} else {
	Escribir 'No pude leer los datos de la base; no se borró.' 'Yellow'
}

# ---------- 4. Borrar la carpeta del sistema ----------
Paso '4/4  Borrando los archivos...'
Remove-Item $carpeta -Recurse -Force -ErrorAction SilentlyContinue
# La carpeta del proyecto se borra sola unos segundos despues (este script vive adentro)
$cmd = "/c timeout /t 3 /nobreak >nul & rmdir /s /q ""$raiz"""
Start-Process -FilePath $env:ComSpec -ArgumentList $cmd -WindowStyle Hidden

Escribir ''
Escribir '  LISTO: el sistema se borró por completo de esta compu.' 'Green'
if ($ConRespaldo -and $db) { Escribir '  (Si hiciste respaldo, quedó en el Escritorio.)' 'Gray' }
Escribir "  La carpeta $raiz se termina de borrar en unos segundos." 'Gray'
Escribir '  PostgreSQL, Java y Git siguen instalados (no son de este sistema).' 'Gray'
Escribir ''
