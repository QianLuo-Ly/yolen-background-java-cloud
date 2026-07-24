#!/usr/bin/env bash
# =====================================================
#  🚀 YoLen Cloud 微服务启动脚本
#  Created: 2026-07-01
#  Usage:   ./start.sh [gateway|auth|system|ai|all]
#
#  功能：
#    1. 自动查找各模块 build/libs 下的 jar 包
#    2. 先杀旧进程（按端口 + jar名双重检查）
#    3. 按依赖顺序启动：gateway → auth → system → ai
# =====================================================

set -e

# 进入脚本所在目录的上级（项目根目录）
cd "$(dirname "$0")/.."

# ============================================
# 配置
# ============================================
LOG_DIR="log"
mkdir -p "$LOG_DIR"

# 服务定义：名称=端口:模块:日志文件
declare -A SERVICE_PORT
declare -A SERVICE_MODULE
declare -A SERVICE_LOG

SERVICE_PORT[gateway]=9000
SERVICE_MODULE[gateway]="yolen-gateway"
SERVICE_LOG[gateway]="$LOG_DIR/gateway.log"

SERVICE_PORT[auth]=9001
SERVICE_MODULE[auth]="yolen-auth"
SERVICE_LOG[auth]="$LOG_DIR/auth.log"

SERVICE_PORT[system]=9002
SERVICE_MODULE[system]="yolen-system"
SERVICE_LOG[system]="$LOG_DIR/system.log"

SERVICE_PORT[ai]=9003
SERVICE_MODULE[ai]="yolen-ai"
SERVICE_LOG[ai]="$LOG_DIR/ai.log"

# 启动顺序
START_ORDER=(gateway auth system ai)

# ============================================
# 🎨 工具函数
# ============================================
print_banner() {
    echo ""
    echo "  ╔══════════════════════════════════════╗"
    echo "  ║     🚀 YoLen Cloud 微服务启动器        ║"
    echo "  ╚══════════════════════════════════════╝"
    echo ""
}

# 按端口杀进程
kill_by_port() {
    local port=$1
    local name=$2

    local pid
    if command -v ss &>/dev/null; then
        pid=$(ss -tlnp 2>/dev/null | grep ":${port} " | sed -n 's/.*pid=\([0-9]*\).*/\1/p')
    elif command -v netstat &>/dev/null; then
        pid=$(netstat -tlnp 2>/dev/null | grep ":${port} " | awk '{print $NF}' | sed 's|/.*||')
    else
        echo "   ⚠️  未找到 ss/netstat 命令，跳过端口检测"
        return
    fi

    if [ -n "$pid" ] && [ "$pid" != "-" ]; then
        echo "   🔍 端口 ${port} 被 PID ${pid} 占用 → 正在终止..."
        kill "$pid" 2>/dev/null
        sleep 2
        if kill -0 "$pid" 2>/dev/null; then
            echo "   ⚠️  进程未响应，强制终止..."
            kill -9 "$pid" 2>/dev/null
            sleep 1
        fi
        echo "   ✅ 端口 ${port} 已释放"
    else
        echo "   ✅ 端口 ${port} 未被占用"
    fi
}

# 按 jar 名杀进程
kill_by_jar() {
    local module=$1
    local pids
    pids=$(ps -ef | grep "java.*${module}" | grep -v grep | awk '{print $2}')

    if [ -n "$pids" ]; then
        echo "   🔍 发现 ${module} 旧进程 → 正在终止..."
        for pid in $pids; do
            kill "$pid" 2>/dev/null
        done
        sleep 2
        # 强杀残留
        pids=$(ps -ef | grep "java.*${module}" | grep -v grep | awk '{print $2}')
        if [ -n "$pids" ]; then
            echo "   ⚠️  强制终止残留进程..."
            for pid in $pids; do
                kill -9 "$pid" 2>/dev/null
            done
            sleep 1
        fi
        echo "   ✅ ${module} 旧进程已全部终止"
    else
        echo "   ✅ 无 ${module} 旧进程"
    fi
}

# 等待服务就绪（轮询 /actuator/health）
wait_for_health() {
    local name=$1
    local port=${SERVICE_PORT[$name]}
    local url="http://localhost:${port}/actuator/health"
    local max_retries=20
    local interval=3

    echo "  ⏳ 等待服务就绪：${url}"
    for ((i=1; i<=max_retries; i++)); do
        if curl -sf "$url" > /dev/null 2>&1; then
            echo "  ✅ ${name} 就绪！(${i}s)"
            return 0
        fi
        sleep "$interval"
    done

    echo "  ❌ ${name} 启动超时，请查看日志"
    return 1
}

