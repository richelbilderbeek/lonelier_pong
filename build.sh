#!/bin/bash
#
# Build the game, in the folder 'build'.
# Needs a JDK and Processing: run './download_processing.sh' first
#
# Usage, from the project root:
#
#   ./build.sh
#   java -cp build/lonelier_pong.jar:build/core.jar lonelier_pong
set -e

if [ ! -e processing-4.3 ]
then
  echo "Processing not found, run './download_processing.sh' first"
  exit 1
fi

# Processing needs the sketch in a folder with the same name
rm -rf build
mkdir -p build/sketch/lonelier_pong
cp lonelier_pong.pde build/sketch/lonelier_pong/
./processing-4.3/processing-java --sketch="${PWD}/build/sketch/lonelier_pong" --output="${PWD}/build/classes" --force --build

cp processing-4.3/core/library/core.jar build/
jar --create --file build/lonelier_pong.jar --main-class lonelier_pong -C build/classes lonelier_pong.class
