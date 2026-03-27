@echo off
chcp 65001 >nul

REM 鏋勫缓 MySQL 闀滃儚
echo 馃敤 Building custom MySQL image with init data...

REM 璁剧疆闀滃儚鍚嶇О鍜岀増鏈?set IMAGE_NAME=liexiot/mysql
set IMAGE_TAG=8.0-init

REM 鏋勫缓闀滃儚
docker build -t %IMAGE_NAME%:%IMAGE_TAG% -f docker/mysql/Dockerfile docker/mysql/

REM 妫€鏌ユ瀯寤虹粨鏋?if %errorlevel% equ 0 (
    echo 鉁?MySQL image built successfully: %IMAGE_NAME%:%IMAGE_TAG%
    echo.
    echo 馃摛 Push to registry:
    echo    docker push %IMAGE_NAME%:%IMAGE_TAG%
) else (
    echo 鉂?Build failed!
    exit /b 1
)

pause

