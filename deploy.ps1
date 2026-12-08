# deploy.ps1 (safe ASCII version)

$ErrorActionPreference = "Stop"
Set-StrictMode -Version Latest

# ===== CONFIG =====
$app       = "java-ai-director"
$imageTag  = "${app}:latest"
$server    = "root@185.23.18.113"
$remoteTmp = "/tmp"

# Set this to the directory on server that contains docker-compose.yml
$composeDir = "/tmp"   # CHANGE ME
# ==================

function Write-Step([string]$msg) {
  Write-Host ""
  Write-Host ("== {0} ==" -f $msg)
}

function Require-Cmd([string]$name) {
  if (-not (Get-Command $name -ErrorAction SilentlyContinue)) {
    throw ("Command not found in PATH: {0}" -f $name)
  }
}

function Compress-GzipDotNet([string]$InputPath, [string]$OutputPath) {
  $inStream = [System.IO.File]::OpenRead($InputPath)
  try {
    $outStream = [System.IO.File]::Create($OutputPath)
    try {
      $gzip = New-Object System.IO.Compression.GZipStream($outStream, [System.IO.Compression.CompressionLevel]::Fastest)
      try { $inStream.CopyTo($gzip) } finally { $gzip.Dispose() }
    } finally { $outStream.Dispose() }
  } finally { $inStream.Dispose() }
}

Require-Cmd docker
Require-Cmd mvn
Require-Cmd ssh
Require-Cmd scp

$tar = "$app.tar"
$tgz = "$app.tar.gz"
$remoteArchive = "$remoteTmp/$tgz"

Write-Step "Config"
Write-Host ("imageTag   = {0}" -f $imageTag)
Write-Host ("server     = {0}" -f $server)
Write-Host ("composeDir = {0}" -f $composeDir)
Write-Host ("archive    = {0}" -f $tgz)

Write-Step "Clean local artifacts"
Remove-Item -Force -ErrorAction SilentlyContinue $tar, $tgz

Write-Step "Remove local containers created from image (if any)"
$containerIds = docker ps -aq --filter "ancestor=$imageTag"
if ($containerIds) {
  docker rm -f $containerIds | Out-Null
}

Write-Step "Remove old local image (if exists)"
try { docker rmi -f $imageTag | Out-Null } catch { }

Write-Step "Maven build"
mvn -DskipTests clean package

Write-Step "Docker build"
docker build -t $imageTag .

Write-Step "Docker save"
docker save -o $tar $imageTag
if (-not (Test-Path $tar)) {
  throw ("File not created: {0}. docker save failed." -f $tar)
}

Write-Step "Compress tar to tar.gz (using .NET gzip)"
Compress-GzipDotNet -InputPath $tar -OutputPath $tgz

Write-Step "Remove temp tar"
Remove-Item -Force $tar

Write-Step "Upload archive to server"
ssh $server ("rm -f '{0}'" -f $remoteArchive)

# IMPORTANT: use ${server} to avoid PowerShell parsing issue with colon
scp $tgz ("${server}:$remoteTmp/")

Write-Step "Done"
Write-Host ("Deployed {0} to {1}" -f $imageTag, $server)
