# CoopeTica R.L. – Sistema de gestión

**Curso:** BIS04 · Programación II · Proyecto Programado (30 %)
**Universidad Latina de Costa Rica** · Escuela de Ingeniería de Sistemas · Cuatrimestre C3-2026

## Integrantes

| Nombre completo |
|---|
| Leonardo von Borries Suarez |
| Eithan Stiff Cedeño |

## Descripción

CoopeTica R.L. es una cooperativa de ahorro y crédito con varias sucursales. Este sistema de escritorio
(Java + Swing) reemplaza las hojas de cálculo sueltas: centraliza sucursales y asociados, controla el saldo de
aportes, administra cuentas de ahorro y corrientes, genera automáticamente las cuotas mensuales de cada préstamo,
produce reportes en archivo de texto y conserva toda la información entre sesiones en archivos de texto.

## Requisitos

- JDK 25 (el código no usa nada posterior a Java 17, pero el proyecto está configurado para JDK 25).
- Apache NetBeans (versión que soporte JDK 25) con proyecto Ant "Java Application".
- JUnit 5 (biblioteca "JUnit 5" de NetBeans) solo para ejecutar las pruebas.

## Cómo ejecutarlo (paso a paso)

1. `git clone https://github.com/<usuario>/bis04-coopetica-von-borries-cedeno.git`
2. En NetBeans: **File ▸ Open Project…** y elija la carpeta clonada (el proyecto se llama *CoopeTica*).
   - Si NetBeans no reconoce la carpeta como proyecto, use **File ▸ New Project ▸ Java with Ant ▸ Java
     Application with Existing Sources**, indique `src` como carpeta de fuentes y `test` como carpeta de pruebas.
3. Verifique que la plataforma del proyecto sea JDK 25 (**clic derecho ▸ Properties ▸ Libraries ▸ Java Platform**).
4. **Run ▸ Run Project (F6)**. La clase principal es `coopetica.Main`; se abre la ventana principal.
5. Para ver el sistema con datos: botón **Cargar datos desde una carpeta…** y elegir `datos/ejemplo`.
6. Para ejecutar las pruebas: **Run ▸ Test Project (Alt+F6)**.

Alternativa por consola (JDK 25 instalado, desde la raíz del repositorio):

```bash
mkdir -p build/classes
javac -encoding UTF-8 -d build/classes $(find src -name '*.java')
java -cp build/classes coopetica.Main
```

Los archivos de datos se crean solos en la carpeta `datos/` la primera vez que se abre el programa.

## Estado del proyecto

| # | Módulo | Estado |
|---|---|---|
| 1 | Sucursales | _Completo_ |
| 2 | Asociados | _Completo_ |
| 3 | Aportes | _Completo_ |
| 4 | Cuentas | _Completo_ |
| 5 | Préstamos | _Completo_ |
| 6 | Cuotas | _Completo_ |
| 7 | Persistencia | _Completo_ |
| 8 | Reportes | _Completo_ |


## Documentación

- Manual técnico: `docs/manual-tecnico.pdf`
- Manual de usuario: `docs/manual-usuario.pdf`
- Diagrama de clases (PlantUML): `docs/modelo.puml`
