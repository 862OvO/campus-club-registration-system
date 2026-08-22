@echo off
setlocal

set "MVNW_VERSION=3.9.9"
set "MVNW_ROOT=%~dp0.mvn\wrapper"
set "MVNW_HOME=%MVNW_ROOT%\apache-maven-%MVNW_VERSION%"
set "MVNW_ARCHIVE=%MVNW_ROOT%\apache-maven-%MVNW_VERSION%-bin.zip"
set "MVNW_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVNW_VERSION%/apache-maven-%MVNW_VERSION%-bin.zip"

if not exist "%MVNW_HOME%\bin\mvn.cmd" (
  echo Downloading Apache Maven %MVNW_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; New-Item -ItemType Directory -Force -Path '%MVNW_ROOT%' | Out-Null; Invoke-WebRequest -Uri '%MVNW_URL%' -OutFile '%MVNW_ARCHIVE%'; Expand-Archive -LiteralPath '%MVNW_ARCHIVE%' -DestinationPath '%MVNW_ROOT%' -Force"
  if errorlevel 1 exit /b 1
)

call "%MVNW_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
