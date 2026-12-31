@echo off
cd /d "%~dp0"
if /i "%1"=="build" (
 if not exist out mkdir out
 javac -d out src\*.java
) else (
 java -cp "out;h2.jar" %1
)
