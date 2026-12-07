# Chạy ứng dụng với SQL Server Windows Authentication (cần DLL mssql-jdbc_auth trong PATH)
$authDllDir = Join-Path $env:USERPROFILE '.m2\repository\com\microsoft\sqlserver\mssql-jdbc_auth\13.6.2.x64'
$env:PATH = "$authDllDir;$env:PATH"
mvn spring-boot:run
