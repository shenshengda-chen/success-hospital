param(
    [Parameter(Mandatory=$true)]
    [string]$BeforeJtl,
    [Parameter(Mandatory=$true)]
    [string]$AfterJtl,
    [Parameter(Mandatory=$true)]
    [string]$OutputHtml,
    [Parameter(Mandatory=$true)]
    [int]$Users
)

function Read-JtlSummary {
    param([string]$Path)
    [xml]$xml = Get-Content -Raw -LiteralPath $Path
    $samples = @($xml.testResults.httpSample) + @($xml.testResults.sample)
    $samples = $samples | Where-Object { $_ -and $_.lb -notlike '*Login*' }
    $elapsed = @($samples | ForEach-Object { [double]$_.t })
    $ok = @($samples | Where-Object { $_.s -eq 'true' }).Count
    $total = @($samples).Count
    $avg = if ($elapsed.Count) { [math]::Round(($elapsed | Measure-Object -Average).Average, 2) } else { 0 }
    $sorted = @($elapsed | Sort-Object)
    $p90Index = if ($sorted.Count) { [math]::Min($sorted.Count - 1, [math]::Ceiling($sorted.Count * 0.9) - 1) } else { 0 }
    $p90 = if ($sorted.Count) { [math]::Round($sorted[$p90Index], 2) } else { 0 }
    $minTs = @($samples | ForEach-Object { [double]$_.ts } | Sort-Object | Select-Object -First 1)
    $maxTs = @($samples | ForEach-Object { [double]$_.ts + [double]$_.t } | Sort-Object | Select-Object -Last 1)
    $durationSeconds = if ($minTs.Count -and $maxTs.Count -and $maxTs[0] -gt $minTs[0]) { ($maxTs[0] - $minTs[0]) / 1000.0 } else { 1 }
    $tps = if ($durationSeconds -gt 0) { [math]::Round($total / $durationSeconds, 2) } else { 0 }
    $errorRate = if ($total -gt 0) { [math]::Round((($total - $ok) * 100.0 / $total), 2) } else { 0 }
    [pscustomobject]@{
        Total = $total
        Average = $avg
        P90 = $p90
        Tps = $tps
        ErrorRate = $errorRate
    }
}

$before = Read-JtlSummary $BeforeJtl
$after = Read-JtlSummary $AfterJtl
$title = "自动化性能测试_${Users}用户"

$html = @"
<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="utf-8">
  <title>$title</title>
  <style>
    body { font-family: "Microsoft YaHei", Arial, sans-serif; margin: 36px; color: #1f2937; }
    h1 { margin-bottom: 8px; }
    .meta { color: #4b5563; margin-bottom: 24px; }
    table { border-collapse: collapse; width: 100%; font-size: 18px; }
    th, td { border: 1px solid #cbd5e1; padding: 14px 16px; text-align: center; }
    th { background: #e0f2fe; }
    .better { color: #047857; font-weight: 700; }
    .worse { color: #b91c1c; font-weight: 700; }
  </style>
</head>
<body>
  <h1>$title：重构前后性能对比</h1>
  <div class="meta">JMeter 数据来源：重构前 $BeforeJtl；重构后 $AfterJtl</div>
  <table>
    <tr><th>指标</th><th>重构前</th><th>重构后</th><th>变化趋势</th></tr>
    <tr><td>样本数</td><td>$($before.Total)</td><td>$($after.Total)</td><td>用于统计稳定性参考</td></tr>
    <tr><td>平均响应时间（ms）</td><td>$($before.Average)</td><td>$($after.Average)</td><td>$(if ($after.Average -le $before.Average) { '<span class="better">下降</span>' } else { '<span class="worse">上升</span>' })</td></tr>
    <tr><td>90%响应时间（ms）</td><td>$($before.P90)</td><td>$($after.P90)</td><td>$(if ($after.P90 -le $before.P90) { '<span class="better">下降</span>' } else { '<span class="worse">上升</span>' })</td></tr>
    <tr><td>吞吐量（TPS）</td><td>$($before.Tps)</td><td>$($after.Tps)</td><td>$(if ($after.Tps -ge $before.Tps) { '<span class="better">提升</span>' } else { '<span class="worse">下降</span>' })</td></tr>
    <tr><td>错误率（%）</td><td>$($before.ErrorRate)</td><td>$($after.ErrorRate)</td><td>$(if ($after.ErrorRate -le $before.ErrorRate) { '<span class="better">下降或持平</span>' } else { '<span class="worse">上升</span>' })</td></tr>
  </table>
</body>
</html>
"@

$directory = Split-Path -Parent $OutputHtml
if ($directory -and !(Test-Path $directory)) {
    New-Item -ItemType Directory -Force -Path $directory | Out-Null
}
Set-Content -LiteralPath $OutputHtml -Value $html -Encoding UTF8
Write-Output $OutputHtml
