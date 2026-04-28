#!/bin/bash
echo "========================================"
echo "  校友社交平台 - 启动脚本"
echo "========================================"
echo ""

echo "[1/3] 检查环境..."
if ! command -v java &> /dev/null; then
    echo "[错误] 未找到Java，请安装JDK 1.8+"
    exit 1
fi
echo "Java已安装"

if ! command -v mysql &> /dev/null; then
    echo "[警告] 未在PATH中找到MySQL，请确保MySQL服务已启动"
else
    echo "MySQL已安装"
fi

if ! command -v node &> /dev/null; then
    echo "[警告] 未找到Node.js，前端将无法启动"
else
    echo "Node.js已安装"
fi

echo ""
echo "[2/3] 启动后端服务..."
echo "请确保MySQL数据库已创建，并执行了src/main/resources/db/init.sql脚本"
echo "数据库配置: localhost:3306/xiaoyou_social"
echo "用户名: root, 密码: root"
echo ""
echo "正在启动后端服务 (端口: 8080)..."
cd "$(dirname "$0")"
mvn spring-boot:run &
BACKEND_PID=$!

echo ""
echo "[3/3] 启动前端服务..."
if [ -d "$(dirname "$0")/frontend/node_modules" ]; then
    echo "前端依赖已安装，正在启动 (端口: 3000)..."
    cd "$(dirname "$0")/frontend"
    npm run dev &
    FRONTEND_PID=$!
else
    echo "前端依赖未安装，请先运行 npm install"
    echo ""
    echo "手动安装步骤:"
    echo "  1. cd frontend"
    echo "  2. npm install"
    echo "  3. npm run dev"
fi

echo ""
echo "========================================"
echo "  启动完成！"
echo "========================================"
echo ""
echo "后端地址: http://localhost:8080/api"
echo "前端地址: http://localhost:3000"
echo ""
echo "默认管理员账号: admin / 123456"
echo ""
echo "注意:"
echo "  - 请确保MySQL服务已启动"
echo "  - 请确保数据库已初始化"
echo "  - 请确保Elasticsearch已启动（可选，用于全文检索）"
echo ""
echo "按Ctrl+C停止服务"
wait $BACKEND_PID $FRONTEND_PID
