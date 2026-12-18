@echo off
setlocal
set "MAVEN_HOME=%~dp0..\.maven\maven-3.9.15"
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo Maven 3.9.15 was not found at "%MAVEN_HOME%".
  echo Install Maven there or update MAVEN_HOME in mvnw.cmd.
  exit /b 1
)
call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%
