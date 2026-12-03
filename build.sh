#!/bin/sh
# Compile backend + frontend into ./out and run the kiosk
set -e
mkdir -p out
javac -d out backend/src/kiosk/backend/*.java frontend/src/kiosk/frontend/*.java
java -cp out kiosk.frontend.Main
