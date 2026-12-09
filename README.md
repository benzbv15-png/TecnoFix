# TecnoFix — Sistema de Gestión de Servicio Técnico (EFT DSY1102)

Aplicación de escritorio desarrollada en **Java 21 + JavaFX 21 + MySQL (JDBC)** bajo arquitectura **MVC + DAO/Repository** para gestionar órdenes de reparación de **Notebooks** y **Smartphones**.

## Conexión a MySQL (sin contraseña, igual que XAMPP por defecto)
- **Host / Puerto:** `localhost:3306`
- **Base de datos:** `tecnofix`
- **Usuario:** `root`
- **Contraseña:** `""` (vacía)

## Ejecución rápida
1. Inicia **Apache** y **MySQL** en XAMPP.
2. En **phpMyAdmin → Importar**, selecciona `scripts/script.sql` y haz clic en **Importar**.
3. Abre la carpeta `TecnoFix` en **IntelliJ IDEA** seleccionando **`pom.xml`** → **Open as Project**.
4. Haz clic derecho en **`pom.xml`** → **Maven → Sync Project**.
5. Abre `src/main/java/cl/duoc/tecnofix/app/Launcher.java` y presiona **Run (`▶`)**.
