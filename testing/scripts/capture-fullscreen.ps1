param(
    [Parameter(Mandatory=$true)]
    [string]$OutputPath
)

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

$bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$directory = Split-Path -Parent $OutputPath
if ($directory -and !(Test-Path $directory)) {
    New-Item -ItemType Directory -Force -Path $directory | Out-Null
}

$bitmap = New-Object System.Drawing.Bitmap $bounds.Width, $bounds.Height
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
try {
    $graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
    $bitmap.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)
} finally {
    $graphics.Dispose()
    $bitmap.Dispose()
}

$image = [System.Drawing.Image]::FromFile($OutputPath)
try {
    if ($image.Width -ne $bounds.Width -or $image.Height -ne $bounds.Height) {
        $actual = "$($image.Width)x$($image.Height)"
        $expected = "$($bounds.Width)x$($bounds.Height)"
        $image.Dispose()
        Remove-Item -LiteralPath $OutputPath -Force
        throw "Screenshot rejected: expected $expected, got $actual"
    }
    Write-Output "Screenshot accepted: $OutputPath ($($image.Width)x$($image.Height))"
} finally {
    $image.Dispose()
}
