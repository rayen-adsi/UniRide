# Lance UniRide : base MySQL -> services SOAP -> API REST + interface (Tomcat 10.1)
# Usage :  powershell -ExecutionPolicy Bypass -File .\lancer-uniride.ps1
param(
    [int]$PortMySql = 3306,
    [string]$MotDePasse,
    [string]$Jdk    = "$env:USERPROFILE\.jdks\openjdk-21.0.2",
    [string]$Tomcat = "$env:USERPROFILE\Desktop\apache-tomcat-10.1.62-windows-x64\apache-tomcat-10.1.62",
    [string]$Maven  = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd",
    [string]$MySql  = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
)
$ErrorActionPreference = "Stop"
$racine = $PSScriptRoot

foreach ($c in "$Jdk\bin\java.exe", "$Tomcat\bin\bootstrap.jar", $Maven, $MySql) {
    if (-not (Test-Path $c)) { throw "Introuvable : $c" }
}
foreach ($p in 8080, 8081) {
    if (Get-NetTCPConnection -LocalPort $p -State Listen -ErrorAction SilentlyContinue) {
        throw "Le port $p est deja utilise. Arrete l'ancien serveur (IntelliJ, Tomcat...) puis relance."
    }
}
$env:JAVA_HOME = $Jdk

# 1. Base de donnees
if (-not $PSBoundParameters.ContainsKey('MotDePasse')) {
    $secret = Read-Host "Mot de passe MySQL (utilisateur root)" -AsSecureString
    $MotDePasse = (New-Object System.Net.NetworkCredential("", $secret)).Password
}
$env:MYSQL_PWD = $MotDePasse
$argsSql = "--default-character-set=utf8mb4", "-h127.0.0.1", "-P$PortMySql", "-uroot"
$existe = & $MySql @argsSql -N -e "SHOW DATABASES LIKE 'uniride'"
if ($LASTEXITCODE -ne 0) { throw "Connexion MySQL impossible (mot de passe ? service MySQL80 demarre ?)" }
$importer = -not $existe
if ($existe -and [Environment]::UserInteractive -and -not $PSBoundParameters.ContainsKey('MotDePasse')) {
    $importer = (Read-Host "La base 'uniride' existe. La reinitialiser (efface ses donnees) ? (o/N)") -eq "o"
}
if ($importer) {
    $sql = "$racine\database\uniride.sql" -replace '\\', '/'
    & $MySql @argsSql -e "source $sql"
    if ($LASTEXITCODE -ne 0) { throw "Echec de l'import de la base" }
    Write-Host "Base 'uniride' importee."
}
$env:MYSQL_PWD = $null

# 2. Compilation
Write-Host "Compilation..."
& $Maven -B -q -f "$racine\uniride-soap\pom.xml" compile dependency:build-classpath "-Dmdep.outputFile=target/cp.txt"
if ($LASTEXITCODE -ne 0) { throw "Echec de compilation uniride-soap" }
& $Maven -B -q -f "$racine\uniride-rest\pom.xml" clean package
if ($LASTEXITCODE -ne 0) { throw "Echec de compilation uniride-rest" }

# 3. Services SOAP, dans une fenetre separee.
# Lances avec java directement : avec "mvn exec:java", les SOAP Faults echouent (JAXB introuvable).
$cp = "$racine\uniride-soap\target\classes;" + (Get-Content "$racine\uniride-soap\target\cp.txt" -Raw).Trim()
$soap = Start-Process "$Jdk\bin\java.exe" -PassThru -WorkingDirectory "$racine\uniride-soap" `
    -ArgumentList "-Dfile.encoding=UTF-8 -cp `"$cp`" tn.fss.uniride.soap.serveur.ServeurSoap"

# 4. Tomcat avec un dossier de travail a part (l'installation Tomcat n'est pas modifiee)
$base = "$env:LOCALAPPDATA\UniRide\tomcat"
foreach ($d in "logs", "temp", "work", "webapps", "conf") { New-Item -ItemType Directory -Force "$base\$d" | Out-Null }
Copy-Item "$Tomcat\conf\*" "$base\conf" -Recurse -Force
# Ne pas ecrire les arguments (donc le mot de passe) dans le journal de Tomcat
(Get-Content "$base\conf\server.xml" -Raw) -replace 'org\.apache\.catalina\.startup\.VersionLoggerListener"', 'org.apache.catalina.startup.VersionLoggerListener" logArgs="false"' |
    Set-Content "$base\conf\server.xml" -Encoding ascii
if (Test-Path "$base\webapps\uniride") { Remove-Item "$base\webapps\uniride" -Recurse -Force }
Copy-Item "$racine\uniride-rest\target\uniride.war" "$base\webapps\uniride.war" -Force

Write-Host ""
Write-Host "Application : http://localhost:8080/uniride/   (comptes de demo : mot de passe uniride123)"
Write-Host "Attends le message 'Server startup', puis ouvre l'adresse. Ctrl+C pour arreter."
try {
    # Tomcat ecrit son journal sur la sortie d'erreur : ce n'est pas une erreur du script
    $ErrorActionPreference = "Continue"
    & "$Jdk\bin\java.exe" `
        "-Ddb.url=jdbc:mysql://127.0.0.1:$PortMySql/uniride?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Africa/Tunis&allowPublicKeyRetrieval=true" `
        "-Ddb.password=$MotDePasse" "-Dfile.encoding=UTF-8" "-Dcatalina.base=$base" "-Dcatalina.home=$Tomcat" `
        "-Djava.util.logging.manager=org.apache.juli.ClassLoaderLogManager" `
        "-Djava.util.logging.config.file=$base\conf\logging.properties" `
        "--add-opens=java.base/java.lang=ALL-UNNAMED" `
        -classpath "$Tomcat\bin\bootstrap.jar;$Tomcat\bin\tomcat-juli.jar" org.apache.catalina.startup.Bootstrap start
}
finally {
    if (-not $soap.HasExited) { Stop-Process -Id $soap.Id -Force }
}
