<#
.SYNOPSIS
    Uploads an already-built Spring Boot JAR to the VPS over SSH key auth
    and activates it atomically with health check + auto-rollback.

.EXAMPLE
    .\scripts\deploy.ps1
    .\scripts\deploy.ps1 -Jar .\target\ecommerce-0.0.1-SNAPSHOT.jar
    .\scripts\deploy.ps1 -Project atrastones -Component backend -Port 8081
#>
[CmdletBinding()]
param(
    [string]$HostAlias  = "atrastones-vps",
    [string]$Project    = "atrastones",
    [string]$Component  = "backend",
    [string]$Jar        = "",
    [int]$Port          = 0,
    [string]$HealthPath = "/actuator/health"
)

$ErrorActionPreference = "Stop"

# 1. Locate the pre-built JAR (no build step — build manually first with .\mvnw.cmd clean package -DskipTests)
if ([string]::IsNullOrWhiteSpace($Jar)) {
    $candidates = Get-ChildItem -Path "target" -Filter "*.jar" -File -ErrorAction SilentlyContinue |
        Where-Object { $_.Name -notlike "*-plain.jar" -and $_.Name -notlike "*.original" } |
        Sort-Object LastWriteTime -Descending

    if (-not $candidates) {
        Write-Error "No built JAR found in target\. Build first (e.g. .\mvnw.cmd clean package -DskipTests) or pass -Jar <path>."
        exit 1
    }
    $JarFile = $candidates[0]
} else {
    if (-not (Test-Path $Jar)) {
        Write-Error "JAR file not found: $Jar"
        exit 1
    }
    $JarFile = Get-Item $Jar
}

# 2. Build a unique release filename (<component>-<timestamp>-<gitsha>.jar)
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$gitSha = (git rev-parse --short HEAD 2>$null)
if (-not $gitSha) { $gitSha = "local" }
$remoteJarName = "$Component-$timestamp-$gitSha.jar"
$remotePath = "/srv/$Project/$Component/releases/$remoteJarName"

Write-Host "==> Uploading $($JarFile.Name) -> ${HostAlias}:${remotePath}" -ForegroundColor Cyan
scp -o BatchMode=yes "$($JarFile.FullName)" "${HostAlias}:${remotePath}"
if ($LASTEXITCODE -ne 0) {
    Write-Error "Upload failed. Check SSH key config for '$HostAlias' and ensure setup-service.sh has been run."
    exit 1
}

# 3. Activate release remotely with health check and automatic rollback
$portArg = if ($Port -gt 0) { "$Port" } else { "" }
$remoteCmd = "sudo /srv/scripts/deploy-jar.sh '$Project' '$Component' '$remoteJarName' '$portArg' '$HealthPath'"

Write-Host "==> Activating release on $HostAlias..." -ForegroundColor Cyan
ssh -o BatchMode=yes $HostAlias $remoteCmd
if ($LASTEXITCODE -ne 0) {
    Write-Error "Remote deployment failed (automatic rollback was triggered if a previous release existed)."
    exit 1
}

Write-Host "==> Done! Deployed $remoteJarName to $Project-$Component." -ForegroundColor Green
