$ErrorActionPreference = 'Stop'

$projectRoot = Split-Path -Parent $PSScriptRoot
$requiredFiles = @(
    'README.md',
    'COPYRIGHT.md',
    'SECURITY.md',
    'pom.xml',
    'mvnw',
    'mvnw.cmd',
    'sql/campus_club_system.sql',
    'db.properties.example'
)

$missing = @()
foreach ($relativePath in $requiredFiles) {
    if (-not (Test-Path -LiteralPath (Join-Path $projectRoot $relativePath))) {
        $missing += $relativePath
    }
}
if ($missing.Count -gt 0) {
    throw "缺少公开仓库必需文件：$($missing -join ', ')"
}

$forbiddenTrackedPaths = @(
    'db.properties',
    'src/main/resources/db.properties',
    'target',
    '.idea',
    'logs'
)
if (Test-Path -LiteralPath (Join-Path $projectRoot '.git')) {
    $tracked = git -C $projectRoot ls-files
    foreach ($forbiddenPath in $forbiddenTrackedPaths) {
        if ($tracked | Where-Object { $_ -eq $forbiddenPath -or $_ -like "$forbiddenPath/*" }) {
            throw "不应进入仓库的路径已被跟踪：$forbiddenPath"
        }
    }
}

$scanFiles = Get-ChildItem -LiteralPath $projectRoot -Recurse -File |
    Where-Object {
        $_.FullName -ne $PSCommandPath -and
        $_.FullName -ne (Join-Path $projectRoot 'db.properties') -and
        $_.FullName -notlike "*\target\*" -and
        $_.FullName -notlike "*\.git\*" -and
        $_.FullName -notlike "*\运行截图\*" -and
        $_.Extension -in @('.java', '.xml', '.sql', '.properties', '.md', '.yml', '.yaml', '.ps1')
    }

$unsafePatterns = @(
    'db.password=123456',
    "VALUES\s*\([^\)]*'123456'",
    'password\s+VARCHAR\(50\)'
)
foreach ($pattern in $unsafePatterns) {
    $matches = $scanFiles | Select-String -Pattern $pattern
    if ($matches) {
        throw "检测到疑似不安全内容：$pattern"
    }
}

Write-Host 'Public repository verification passed.' -ForegroundColor Green
