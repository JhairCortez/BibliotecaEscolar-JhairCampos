# Sistema de Gestión de Biblioteca Escolar

Proyecto individual desarrollado bajo arquitectura estricta de **3 capas** en **Java 21**, **Java Swing puro** y **MySQL (XAMPP)**.

- **Autor:** CORTEZ PEÑA JHAIR ANDERSON
- **Materia:** Programación II
- **Institución:** Universidad Católica Boliviana "San Pablo"
- **Gestión:** 2026

---

## Arquitectura del Proyecto (3 Capas Estrictas)

```text
Biblioteca_Jhair/
├── adds/
│   └── mysql-connector-j-8.4.0.jar      # Conector JDBC oficial de MySQL
├── bin/                                 # Clases compiladas (ignorado en Git)
├── datos_biblioteca/                    # Bitácora, reportes TXT UTF-8 y respaldos .dat (runtime)
├── ejecutable/
│   ├── BibliotecaEscolar.jar            # JAR ejecutable con driver JDBC empaquetado
│   └── Ejecutar_Biblioteca.bat          # Lanzador directo en Windows
├── sql/
│   └── db_biblioteca_escolar.sql        # Esquema InnoDB (6 tablas) + datos iniciales realistas
├── src/
│   ├── Datos/                           # Persistencia MySQL (JDBC ACID), TXT UTF-8 y binario (.dat)
│   │   ├── dConexion.java
│   │   ├── daoLibro.java
│   │   ├── daoSocio.java
│   │   ├── daoPrestamo.java
│   │   ├── daoDevolucion.java
│   │   ├── daoMulta.java
│   │   ├── dArchivoTexto.java
│   │   └── dRepositorioBinario.java
│   ├── Logica/                          # 14 clases e interfaces exactas del diagrama PlantUML
│   │   ├── ICalculoMulta.java
│   │   ├── IReportable.java
│   │   ├── Socio.java
│   │   ├── Estudiante.java
│   │   ├── Docente.java
│   │   ├── Libro.java
│   │   ├── Prestamo.java
│   │   ├── DetallePrestamo.java
│   │   ├── Devolucion.java
│   │   ├── Multa.java
│   │   ├── MultaEstandar.java
│   │   ├── MultaExonerada.java
│   │   ├── ReporteLibrosSolicitados.java
│   │   └── SistemaBiblioteca.java
│   └── Presentacion/                    # Interfaz gráfica 100% Java Swing puro
│       ├── pUtil.java
│       ├── pInicio.java
│       ├── pDashboard.java
│       ├── pLibros.java
│       ├── pSocios.java
│       ├── pPrestamos.java
│       ├── pDevolucionesMultas.java
│       └── pReportes.java
├── .project / .classpath / .settings/   # Compatibilidad directa con Eclipse IDE (Java 21)
└── .vscode/                             # Compatibilidad directa con Visual Studio Code
```

### Reglas de Independencia entre Capas
- `Logica/` **no importa** `javax.swing`, `java.awt` ni `java.sql`.
- `Datos/` **no importa** `javax.swing` ni `java.awt`.
- `Presentacion/` **no importa** nada de `Datos` ni `java.sql`; toda operación pasa exclusivamente por `SistemaBiblioteca`.

---

## Requisitos Previos

1. **JDK 21** instalado y configurado.
2. **XAMPP** con el servicio **MySQL** activo en el puerto `3306` (`usuario: root`, `contraseña: ""`).
3. Importar la base de datos inicial:
   ```powershell
   & "C:\xampp\mysql\bin\mysql.exe" -u root --default-character-set=utf8mb4 -e "SOURCE sql/db_biblioteca_escolar.sql"
   ```

---

## Ejecución del Proyecto

### 1. Ejecutable directo (Windows)
Ejecute doble clic sobre `ejecutable\Ejecutar_Biblioteca.bat` o ejecute desde terminal:
```powershell
java -Dfile.encoding=UTF-8 -jar ejecutable\BibliotecaEscolar.jar
```

### 2. Desde Visual Studio Code
Abra la carpeta del proyecto en VS Code y presione **F5** (configuración predefinida en `.vscode/launch.json`).

### 3. Desde Eclipse IDE
Importe el proyecto mediante *File → Import → Existing Projects into Workspace* y ejecute `Presentacion.pInicio` como *Java Application*.

---

## Funcionalidades Principales

- **Dashboard:** 6 tarjetas KPI en vivo y tabla de préstamos activos/vencidos.
- **Libros:** Búsqueda por Título, Autor o Categoría, CRUD completo y validación de unicidad de ISBN-10 / ISBN-13.
- **Socios:** Gestión polimórfica de `Estudiante` (límite 3 préstamos, RUDE único) y `Docente` (límite 5 préstamos, Ítem único), activación/desactivación y ficha detallada.
- **Préstamos:** Carrito multi-ejemplar con transacciones ACID, bloqueo `SELECT ... FOR UPDATE` sobre `libros.stock_disponible` y bloqueo automático ante socio inactivo, multas pendientes, límite alcanzado o falta de stock.
- **Devoluciones y Multas:** Cálculo de retraso con `ChronoUnit.DAYS`, reposición atómica de stock, aplicación polimórfica de `ICalculoMulta` (`MultaEstandar` con tarifa diaria configurable vs `MultaExonerada` con motivo y monto `Bs. 0.00`), vista previa antes de confirmar, registro de pagos y exportación de comprobantes TXT UTF-8.
- **Reportes y Respaldos:** Ranking de libros más solicitados por rango de fechas, exportación UTF-8, visor de bitácora (`datos_biblioteca/bitacora.txt`) y generación/lectura de respaldos binarios completos (`.dat`) mediante `ObjectOutputStream` y `ObjectInputStream`.
