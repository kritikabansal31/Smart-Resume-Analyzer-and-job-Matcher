@REM Maven Wrapper for Windows
@echo off
set MAVEN_WRAPPER_JAR="%~dp0.mvn\wrapper\maven-wrapper.jar"
set MAVEN_WRAPPER_PROPERTIES="%~dp0.mvn\wrapper\maven-wrapper.properties"

for /f "tokens=*" %%i in ('java -version 2^>^&1') do set JAVA_VERSION_STR=%%i
if not defined JAVA_HOME (
  echo ERROR: JAVA_HOME not set. Please install Java 17 or later.
  exit /b 1
)

if exist %MAVEN_WRAPPER_JAR% (
  "%JAVA_HOME%\bin\java" -jar %MAVEN_WRAPPER_JAR% %*
) else (
  echo Downloading Maven Wrapper...
  "%JAVA_HOME%\bin\java" -Dmaven.multiModuleProjectDirectory="%~dp0" ^
    -Dmaven.wrapper.jarPath="%MAVEN_WRAPPER_JAR%" ^
    -Dmaven.wrapper.propertiesPath="%MAVEN_WRAPPER_PROPERTIES%" ^
    org.apache.maven.wrapper.MavenWrapperMain %*
)
