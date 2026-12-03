@echo off
if not exist out mkdir out
javac -d out backend\src\kiosk\backend\*.java frontend\src\kiosk\frontend\*.java
if errorlevel 1 exit /b 1
java -cp out kiosk.frontend.Main
