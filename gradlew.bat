@echo off
setlocal

if "%JAVA_HOME%"=="" (
  echo JAVA_HOME is not set and no 'java' command could be found in your PATH.
  exit /b 1
)

set CLASSPATH=%~dp0\gradle\wrapper\gradle-wrapper.jar

if not exist "%CLASSPATH%" (
  echo Missing gradle-wrapper.jar. Run "gradle wrapper" once with a local Gradle install.
  exit /b 1
)

"%JAVA_HOME%\bin\java" -Xmx64m -Xms64m %JAVA_OPTS% %GRADLE_OPTS% -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