# 启动单个服务
start_service() {
    local name=$1
    local port=${SERVICE_PORT[$name]}
    local module=${SERVICE_MODULE[$name]}
    local logfile=${SERVICE_LOG[$name]}

    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "  📦 正在处理：${module}（端口 ${port}）"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"

    # 1. 找 jar（排除 sources.jar，Gradle 输出路径为 build/libs）
    local jar
    for f in "${module}"/build/libs/"${module}"-*.jar; do
        [ -f "$f" ] || continue
        case "$f" in *-sources.jar) continue ;; esac
        jar="$f"
        break
    done
    if [ -z "$jar" ]; then
        echo "  ❌ 找不到 ${module} 的 jar 包！请先执行 ./gradlew clean bootJar -x test"
        return 1
    fi
    echo "  📦 jar 包：${jar}"

    # 2. 杀旧进程
    kill_by_jar "$module"
    kill_by_port "$port"

    # 3. 启动
    echo "  🚀 启动中..."
    nohup java -jar "$jar" > "$logfile" 2>&1 &
    local new_pid=$!

    # 4. 等待启动
    if wait_for_health "$name"; then
        echo "  ✅ ${module} 启动成功！(PID: ${new_pid})"
        echo "  📝 日志：tail -f ${logfile}"
    else
        echo "  ❌ ${module} 启动失败，请查看日志："
        echo "     tail -20 ${logfile}"
        return 1
    fi
}

# ============================================
# 📋 交互菜单
# ============================================
show_menu() {
    echo "  请选择操作："
    echo "    ┌────────────────────────────────────┐"
    echo "    │  1  🚀  重启全部服务                 │"
    echo "    │  2  🌐  重启 Gateway（9000）        │"
    echo "    │  3  🔐  重启 Auth（9001）           │"
    echo "    │  4  ⚙️   重启 System（9002）        │"
    echo "    │  5  🤖  重启 AI（9003）             │"
    echo "    │  0  ❌  退出                        │"
    echo "    └────────────────────────────────────┘"
    echo -n "  请输入数字 [0-5]："
}

# ============================================
# 📋 主流程
# ============================================
print_banner

# 如果有命令行参数，直接走非交互模式
if [ -n "${1:-}" ]; then
    TARGET="$1"
    case "$TARGET" in
        all)
            echo "📋 即将按顺序启动全部微服务..."
            echo ""
            for svc in "${START_ORDER[@]}"; do
                if ! start_service "$svc"; then
                    echo ""
                    echo "⚠️  ${SERVICE_MODULE[$svc]} 启动异常，后续服务跳过"
                    exit 1
                fi
            done
            ;;
        gateway|auth|system|ai)
            start_service "$TARGET"
            ;;
        *)
            echo "❌ 未知服务：${TARGET}"
            echo "   可用：gateway | auth | system | ai | all"
            exit 1
            ;;
    esac
else
    # 交互模式：显示菜单选择
    while true; do
        echo ""
        show_menu
        read -r CHOICE
        echo ""
        case "$CHOICE" in
            1)
                echo "📋 即将按顺序启动全部微服务..."
                echo ""
                for svc in "${START_ORDER[@]}"; do
                    if ! start_service "$svc"; then
                        echo ""
                        echo "⚠️  ${SERVICE_MODULE[$svc]} 启动异常，后续服务跳过"
                        exit 1
                    fi
                done
                break
                ;;
            2)
                start_service "gateway"
                break
                ;;
            3)
                start_service "auth"
                break
                ;;
            4)
                start_service "system"
                break
                ;;
            5)
                start_service "ai"
                break
                ;;
            0)
                echo "👋 已取消"
                exit 0
                ;;
            *)
                echo "⚠️  无效选择，请重新输入"
                ;;
        esac
    done
fi

# 启动成功后统一展示信息
echo ""
echo "╔══════════════════════════════════════╗"
echo "║     🎉 微服务启动完成！                 ║"
echo "╠══════════════════════════════════════╣"
echo "║  🌐 Gateway : http://localhost:9000  ║"
echo "║  🔐 Auth    : http://localhost:9001  ║"
echo "║  ⚙️ System  : http://localhost:9002  ║"
echo "║  🤖 AI      : http://localhost:9003  ║"
echo "╠══════════════════════════════════════╣"
echo "║  📖 接口文档：                         ║"
echo "║  http://localhost:9001/swagger-ui.html  ║"
echo "║  http://localhost:9002/swagger-ui.html  ║"
echo "║  http://localhost:9003/swagger-ui.html  ║"
echo "╚══════════════════════════════════════╝"
echo ""
echo "💡 常用命令："
echo "   查看日志：tail -f ${LOG_DIR}/*.log"
echo "   停止服务：./deploy/stop.sh"
echo ""
