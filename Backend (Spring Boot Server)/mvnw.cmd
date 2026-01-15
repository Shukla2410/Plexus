@REM Maven Wrapper batch script for Windows
@REM This downloads and uses Maven automatically without requiring installation

@echo off
setlocal

set MAVEN_VERSION=3.9.6
set MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_HOME=%USERPROFILE%\.m2\wrapper\apache-maven-%MAVEN_VERSION%

if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Downloading Maven %MAVEN_VERSION%...
    
    if not exist "%USERPROFILE%\.m2\wrapper" mkdir "%USERPROFILE%\.m2\wrapper"
    
    powershell -Command "Invoke-WebRequest -Uri '%MAVEN_URL%' -OutFile '%USERPROFILE%\.m2\wrapper\maven.zip'"
    
    echo Extracting Maven...
    powershell -Command "Expand-Archive -Path '%USERPROFILE%\.m2\wrapper\maven.zip' -DestinationPath '%USERPROFILE%\.m2\wrapper' -Force"
    
    del "%USERPROFILE%\.m2\wrapper\maven.zip"
    
    echo Maven installed to %MAVEN_HOME%
)

"%MAVEN_HOME%\bin\mvn.cmd" %*
