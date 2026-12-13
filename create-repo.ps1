<#
.SYNOPSIS
    用 GitHub API 创建仓库（并在需要时直接推送）。API 会返回失败的真实原因，
    而网页上只会显示一句 "Repository creation failed."。

.DESCRIPTION
    1. 用 token 查询当前账号，确认 token 有效、账号是谁
    2. 调 POST /user/repos 建仓库；失败时打印 HTTP 状态码 + 服务端原始 JSON
    3. 加 -Push 时顺带绑 origin 并推送 main

    需要 PAT（Personal Access Token）：
      https://github.com/settings/tokens  ->  Tokens (classic)  ->  Generate new token
      勾选 repo 整组（public_repo 也够，但 repo 更省事）

.EXAMPLE
    .\create-repo.ps1 -Token ghp_xxxxxxxxxxxxxxxxxxxx

.EXAMPLE
    .\create-repo.ps1 -Token ghp_xxx -Push -Name "Asahikawa-1337" -Email "12345678+Asahikawa-1337@users.noreply.github.com"

.EXAMPLE
    .\create-repo.ps1 -Token ghp_xxx -DiagnoseOnly
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Token,

    [string]$Repo = 'JiJihack-1.0.4-rebuild',

    [string]$Description = 'CFR-decompiled Minecraft 1.21.11 Fabric client, restored to a buildable Gradle project',

    [switch]$Private,

    [switch]$Push,

    [switch]$DiagnoseOnly,

    [string]$Name,
    [string]$Email,

    # 推送前把已有提交的作者从占位身份重写成 -Name/-Email
    [switch]$RewriteAuthors
)

