@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
cd /d "%~dp0"
set "JAVAC=C:\Program Files\Java\jdk-27\bin\javac.exe"
set "JAVA=C:\Program Files\Java\jdk-27\bin\java.exe"
if not exist "%JAVAC%" set "JAVAC=javac"
if not exist "%JAVA%" set "JAVA=java"

if not exist out mkdir out
if exist sources.tmp del sources.tmp
for /R src %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!" >> sources.tmp
)
for /R test %%f in (*.java) do (
    set "p=%%f"
    echo "!p:\=/!" >> sources.tmp
)
"%JAVAC%" -encoding UTF-8 -d out @sources.tmp
set ERR=%errorlevel%
del sources.tmp
if %ERR% neq 0 exit /b %ERR%
"%JAVA%" -ea -Dfile.encoding=UTF-8 -cp out com.eventsphere.EventSphereTestSuite
