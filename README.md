# TrackBit · E19-LaCompetencia v0.3

## Requisitos

- JDK 21 o superior.
- Windows, Linux o macOS.
- JavaFX está incluido en el `.jar`.

## Instalación y arranque

1. Descomprime el ZIP sin cambiar la estructura.
2. Sitúa `E19-LaCompetencia_v0.3.jar` en una carpeta con permisos de escritura.
3. Ejecuta:

```bat
java -jar E19-LaCompetencia_v0.3.jar
```

La base de datos `trackbit.db` se crea automáticamente junto al `.jar` si no existe. Para usar otro fichero:

```bat
java -Dtrackbit.db=C:\ruta\trackbit.db -jar E19-LaCompetencia_v0.3.jar
```

Para restaurar los datos de prueba, detén la aplicación, elimina `trackbit.db` y vuelve a arrancar.

## Acceso de prueba

- Usuario: `secretaria`
- Contraseña: `ClavePrueba2026`

## Compilación

Instala Maven y ejecuta:

```bat
mvn clean package
```

El ejecutable se genera como `target/E19-LaCompetencia_v0.3.jar`.

## Alcance

Funcionan el acceso, navegación, inventario, usuarios, préstamos e incidencias de consulta. Devolver préstamos, cerrar incidencias y exportar/imprimir informes muestran «Disponible en la próxima versión».
