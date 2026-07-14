@echo off
chcp 65001 >nul
title YoLen Cloud 停止器

echo.
echo   ╔══════════════════════════════════════╗
echo   ║     YoLen Cloud 微服务一键停止        ║
echo   ╚══════════════════════════════════════╝
echo.

:: ============================================
:: 按窗口标题杀进程
:: ============================================
for %%s in (yolen-gateway yolen-auth yolen-system yolen-ai) do (
    echo   🔍 %%s ...
    taskkill /fi "WINDOWTITLE eq %%s" /f >nul 2>&1
    if errorlevel 1 (
        echo       ✅ 已关闭
    ) else (
        echo       ⚠️  未在运行
    )
)

echo.
echo   ✅ 已全部停止
echo.

pause
