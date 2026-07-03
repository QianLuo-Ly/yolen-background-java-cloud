$ErrorActionPreference = "Stop"
$utf8 = [System.Text.Encoding]::UTF8
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$base = "D:\2_MyProject\YoLen-Background-Java-Cloud"
$core = "$base\yolen-common\src\main\java\com\yolen\common\core"

# ========================================
# Helper: read UTF-8, replace, write UTF-8 no BOM
# ========================================
function Rename-Package {
    param($srcPath, $destDir, $pattern, $replacement)
    $relPath = $srcPath.Substring($core.Length + 1)
    $destPath = Join-Path $destDir $relPath
    $destFolder = Split-Path $destPath -Parent
    if (!(Test-Path $destFolder)) { New-Item -ItemType Directory -Path $destFolder -Force | Out-Null }
    $content = [System.IO.File]::ReadAllText($srcPath, $utf8)
    $content = $content -replace $pattern, $replacement
    [System.IO.File]::WriteAllText($destPath, $content, $utf8NoBom)
    Write-Output "OK: $relPath"
}

# ========================================
# 1. FRAMEWORK: full-directory copy (annotation, aspect, config, controller, entity,
#    exception, handler, interceptor, listener, mapper, plugin, security, serializer)
# ========================================
$fwDirs = @("annotation","aspect","config","controller","entity","exception","handler","interceptor","listener","mapper","plugin","security","serializer")
$fwBase = "$base\yolen-framework\src\main\java\com\yolen\framework"
foreach ($d in $fwDirs) {
    $srcDir = "$core\$d"
    if (Test-Path $srcDir) {
        Get-ChildItem -File -Path $srcDir | ForEach-Object {
            Rename-Package -srcPath $_.FullName -destDir $fwBase `
                -pattern 'com\.yolen\.common\.core\.(\w+)' `
                -replacement 'com.yolen.framework.$1'
        }
    }
}

# ========================================
# 2. FRAMEWORK: specific util files
# ========================================
$fwUtils = @("AesUtil","BCryptUtil","BeanConvertUtil","FileUploadUtil","IpUtil","JwtUtil","PageUtils","RedisUtil","RedissonLockUtil","RequestUtil","RocketMQUtil")
foreach ($u in $fwUtils) {
    $sp = "$core\util\$u.java"
    if (Test-Path $sp) {
        Rename-Package -srcPath $sp -destDir "$fwBase\util" `
            -pattern 'com\.yolen\.common\.core\.(\w+)' `
            -replacement 'com.yolen.framework.$1'
    }
}

# ========================================
# 3. COMMON: enums, response, selected utils
# ========================================
$cmBase = "$base\yolen-common\src\main\java\com\yolen\common"

# enums
Get-ChildItem -File -Path "$core\enums" | ForEach-Object {
    Rename-Package -srcPath $_.FullName -destDir $cmBase `
        -pattern 'com\.yolen\.common\.core\.(\w+)' `
        -replacement 'com.yolen.common.$1'
}

# response
Get-ChildItem -File -Path "$core\response" | ForEach-Object {
    Rename-Package -srcPath $_.FullName -destDir $cmBase `
        -pattern 'com\.yolen\.common\.core\.(\w+)' `
        -replacement 'com.yolen.common.$1'
}

# util (only common ones - no Spring/Servlet deps)
$cmUtils = @("DateUtils","HttpUtil","IdGeneratorUtils","JsonUtil","QrCodeUtil","StringUtils","TreeUtils")
foreach ($u in $cmUtils) {
    $sp = "$core\util\$u.java"
    if (Test-Path $sp) {
        Rename-Package -srcPath $sp -destDir $cmBase `
            -pattern 'com\.yolen\.common\.core\.(\w+)' `
            -replacement 'com.yolen.common.$1'
    }
}

Write-Output "=== Phase 1 (core migration) done ==="

# ========================================
# 4. BUSINESS MODULES: fix imports (Pass 1: core → framework)
# ========================================
$bizDirs = @("yolen-api","yolen-auth","yolen-system","yolen-gateway")
foreach ($d in $bizDirs) {
    $src = "$base\$d\src\main\java"
    if (Test-Path $src) {
        Get-ChildItem -Recurse -File -Path $src -Filter *.java | ForEach-Object {
            $c = [System.IO.File]::ReadAllText($_.FullName, $utf8)
            if ($c -match 'com\.yolen\.common\.core\.') {
                $c = $c -replace 'import com\.yolen\.common\.core\.(\w+)', 'import com.yolen.framework.$1'
                [System.IO.File]::WriteAllText($_.FullName, $c, $utf8NoBom)
                Write-Output "Pass1: $($_.Name)"
            }
        }
    }
}
Write-Output "=== Pass 1 done ==="

# ========================================
# 5. BUSINESS MODULES: fix imports (Pass 2: framework.enums→common.enums, etc.)
# ========================================
foreach ($d in $bizDirs) {
    $src = "$base\$d\src\main\java"
    if (Test-Path $src) {
        Get-ChildItem -Recurse -File -Path $src -Filter *.java | ForEach-Object {
            $c = [System.IO.File]::ReadAllText($_.FullName, $utf8)
            $changed = $false
            if ($c -match 'com\.yolen\.framework\.enums\.') {
                $c = $c -replace 'com\.yolen\.framework\.enums\.', 'com.yolen.common.enums.'
                $changed = $true
            }
            if ($c -match 'com\.yolen\.framework\.response\.') {
                $c = $c -replace 'com\.yolen\.framework\.response\.', 'com.yolen.common.response.'
                $changed = $true
            }
            if ($c -match 'com\.yolen\.framework\.util\.(DateUtils|StringUtils)') {
                $c = $c -replace 'com\.yolen\.framework\.util\.(DateUtils|StringUtils)', 'com.yolen.common.util.$1'
                $changed = $true
            }
            if ($changed) {
                [System.IO.File]::WriteAllText($_.FullName, $c, $utf8NoBom)
                Write-Output "Pass2: $($_.Name)"
            }
        }
    }
}
Write-Output "=== Pass 2 done ==="

# ========================================
# 6. Clean up old core directory
# ========================================
Remove-Item -Recurse -Force $core -ErrorAction SilentlyContinue
Write-Output "=== All done ==="
