$ErrorActionPreference = "Stop"

docker compose up -d --wait

$mvn = "mvn"
if (-not (Get-Command $mvn -ErrorAction SilentlyContinue)) {
    $mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
}

$services = @(
    @{ Name = "game";          Pom = "..\game\pom.xml";           Args = "g1 localhost 7070 http://localhost:8500" },
    @{ Name = "auth-service";  Pom = "..\auth-service\pom.xml";   Args = "as1 localhost 7071 http://localhost:8500" },
    @{ Name = "player-service";Pom = "..\player-service\pom.xml"; Args = "ps1 localhost 7072 http://localhost:8500" },
    @{ Name = "match-service"; Pom = "..\match-service\pom.xml";  Args = "ms1 localhost 7073 http://localhost:8500" }
)

foreach ($svc in $services) {
    Write-Host "Starting $($svc.Name)..."
    Start-Process -NoNewWindow -FilePath $mvn -ArgumentList "-f", $svc.Pom, "compile", "exec:java", "-Dexec.mainClass=software.ulpgc.chess.Main", "`"-Dexec.args=$($svc.Args)`""
}

Write-Host "Todos los servicios lanzados. Comprueba http://localhost:8500/ui/dc1/services"
