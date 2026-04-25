@echo off
echo ============================================
echo    Java E-Commerce System - Build Script
echo ============================================

:: Create output directory
if not exist "out" mkdir out

echo [1/3] Compiling Java sources...
javac -encoding UTF-8 -d out --source-path src -cp src ^
  src\ecommerce\model\User.java ^
  src\ecommerce\model\Product.java ^
  src\ecommerce\model\CartItem.java ^
  src\ecommerce\model\Cart.java ^
  src\ecommerce\model\OrderItem.java ^
  src\ecommerce\model\Order.java ^
  src\ecommerce\exception\AuthenticationException.java ^
  src\ecommerce\exception\ProductNotFoundException.java ^
  src\ecommerce\exception\InsufficientStockException.java ^
  src\ecommerce\exception\PaymentException.java ^
  src\ecommerce\service\UserServiceInterface.java ^
  src\ecommerce\service\ProductServiceInterface.java ^
  src\ecommerce\service\UserService.java ^
  src\ecommerce\service\ProductService.java ^
  src\ecommerce\service\CartService.java ^
  src\ecommerce\service\OrderService.java ^
  src\ecommerce\util\ConsoleHelper.java ^
  src\ecommerce\util\DisplayHelper.java ^
  src\ecommerce\main\MainApp.java

if %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Compilation failed!
    pause
    exit /b 1
)

echo [2/3] Creating JAR...
jar --create --file EcommerceSystem.jar --main-class ecommerce.main.MainApp -C out .

echo [3/3] Done!
echo.
echo  Run with:  java -jar EcommerceSystem.jar
echo  OR     :   java -cp out ecommerce.main.MainApp
echo ============================================
pause
