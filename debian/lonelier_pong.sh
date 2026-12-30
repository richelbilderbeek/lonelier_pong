#!/bin/sh
folder=/usr/share/lonelier-pong
exec java -cp "${folder}/lonelier_pong.jar:${folder}/core.jar" lonelier_pong "$@"
