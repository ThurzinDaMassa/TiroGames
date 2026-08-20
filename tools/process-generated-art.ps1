param(
    [Parameter(Mandatory = $true)][string]$GeneratedRoot,
    [Parameter(Mandatory = $true)][string]$ProjectRoot
)

Add-Type -AssemblyName System.Drawing

function Remove-Exterior-Checkerboard {
    param([string]$InputPath)

    $source = [System.Drawing.Bitmap]::FromFile($InputPath)
    $bitmap = New-Object System.Drawing.Bitmap($source.Width, $source.Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.DrawImageUnscaled($source, 0, 0)
    $graphics.Dispose()
    $source.Dispose()

    $rect = New-Object System.Drawing.Rectangle(0, 0, $bitmap.Width, $bitmap.Height)
    $data = $bitmap.LockBits($rect, [System.Drawing.Imaging.ImageLockMode]::ReadWrite,
        [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $bytes = New-Object byte[] ($data.Stride * $data.Height)
    [System.Runtime.InteropServices.Marshal]::Copy($data.Scan0, $bytes, 0, $bytes.Length)

    $visited = New-Object bool[] ($bitmap.Width * $bitmap.Height)
    $queue = New-Object 'System.Collections.Generic.Queue[int]'

    function Is-Checker([int]$x, [int]$y) {
        $offset = $y * $data.Stride + $x * 4
        $b = [int]$bytes[$offset]
        $g = [int]$bytes[$offset + 1]
        $r = [int]$bytes[$offset + 2]
        $max = [Math]::Max($r, [Math]::Max($g, $b))
        $min = [Math]::Min($r, [Math]::Min($g, $b))
        return $max - $min -le 12 -and $max -ge 208
    }

    function Enqueue-If-Background([int]$x, [int]$y) {
        if ($x -lt 0 -or $x -ge $bitmap.Width -or $y -lt 0 -or $y -ge $bitmap.Height) { return }
        $index = $y * $bitmap.Width + $x
        if (-not $visited[$index] -and (Is-Checker $x $y)) {
            $visited[$index] = $true
            $queue.Enqueue($index)
        }
    }

    for ($x = 0; $x -lt $bitmap.Width; $x++) {
        Enqueue-If-Background $x 0
        Enqueue-If-Background $x ($bitmap.Height - 1)
    }
    for ($y = 0; $y -lt $bitmap.Height; $y++) {
        Enqueue-If-Background 0 $y
        Enqueue-If-Background ($bitmap.Width - 1) $y
    }

    while ($queue.Count -gt 0) {
        $index = $queue.Dequeue()
        $x = $index % $bitmap.Width
        $y = [Math]::Floor($index / $bitmap.Width)
        $bytes[$y * $data.Stride + $x * 4 + 3] = 0
        Enqueue-If-Background ($x - 1) $y
        Enqueue-If-Background ($x + 1) $y
        Enqueue-If-Background $x ($y - 1)
        Enqueue-If-Background $x ($y + 1)
    }

    [System.Runtime.InteropServices.Marshal]::Copy($bytes, 0, $data.Scan0, $bytes.Length)
    $bitmap.UnlockBits($data)
    return $bitmap
}

function Resize-Pixel-Art {
    param(
        [System.Drawing.Bitmap]$Source,
        [int]$Width,
        [int]$Height,
        [string]$OutputPath
    )
    $target = New-Object System.Drawing.Bitmap($Width, $Height, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $graphics = [System.Drawing.Graphics]::FromImage($target)
    $graphics.CompositingMode = [System.Drawing.Drawing2D.CompositingMode]::SourceCopy
    $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
    $graphics.DrawImage($Source, 0, 0, $Width, $Height)
    $graphics.Dispose()
    $target.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $target.Dispose()
}

function Resize-Transparent-Asset {
    param([string]$InputPath, [int]$Width, [int]$Height, [string]$OutputPath)
    $source = [System.Drawing.Bitmap]::FromFile($InputPath)
    Resize-Pixel-Art $source $Width $Height $OutputPath
    $source.Dispose()
}

$sprites = Join-Path $ProjectRoot 'assets\sprites'
$effects = Join-Path $ProjectRoot 'assets\effects'
New-Item -ItemType Directory -Force -Path $sprites, $effects | Out-Null

$tung = Remove-Exterior-Checkerboard (Join-Path $GeneratedRoot 'exec-3255df06-f27c-4171-b3a5-a4ba64b36598.png')
Resize-Pixel-Art $tung 192 288 (Join-Path $sprites 'boss-tung-sahur-cyborg.png')
$tung.Dispose()

Resize-Transparent-Asset (Join-Path $GeneratedRoot 'exec-feb2f436-eb8a-449b-85e2-cff28a585045.png') 128 128 `
    (Join-Path $sprites 'player-interceptor.png')
Resize-Transparent-Asset (Join-Path $GeneratedRoot 'exec-46aea07b-3895-46da-b525-6278079098e8.png') 128 128 `
    (Join-Path $effects 'shield-containment.png')
Resize-Transparent-Asset (Join-Path $GeneratedRoot 'exec-49a2eda7-1973-43a1-8640-99bc61b130b1.png') 256 256 `
    (Join-Path $effects 'emp-shockwave.png')

Write-Output 'Generated art integrated.'
