chcp 65001
@echo off

cd ../vanv/epts
mvn spring-boot:run -Dspring-boot.run.jvmArguments="--add-opens java.base/jdk.internal.loader=ALL-UNNAMED --add-opens java.base/java.lang=ALL-UNNAMED --add-opens java.base/java.net=ALL-UNNAMED" -Ptest

pause
