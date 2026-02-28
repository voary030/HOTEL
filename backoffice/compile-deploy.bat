# Script de compilation et déploiement - Windows
# Exécuter avec : .\compile-deploy.bat

@echo off
echo ========================================
echo Compilation et Deploiement Back-Office
echo ========================================
echo.

REM Vérifier Java
echo [1/5] Verification de Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERREUR: Java n'est pas installe ou pas dans le PATH
    pause
    exit /b 1
)
echo ✓ Java OK

REM Vérifier CATALINA_HOME
echo [2/5] Verification de Tomcat...
if not defined CATALINA_HOME (
    echo ERREUR: CATALINA_HOME n'est pas defini
    echo Definissez-le avec: set CATALINA_HOME=C:\chemin\vers\tomcat
    pause
    exit /b 1
)
echo ✓ Tomcat trouve: %CATALINA_HOME%

REM Créer les répertoires
echo [3/5] Creation des repertoires...
if not exist build mkdir build
if not exist build\classes mkdir build\classes
if not exist dist mkdir dist
echo ✓ Repertoires crees

REM Compiler
echo [4/5] Compilation des sources Java...
javac -d build\classes ^
      -cp "%CATALINA_HOME%\lib\servlet-api.jar;webapp\WEB-INF\lib\*" ^
      -encoding UTF-8 ^
      entity\*.java ^
      util\*.java ^
      urlAnnotations\*.java ^
      testController\*.java ^
      Main\*.java

if %errorlevel% neq 0 (
    echo ERREUR: Echec de la compilation
    pause
    exit /b 1
)
echo ✓ Compilation reussie

REM Créer le WAR
echo [5/5] Creation du fichier WAR...

REM Copier web.xml
xcopy webapp\WEB-INF build\classes\WEB-INF\ /E /I /Y >nul

REM Copier les JSP et autres ressources
xcopy webapp\*.jsp build\classes\ /S /Y >nul
if exist webapp\css xcopy webapp\css build\classes\css\ /E /I /Y >nul
if exist webapp\js xcopy webapp\js build\classes\js\ /E /I /Y >nul
if exist webapp\reservation xcopy webapp\reservation build\classes\reservation\ /E /I /Y >nul

REM Créer le WAR
cd build\classes
jar -cvf ..\..\dist\hotel-backoffice.war * >nul 2>&1
cd ..\..

if not exist dist\hotel-backoffice.war (
    echo ERREUR: Echec de la creation du WAR
    pause
    exit /b 1
)
echo ✓ WAR cree: dist\hotel-backoffice.war

REM Déployer
echo.
echo Deploiement sur Tomcat...
copy dist\hotel-backoffice.war "%CATALINA_HOME%\webapps\" /Y
echo ✓ Deploiement termine

echo.
echo ========================================
echo Build et deploiement reussis!
echo ========================================
echo Application disponible sur:
echo http://localhost:8082/hotel-backoffice
echo.
echo Pour voir les logs: %CATALINA_HOME%\logs\catalina.out
echo.
pause