$ErrorActionPreference = 'Stop'
[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

$headers = @{
    'Authorization' = "Bearer $Token"
    'Accept'        = 'application/vnd.github+json'
    'User-Agent'    = 'JiJihack-Rebuild-Publisher'
    'X-GitHub-Api-Version' = '2022-11-28'
}

function Show-ApiError($err, $context) {
    Write-Host ""
    Write-Host "!! $context 失败" -ForegroundColor Red
    $resp = $err.Exception.Response
    if ($resp) {
        $code = $resp.StatusCode.value__
        Write-Host "   HTTP $code $($resp.StatusCode)" -ForegroundColor Red
        try {
            $sr = New-Object System.IO.StreamReader($resp.GetResponseStream())
            $body = $sr.ReadToEnd()
            $sr.Dispose()
            Write-Host "   服务端返回：" -ForegroundColor Yellow
            Write-Host "   $body" -ForegroundColor DarkYellow
            try {
                $j = $body | ConvertFrom-Json
                if ($j.message)  { Write-Host "   message : $($j.message)" -ForegroundColor Yellow }
                if ($j.errors)   { foreach ($e in $j.errors) { Write-Host "   detail  : $($e | ConvertTo-Json -Compress)" -ForegroundColor Yellow } }
                if ($j.documentation_url) { Write-Host "   docs    : $($j.documentation_url)" }
            } catch { }
        } catch {
            Write-Host "   （无法读取响应体）" -ForegroundColor DarkGray
        }
        switch ($code) {
            401 { Write-Host "   => token 无效或已过期，重新生成" -ForegroundColor Cyan }
            403 { Write-Host "   => 权限不足 / 账号被限制 / 触发速率限制。看上面 message" -ForegroundColor Cyan }
            404 { Write-Host "   => token 缺少 repo 权限，或资源不存在" -ForegroundColor Cyan }
            422 { Write-Host "   => 参数问题：仓库名已存在、名字非法、或账号未验证邮箱" -ForegroundColor Cyan }
            default { }
        }
    } else {
        Write-Host "   $($err.Exception.Message)" -ForegroundColor Red
        Write-Host "   => 网络不可达。检查代理 / VPN / 防火墙" -ForegroundColor Cyan
    }
    Write-Host ""
}

# ---------- 1. 验证 token，确认账号 ----------
Write-Host "[1/3] 校验 token ..." -ForegroundColor Cyan
try {
    $me = Invoke-RestMethod -Uri 'https://api.github.com/user' -Headers $headers -Method Get -TimeoutSec 30
} catch {
    Show-ApiError $_ 'GET /user'
    throw '无法通过 token 认证，先修好 token 再跑'
}
Write-Host "      账号 = $($me.login)  (id $($me.id))"
Write-Host "      公开仓库数 = $($me.public_repos)  私有仓库数 = $($me.private_repos)"
Write-Host "      plan = $($me.plan.name)"

if ($DiagnoseOnly) {
    Write-Host ""
    Write-Host "== 诊断模式 ==" -ForegroundColor Cyan
    try {
        $r = Invoke-RestMethod -Uri "https://api.github.com/repos/$($me.login)/$Repo" -Headers $headers -Method Get -TimeoutSec 30
        Write-Host "仓库已存在：$($r.html_url)"
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        if ($code -eq 404) { Write-Host "仓库不存在（404）—— 需要创建" }
        else { Show-ApiError $_ 'GET /repos' }
    }
    Write-Host ""
    Write-Host "提示：若网页建仓库报 'Repository creation failed.' 但 API 能建成功，"
    Write-Host "      说明是网页端/浏览器/账号风控问题，不是仓库名或权限问题。"
    return
}

# ---------- 2. 建仓库 ----------
Write-Host "[2/3] 创建仓库 $($me.login)/$Repo ..." -ForegroundColor Cyan
$payload = @{
    name        = $Repo
    description = $Description
    private     = [bool]$Private
    has_issues  = $true
    has_wiki    = $false
    has_projects= $false
    auto_init   = $false
} | ConvertTo-Json

$created = $false
try {
    $repoObj = Invoke-RestMethod -Uri 'https://api.github.com/user/repos' -Headers $headers -Method Post `
        -Body $payload -ContentType 'application/json; charset=utf-8' -TimeoutSec 60
    Write-Host "      创建成功：$($repoObj.html_url)" -ForegroundColor Green
    $created = $true
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    if ($code -eq 422) {
        # 大概率是已存在
        try {
            $r = Invoke-RestMethod -Uri "https://api.github.com/repos/$($me.login)/$Repo" -Headers $headers -Method Get -TimeoutSec 30
            Write-Host "      仓库已存在，直接复用：$($r.html_url)" -ForegroundColor Yellow
            $created = $true
        } catch {
            Show-ApiError $_ 'POST /user/repos'
        }
    } else {
        Show-ApiError $_ 'POST /user/repos'
    }
}

if (-not $created) { throw '仓库未创建，先解决上面报的原因' }

# ---------- 3. 推送 ----------
if (-not $Push) {
    Write-Host ""
    Write-Host "仓库就绪。下一步：.\publish.ps1 -User $($me.login)"
    Write-Host "（或加 -Push 让本脚本直接推）"
    return
}

Write-Host "[3/3] 推送 ..." -ForegroundColor Cyan

$git = $null
$cmd = Get-Command git -ErrorAction SilentlyContinue
if ($cmd) { $git = $cmd.Source }
if (-not $git) {
    $bundled = Get-ChildItem "$env:LOCALAPPDATA\GitHubDesktop\app-*\resources\app\git\cmd\git.exe" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending | Select-Object -First 1
    if ($bundled) { $git = $bundled.FullName }
}
if (-not $git) { throw '找不到 git，先装：winget install --id Git.Git -e' }
$env:PATH = (Split-Path $git) + ';' + $env:PATH

if ($Name)  { & $git config user.name  $Name }
if ($Email) { & $git config user.email $Email }

if ($RewriteAuthors) {
    if (-not $Name -or -not $Email) { throw '-RewriteAuthors 需要同时给 -Name 和 -Email' }
    Write-Host "      重写历史提交作者 ..."
    & $git rebase --root --exec "git commit --amend --reset-author --no-edit" 2>&1 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw '重写作者失败，先看 git status' }
    & $git log --format='      %h  %an <%ae>'
}

$url = "https://github.com/$($me.login)/$Repo.git"
$existing = (& $git remote) 2>$null
if ($existing -contains 'origin') { & $git remote set-url origin $url }
else { & $git remote add origin $url }

$branch = (& $git rev-parse --abbrev-ref HEAD).Trim()
& $git push -u origin $branch
if ($LASTEXITCODE -ne 0) { throw '推送失败（认证或网络）。可改用 https://github.com/settings/tokens 生成的 PAT 作为密码' }

Write-Host ""
Write-Host "完成：https://github.com/$($me.login)/$Repo" -ForegroundColor Green
