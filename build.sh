#!/bin/bash
echo "============================================"
echo "   Java E-Commerce System - Build Script"
echo "============================================"

mkdir -p out

echo "[1/3] Compiling..."
find src -name "*.java" | xargs javac -d out --source-path src

if [ $? -ne 0 ]; then
  echo "[ERROR] Compilation failed!"
  exit 1
fi

echo "[2/3] Creating JAR..."
jar --create --file EcommerceSystem.jar --main-class ecommerce.main.MainApp -C out .

echo "[3/3] Build complete!"
echo ""
echo "  Run with:  java -jar EcommerceSystem.jar"
echo "  OR      :  java -cp out ecommerce.main.MainApp"
echo "============================================"
