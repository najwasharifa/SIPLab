@echo off
setlocal
cd /d "%~dp0"
if not exist "db.properties" copy "db.properties.example" "db.properties" >nul
if not exist "lib" mkdir lib
set "JAR=lib\mysql-connector-j-8.4.0.jar"
if not exist "%JAR%" if exist "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" copy "%USERPROFILE%\.m2\repository\com\mysql\mysql-connector-j\8.4.0\mysql-connector-j-8.4.0.jar" "%JAR%" >nul
if not exist "%JAR%" (
 echo Mengunduh driver JDBC resmi dari Maven Central...
 powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -UseBasicParsing 'https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar' -OutFile 'lib/mysql-connector-j-8.4.0.jar.tmp'"
 if errorlevel 1 goto gagal
 move /y "%JAR%.tmp" "%JAR%" >nul
)
where javac >nul 2>&1 || goto gagal
if not exist out mkdir out
powershell -NoProfile -Command "Get-ChildItem 'src/main/java' -Recurse -Filter '*.java' | ForEach-Object { (Resolve-Path -Relative -LiteralPath $_.FullName).Replace('\','/') } | Set-Content -Encoding ASCII -LiteralPath (Join-Path $env:TEMP 'siplab-sources.txt')"
if errorlevel 1 goto gagal
javac --release 17 -encoding UTF-8 -cp "%JAR%" -d out @"%TEMP%\siplab-sources.txt"
if errorlevel 1 goto gagal
java -cp "out;%JAR%" id.ac.umk.siplab.App
if errorlevel 1 goto gagal
exit /b 0
:gagal
echo Gagal. Periksa internet, JDK dan pesan di atas.
pause
exit /b 1
