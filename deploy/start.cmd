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
:: 创建日志目录
:: ============================================
if not exist "log" mkdir "log"

:: ============================================
:: 先杀旧进程（按端口 + 按窗口标题双保险）
:: ============================================
echo   🔍 正在清理旧进程...

:: 按端口杀（类似 start.sh 的 kill_by_port）
for %%p in (9000 9001 9002 9003) do (
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%%p" ^| findstr "LISTENING"') do (
        if not "%%a"=="0" (
            taskkill /pid %%a /f >nul 2>&1
        )
    )
)

:: 按窗口标题杀（兜底）
for %%s in (yolen-gateway yolen-auth yolen-system yolen-ai) do (
    for /f "tokens=2" %%a in ('tasklist /fi "WINDOWTITLE eq %%s" 2^>nul ^| findstr /r "[0-9]"') do (
        taskkill /pid %%a /f >nul 2>&1
    )
)
echo   ✅ 旧进程已清理
echo.

:: ============================================
:: 按顺序启动（gateway → auth → system → ai）
:: ============================================
echo   🚀 正在启动服务，请勿关闭本窗口...

:: Gateway (9000)
for /r "yolen-gateway\build\libs" %%f in (yolen-gateway-*.jar) do (
    echo %%~nxf | findstr /v "sources" >nul
    if not errorlevel 1 (
        echo   🌐 启动 Gateway :9000
        start /B "" java -jar "%%f" > "log\gateway.log" 2>&1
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
        start /B "" java -jar "%%f" > "log\auth.log" 2>&1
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
        start /B "" java -jar "%%f" > "log\system.log" 2>&1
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
        start /B "" java -jar "%%f" > "log\ai.log" 2>&1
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
echo   💡 关闭窗口即可自动停止所有服务，日志位于 log/ 目录下
echo.

pause >nul

:: ============================================
:: 停止所有服务（按端口 + 按窗口标题）
:: ============================================
echo.
echo   🛑 正在停止所有服务...

:: 按端口杀
for %%p in (9000 9001 9002 9003) do (
    for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%%p" ^| findstr "LISTENING"') do (
        if not "%%a"=="0" (
            taskkill /pid %%a /f >nul 2>&1
        )
    )
)

:: 按窗口标题杀（兜底）
for %%s in (yolen-gateway yolen-auth yolen-system yolen-ai) do (
    for /f "tokens=2" %%a in ('tasklist /fi "WINDOWTITLE eq %%s" 2^>nul ^| findstr /r "[0-9]"') do (
        taskkill /pid %%a /f >nul 2>&1
    )
)

echo   ✅ 已全部停止
echo.
pause
