@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup script for Windows
@REM ----------------------------------------------------------------------------
@if "%DEBUG%"=="" @echo off
setlocal enabledelayedexpansion

set "MAVEN_PROJECTBASEDIR=%CD%"
set "MVNW_VERBOSE=false"

if not defined M2_HOME goto findM2Home
set "M2_HOME=%M2_HOME%"
goto runWrapper

:findM2Home
if exist "%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6-bin\*\apache-maven-3.9.6" (
    for /d %%i in ("%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6-bin\*") do set "M2_HOME=%%i\apache-maven-3.9.6"
    goto runWrapper
)
echo Maven not found, downloading via wrapper...
goto downloadMaven

:downloadMaven
set "MAVEN_ZIP=%TEMP%\maven-3.9.6-bin.zip"
if not exist "%MAVEN_ZIP%" (
    echo Downloading Maven from Aliyun mirror...
    powershell -Command "Invoke-WebRequest -Uri 'https://mirrors.aliyun.com/apache/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile '%MAVEN_ZIP%'"
)
set "MAVEN_HOME_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-3.9.6-bin\apache-maven-3.9.6"
if not exist "%MAVEN_HOME_DIR%" (
    echo Extracting Maven...
    mkdir "%MAVEN_HOME_DIR%" 2>nul
    powershell -Command "Expand-Archive -Path '%MAVEN_ZIP%' -DestinationPath '%MAVEN_HOME_DIR%\..' -Force"
)
set "M2_HOME=%MAVEN_HOME_DIR%"

:runWrapper
if not exist "%M2_HOME%\bin\mvn.cmd" goto error
set "MAVEN_OPTS=-Xmx1024m -XX:MaxMetaspaceSize=256m"
set "JAVA_HOME=%JAVA_HOME%"
"%M2_HOME%\bin\mvn.cmd" %*
goto end

:error
echo ERROR: Maven not found at %M2_HOME%
exit /b 1

:end
endlocal
