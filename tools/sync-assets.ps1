<#
.SYNOPSIS
    把 1.20 分支（Forge）的资源同步到 1.21 分支（NeoForge）的工程目录。

.DESCRIPTION
    跨 MC 版本的两个分支无法共享 Java 代码，但 assets（模型 / 贴图 / 语言 / 音效）
    与可选的 datagen 产物可以复用。本脚本只做复制，不修改源工程。

    典型用法（先把 1.21 分支检出到另一个目录，例如 git worktree）：
        git worktree add ..\CozyHome-1.21 1.21
        .\tools\sync-assets.ps1 -Target ..\CozyHome-1.21 -IncludeGenerated

.PARAMETER Target
    目标工程根目录（含 gradle.properties 的那一层）。

.PARAMETER IncludeGenerated
    同时复制 src/generated/resources（配方 / 战利品 / 标签）。

.PARAMETER DryRun
    只打印复制计划，不实际写文件。

.EXAMPLE
    .\tools\sync-assets.ps1 -Target ..\CozyHome-1.21 -DryRun
#>
param(
    [Parameter(Mandatory = $true)]
    [string]$Target,

    [switch]$IncludeGenerated,

    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'

$Source = Split-Path -Parent $PSScriptRoot
if (-not (Test-Path (Join-Path $Source 'gradle.properties'))) {
    throw "源工程根目录不正确（缺少 gradle.properties）: $Source"
}
if (-not (Test-Path $Target)) {
    throw "目标工程目录不存在: $Target"
}
$Target = (Resolve-Path $Target).Path

$pairs = @(
    @{
        From = 'src/main/resources/assets/cozyhome'
        To   = 'src/main/resources/assets/cozyhome'
        Desc = '方块模型 / 贴图 / 语言 / 音效'
    }
)

if ($IncludeGenerated) {
    $pairs += @{
        From = 'src/generated/resources'
        To   = 'src/generated/resources'
        Desc = '配方 / 战利品表 / 标签（datagen 产物）'
    }
}

$totalFiles = 0
$totalBytes = 0

foreach ($pair in $pairs) {
    $from = Join-Path $Source $pair.From
    $to = Join-Path $Target $pair.To

    if (-not (Test-Path $from)) {
        Write-Warning "跳过（源不存在）: $($pair.From)"
        continue
    }

    Write-Host ''
    Write-Host "== $($pair.Desc) ==" -ForegroundColor Cyan
    Write-Host "   $from"
    Write-Host "   -> $to"

    if (-not $DryRun) {
        New-Item -ItemType Directory -Path $to -Force | Out-Null
    }

    $files = Get-ChildItem $from -Recurse -File -Force |
        Where-Object { $_.FullName -notmatch '\\\.cache\\' }

    foreach ($file in $files) {
        $relative = $file.FullName.Substring($from.Length).TrimStart('\')
        $dest = Join-Path $to $relative

        if (-not $DryRun) {
            $destDir = Split-Path -Parent $dest
            if (-not (Test-Path $destDir)) {
                New-Item -ItemType Directory -Path $destDir -Force | Out-Null
            }
            Copy-Item $file.FullName $dest -Force
        }

        $totalFiles++
        $totalBytes += $file.Length
    }

    Write-Host ("   复制 {0} 个文件" -f $files.Count)
}

Write-Host ''
if ($DryRun) {
    Write-Host ("预览：将复制 {0} 个文件，{1:N2} MB（未写入）" -f $totalFiles, ($totalBytes / 1MB)) -ForegroundColor Yellow
} else {
    Write-Host ("完成：{0} 个文件，{1:N2} MB" -f $totalFiles, ($totalBytes / 1MB)) -ForegroundColor Green
}
Write-Host '注意：1.21 的 pack_format、数据组件与部分模型格式需要人工适配，复制后请跑一次构建确认。'
