# AppNotas

Aplicación de Android para escribir notas. La hice en Kotlin para practicar listas y el paso de datos entre pantallas.

## Qué hace

- Ver las notas en una lista.
- Añadir una nota con título y descripción. No deja guardar si falta alguno de los dos.
- Borrar una nota desde su menú.

Las notas se guardan solo mientras la aplicación está abierta. El siguiente paso es guardarlas en una base de datos con Room.

## Tecnologías

Kotlin, Android Studio, RecyclerView y ConstraintLayout. Funciona desde Android 7.1.

## Cómo está organizada

- `MainActivity`: la lista de notas y el botón de añadir
- `AddNotaActivity`: el formulario de una nota nueva
- `AdaptadorNotas` y `ViewHolderNota`: muestran cada nota en la lista

## Cómo ejecutarla

1. Descarga el proyecto y ábrelo en Android Studio.
2. Espera a que termine de sincronizar Gradle.
3. Elige un emulador o tu móvil y pulsa **Run**.

## Autor

Oussama Rajil
