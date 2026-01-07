# 🟡 Pasapalabra en Java

Proyecto desarrollado en **Java** que simula el juego **Pasapalabra** a través de la consola.  
El programa permite jugar a distintos niveles de dificultad, guardar estadísticas del usuario y consultarlas posteriormente.

---

## 📌 Funcionalidades

- Menú principal interactivo por consola
- Juego Pasapalabra con rosco de la A a la Z
- Opción *pasapalabra*
- Niveles de dificultad:
  - Infantil
  - Fácil
  - Medio
  - Avanzado
- Lectura de preguntas desde ficheros `.txt`
- Guardado de resultados en fichero
- Consulta de estadísticas por usuario

---

## 🧩 Estructura del proyecto

PASAPALABRA/
├── src/
│ └── Pasapalabra.java
├── data/
│ ├── rosco_infantil.txt
│ ├── rosco_facil.txt
│ ├── rosco_medio.txt
│ ├── rosco_avanzado.txt
│ └── marcadorUsuario.txt
└── README.md

---

## 📂 Formato de los ficheros de rosco

Cada fichero de rosco contiene preguntas con el siguiente formato:

Letra;Pregunta;Respuesta

Ejemplo:

La **respuesta siempre empieza por la letra indicada**.

---

## ▶️ Ejecución del programa

1. Abrir el proyecto en **Visual Studio Code**
2. Tener instalado **Java JDK**
3. Ejecutar la clase `Pasapalabra.java`
4. Seguir las instrucciones mostradas por consola

---

## 💾 Guardado de datos

Los resultados de las partidas se almacenan en:

data/marcadorUsuario.txt

Incluye:
- correo del usuario
- número de aciertos
- fallos
- pasapalabras
- nivel jugado

---

## 🧠 Conceptos de programación utilizados

- Programación modular mediante métodos
- Uso de arrays bidimensionales
- Bucles `for` y `while`
- Condicionales `if` y `switch`
- Lectura y escritura de ficheros
- Validación de entradas del usuario
- Comparación correcta de Strings (`equals`)

---

## 👨‍💻 Autor

Proyecto realizado como práctica académica para la asignatura de **Programación**.
-Pablo Xiang Chen Qiu
-Guillermo Briones 
-Manuel Dueñas