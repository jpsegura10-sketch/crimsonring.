# Anillo Carmesí (Fabric 1.21.1)

## Cómo compilar
1. Instala JDK 21.
2. Este proyecto NO trae el gradle wrapper. Opción fácil: genera una plantilla en
   https://fabricmc.net/develop/template/ (1.21.1), copia de ella `gradlew`, `gradlew.bat` y la carpeta `gradle/`
   dentro de esta carpeta (o ejecuta `gradle wrapper --gradle-version 8.10` si tienes Gradle).
3. `./gradlew build` -> el .jar queda en `build/libs/`. (`./gradlew runClient` para probar.)

## Uso en el juego
- Craftea el anillo (4 lingotes de netherita en cruz + estrella del Nether al centro) o `/give @s crimsonring:crimson_ring`.
- Con el anillo en el inventario: tecla R (armadura) / G (espada), o click derecho con el anillo en la mano.
- Teclas configurables en: Opciones > Controles > "Anillo Carmesí" (admite teclado y botones del mouse).
- Ajuste de la espada en la espalda: constantes al inicio de `BackSwordFeatureRenderer.java`.
