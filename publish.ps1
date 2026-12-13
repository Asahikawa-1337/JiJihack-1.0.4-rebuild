<#
.SYNOPSIS
    一键把本工程发布到 GitHub（建远端 → 推送 → 打 tag）。

.DESCRIPTION
    本脚本只做三件事：配好提交身份、绑远端、推送并打 tag。
    它不会自动创建 GitHub 仓库 —— 先在网页 https://github.com/new 建一个空仓库
    （不要勾 README / .gitignore / license），然后跑这个脚本。

.EXAMPLE
    .\publish.ps1 -User HC_Q

.EXAMPLE
    .\publish.ps1 -User HC_Q -Repo JiJihack-1.0.4-rebuild -Name "HC_Q" -Email "12345678+HC_Q@users.noreply.github.com"

.EXAMPLE
    .\publish.ps1 -User HC_Q -Private
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$User,

    [string]$Repo = 'JiJihack-1.0.4-rebuild',

    [string]$Name,
    [string]$Email,

    [string]$Tag = 'v1.0.4-rebuild',

    [switch]$Private,

    [switch]$SkipAuthorRewrite
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

# ---------- 1. 定位 git ----------
$git = $null
$cmd = Get-Command git -ErrorAction SilentlyContinue
if ($cmd) { $git = $cmd.Source }
if (-not $git) {
    $bundled = Get-ChildItem "$env:LOCALAPPDATA\GitHubDesktop\app-*\resources\app\git\cmd\git.exe" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($bundled) { $git = $bundled.FullName }
}
if (-not $git) { throw "找不到 git。请先安装：winget install --id Git.Git -e" }

# 把 git 所在目录塞进 PATH，供 rebase --exec 内部调用
$env:PATH = (Split-Path $git) + ';' + $env:PATH
Write-Host "[1/6] git = $git" -ForegroundColor Cyan

# ---------- 2. 仓库自检 ----------
if (-not (Test-Path (Join-Path $root '.git'))) { throw "当前目录不是 git 仓库：$root" }

$branch = (& $git rev-parse --abbrev-ref HEAD).Trim()
Write-Host "[2/6] 分支 = $branch"

$dirty = & $git status --porcelain
if ($dirty) { throw "工作区不干净，先提交或还原：`n$dirty" }

# ---------- 3. 提交身份 ----------
if ($Name)  { & $git config user.name  $Name }
if ($Email) { & $git config user.email $Email }

$curName  = (& $git config user.name) 2>$null
$curEmail = (& $git config user.email) 2>$null
if (-not $curName -or -not $curEmail) {
    throw "缺少提交身份。请加参数：-Name `"你的用户名`" -Email `"ID+用户名@users.noreply.github.com`""
}
Write-Host "[3/6] 身份 = $curName <$curEmail>"

# 把已有提交的作者改成本人（未推送前安全）
if (-not $SkipAuthorRewrite) {
    $bad = & $git log --format='%ae' | Where-Object { $_ -match 'localhost|example\.com' } | Select-Object -First 1
    if ($bad) {
        Write-Host "      重写历史提交作者（原 $bad）..." -ForegroundColor Yellow
        & $git rebase --root --exec "git commit --amend --reset-author --no-edit" 2>&1 | Out-Null
        if ($LASTEXITCODE -ne 0) {
            & $git rebase --abort 2>&1 | Out-Null
            Write-Warning "作者重写失败，已回滚。可加 -SkipAuthorRewrite 跳过。"
        } else {
            Write-Host "      完成，现在 $( (& $git log --format='%ae' | Select-Object -Unique) -join ', ' )"
        }
    } else {
        Write-Host "      作者已是本人，跳过"
    }
}

# ---------- 4. 远端 ----------
$visibility = if ($Private) { 'private' } else { 'public' }
$url = "https://github.com/$User/$Repo.git"

$existing = (& $git remote) 2>$null
if ($existing -contains 'origin') {
    & $git remote set-url origin $url
    Write-Host "[4/6] 已更新 origin = $url"
} else {
    & $git remote add origin $url
    Write-Host "[4/6] 已添加 origin = $url"
}

$check = & $git ls-remote --heads origin 2>&1
if ($LASTEXITCODE -ne 0) {
    throw @"
远端不可达：$url

请先在浏览器打开 https://github.com/new 建一个**空**仓库：
  Repository name : $Repo
  Visibility      : $visibility
  README / .gitignore / license 全部不要勾

建好后再跑一次本脚本。
"@
}

# ---------- 5. 推送 ----------
Write-Host "[5/6] 推送 $branch ..." -ForegroundColor Cyan
& $git push -u origin $branch
if ($LASTEXITCODE -ne 0) { throw "推送失败。认证方式：浏览器 OAuth，或 PAT（需 repo 权限）" }

# ---------- 6. tag ----------
$hasTag = (& $git tag -l $Tag)
if (-not $hasTag) {
    & $git tag -a $Tag -m "JiJihack 1.0.4 rebuild"
    & $git push origin $Tag
    Write-Host "[6/6] 已创建并推送 tag $Tag"
} else {
    Write-Host "[6/6] tag $Tag 已存在，跳过"
}

Write-Host ""
Write-Host "完成。" -ForegroundColor Green
Write-Host "仓库   : https://github.com/$User/$Repo"
Write-Host "Actions: https://github.com/$User/$Repo/actions"
Write-Host "发版   : https://github.com/$User/$Repo/releases/new?tag=$Tag"
Write-Host ""
Write-Host "下一步：本地跑 .\gradlew.bat clean build，把 build\libs\JiJihack-1.0.4-rebuild.jar"
Write-Host "        拖到上面那个 Release 页面当附件（63 MB，别传 -sources.jar）。"
