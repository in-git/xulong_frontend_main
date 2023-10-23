@echo off

cd ../vanv
mvn package -Dmaven.test.skip=true -Pwindows -Dxjar.password=SUNLUX@2023

pause
