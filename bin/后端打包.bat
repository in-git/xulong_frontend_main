@echo off

cd ../vanv
mvn package -Dmaven.test.skip=true -Pwindows

pause
