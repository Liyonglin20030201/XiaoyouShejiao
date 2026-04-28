@echo off
echo ========================================
echo   校友社交平台 - 启动脚本
echo ========================================
echo.

echo [1/3] 检查环境...
where java >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未找到Java，请安装JDK 1.8+
    exit /b 1
)
echo Java已安装

where mysql >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 未在PATH中找到MySQL，请确保MySQL服务已启动
) else (
    echo MySQL已安装
)

where node >nul 2>&1
if %errorlevel% neq 0 (
    echo [警告] 未找到Node.js，前端将无法启动
) else (
    echo Node.js已安装
)

echo.
echo [2/3] 启动后端服务...
echo 请确保MySQL数据库已创建，并执行了src/main/resources/db/init.sql脚本
echo 数据库配置: localhost:3306/xiaoyou_social
echo 用户名: root, 密码: root
echo.
echo 正在启动后端服务 (端口: 8080)...
cd /d "%~dp0"
start cmd /k "mvn spring-boot:run"

echo.
echo [3/3] 启动前端服务...
if exist "%~dp0frontend\node_modules" (
    echo 前端依赖已安装，正在启动 (端口: 3000)...
    cd /d "%~dp0frontend"
    start cmd /k "npm run dev"
) else (
    echo 前端依赖未安装，请先运行 npm install
    echo.
    echo 手动安装步骤:
    echo   1. cd frontend
    echo   2. npm install
    echo   3. npm run dev
)

echo.
echo ========================================
echo   启动完成！
echo ========================================
echo.
echo 后端地址: http://localhost:8080/api
echo 前端地址: http://localhost:3000
echo.
echo 默认管理员账号: admin / 123456
echo.
echo 注意:
echo   - 请确保MySQL服务已启动
echo   - 请确保数据库已初始化
echo   - 请确保Elasticsearch已启动（可选，用于全文检索）
echo.
pause
