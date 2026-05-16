@echo off
echo === Instalando dependencias Python para Word completo ===
pip install python-docx pillow cairosvg
echo.
echo === Generando documento Word con diagrama ===
python "%~dp0generar_documento_word.py"
echo.
echo === Compilando y probando API ===
cd /d "%~dp0.."
mvn test
echo.
echo === Listo ===
pause
