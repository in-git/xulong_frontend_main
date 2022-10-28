@echo off

cd %~dp0
cd ../vanv

mvn spring-boot:run
pause