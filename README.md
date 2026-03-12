# PokeApi - Pokédex Pro 

Una aplicación de Android moderna construida con **Jetpack Compose** que consume la [PokéAPI](https://pokeapi.co/) para mostrar información detallada sobre Pokémon.

## Características

- **Exploración de Pokémon:** Lista paginada de Pokémon con sus sprites oficiales.
- **Búsqueda Avanzada:** Filtra Pokémon por nombre, ID o tipo (ej. fuego, agua).
- **Detalles Completos:** Visualización de estadísticas, tipos y habilidades de cada Pokémon.
- **Favoritos:** Opción para marcar Pokémon favoritos (persistencia local).
- **Interfaz Dinámica:** La interfaz cambia de color según el tipo principal del Pokémon.
- **Diseño Moderno:** Implementación con **Material Design 3**.

##  Tecnologías Utilizadas

- **Kotlin:** Lenguaje de programación principal.
- **Jetpack Compose:** Kit de herramientas moderno para construir interfaces de usuario nativas.
- **Retrofit:** Cliente HTTP para el consumo de la API REST.
- **Room:** Biblioteca de persistencia para guardar favoritos localmente.
- **Coil:** Carga de imágenes optimizada y asíncrona.
- **ViewModel & StateFlow:** Gestión de estado siguiendo la arquitectura MVVM.
- **Navigation Compose:** Navegación entre pantallas de forma declarativa.

## Arquitectura

El proyecto sigue los principios de **Clean Architecture** y el patrón **MVVM (Model-View-ViewModel)**:

- **UI:** Pantallas y componentes construidos con Compose.
- **Domain:** Modelos de datos de la lógica de negocio.
- **Data:** Implementación de repositorios, servicios de Retrofit y base de datos Room.

##  Instalación

1. Clona este repositorio.
2. Abre el proyecto en **Android Studio (Ladybug o superior)**.
3. Sincroniza el proyecto con los archivos Gradle.
4. Ejecuta la aplicación en un emulador o dispositivo físico con Android 8.0+.

---
*Desarrollado como un proyecto de práctica para el consumo de APIs y diseño de UI moderna en Android.*
