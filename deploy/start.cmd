@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion
title YoLen Cloud 启动器

echo.
echo   ╔══════════════════════════════════════╗
echo   ║     YoLen Cloud 微服务一键启动        ║
echo   ╚══════════════════════════════════════╝
echo.

cd /d "%~dp0.."

:: ============================================
:: 检查 jar 包是否存在（Gradle 输出路径为 build/libs）
:: ============================================
set MISSING=0
for %%s in (yolen-gateway yolen-auth yolen-system yolen-ai) do (
    if not exist "%%s\build\libs\%%s-*.jar" (
        echo   ❌ 找不到 %%s 的 jar 包！
        set MISSING=1
    )
)
if !MISSING!==1 (
    echo.
    echo   请先执行：gradlew clean bootJar -x test
    pause
    exit /b 1
)

:: ============================================
:: 先杀旧进程
:: ============================================
echo   🔍 正在清理旧进程...
for %%s in (yolen-gateway yolen-auth yolen-system yolen-ai) do (
    for /f "tokens=2" %%a in ('tasklist /fi "WINDOWTITLE eq %%s" 2^>nul ^| findstr /r "[0-9]"') do (
        taskkill /pid %%a /f >nul 2>&1
    )
)
echo   ✅ 旧进程已清理
echo.

:: ============================================
:: 按顺序启动（gateway → auth → system）
:: ============================================
echo   🚀 正在启动服务，请勿关闭本窗口...

:: Gateway (9000)
for /r "yolen-gateway\build\libs" %%f in (yolen-gateway-*.jar) do (
    echo %%~nxf | findstr /v "sources" >nul
    if not errorlevel 1 (
        echo   🌐 启动 Gateway :9000
        start "yolen-gateway" /MIN java -jar "%%f" >nul 2>&1
        goto :gateway_done
    )
)
:gateway_done
timeout /t 8 /nobreak >nul

:: Auth (9001)
for /r "yolen-auth\build\libs" %%f in (yolen-auth-*.jar) do (
    echo %%~nxf | findstr /v "sources" >nul
    if not errorlevel 1 (
        echo   🔐 启动 Auth :9001
        start "yolen-auth" /MIN java -jar "%%f" >nul 2>&1
        goto :auth_done
    )
)
:auth_done
timeout /t 8 /nobreak >nul

:: System (9002)
for /r "yolen-system\build\libs" %%f in (yolen-system-*.jar) do (
    echo %%~nxf | findstr /v "sources" >nul
    if not errorlevel 1 (
        echo   ⚙️  启动 System :9002
        start "yolen-system" /MIN java -jar "%%f" >nul 2>&1
        goto :system_done
    )
)
:system_done
timeout /t 8 /nobreak >nul

:: AI (9003)
for /r "yolen-ai\build\libs" %%f in (yolen-ai-*.jar) do (
    echo %%~nxf | findstr /v "sources" >nul
    if not errorlevel 1 (
        echo   🤖 启动 AI :9003
        start "yolen-ai" /MIN java -jar "%%f" >nul 2>&1
        goto :ai_done
    )
)
:ai_done

echo.
echo   ╔══════════════════════════════════════════╗
echo   ║        ✅ 全部启动完成！                    ║
echo   ╠══════════════════════════════════════════╣
echo   ║                                          ║
echo   ║   🌐 Gateway   http://localhost:9000     ║
echo   ║   🔐 Auth      http://localhost:9001     ║
echo   ║   ⚙️ System    http://localhost:9002     ║
echo   ║   🤖 AI        http://localhost:9003     ║
echo   ║                                          ║
echo   ║   📖 接口文档                             ║
echo   ║   http://localhost:9001/swagger-ui.html  ║
echo   ║   http://localhost:9002/swagger-ui.html  ║
echo   ║   http://localhost:9003/swagger-ui.html  ║
echo   ║                                          ║
echo   ╚══════════════════════════════════════════╝
echo.
echo   💡 关闭所有服务：双击 deploy\stop.cmd
echo.

pause
