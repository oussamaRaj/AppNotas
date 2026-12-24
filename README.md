# AppNotas

Aplicación de Android para escribir notas y encontrarlas rápido. Está hecha en Kotlin y las notas se guardan en el móvil.

![Tres pantallas de AppNotas: la lista de notas, una nota abierta y la lista en modo oscuro](capturas.png)

## Qué hace

- **Escribir y cambiar notas**, cada una con su categoría: Personal, Estudios, Trabajo o Ideas.
- **Buscar** sin preocuparse por las tildes ni las mayúsculas: "examen" encuentra "Exámenes".
- **Filtrar** por categoría y **fijar** arriba las notas importantes.
- **Borrar** deslizando la nota hacia un lado, con la opción de deshacer.
- **Compartir** una nota con otra aplicación.
- **Avisar** si sales con cambios sin guardar.

Tiene modo claro y oscuro, y en pantallas anchas muestra las notas en dos columnas.

## Tecnologías

Kotlin, SQLite, RecyclerView y Material Design 3. Pruebas con JUnit y Espresso. Funciona desde Android 7.1.

## Cómo está organizada

- `MainActivity`: la lista, el buscador y las categorías
- `EditarNotaActivity`: la pantalla para escribir una nota
- `BaseNotas`: guarda y lee las notas en SQLite
- `FiltroNotas`: decide qué notas se ven y en qué orden
- `AdaptadorNotas` y `ViewHolderNota`: muestran cada nota en la lista
- `DeslizarParaBorrar`: el gesto de borrar

## Cómo ejecutarla

1. Descarga el proyecto y ábrelo en Android Studio.
2. Espera a que termine de sincronizar Gradle.
3. Elige un emulador o tu móvil y pulsa **Run**.

## Pruebas

- `app/src/test`: el buscador, los filtros y las fechas. No necesitan móvil.
- `app/src/androidTest`: la base de datos y el uso completo de la aplicación, en un móvil o emulador. Usan una base de datos aparte, así que no tocan tus notas. Android Studio desinstala la aplicación al terminarlas: ejecútalas en un emulador, no en el móvil donde guardes tus notas.

## Autor

Oussama Rajil. El diseño y parte del código están hechos con ayuda de Claude, una herramienta de IA.

La letra es [Funnel](https://github.com/Dicotype/Funnel), con licencia SIL Open Font (`licencias/Funnel-OFL.txt`).
