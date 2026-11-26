@echo off
chcp 65001 >nul
title Coffee Shop POS - Launcher
echo Starting Java Aroma Coffee Shop POS...
start javaw -Dfile.encoding=UTF-8 -cp "bin;lib/*" com.coffeeshop.App
exit
