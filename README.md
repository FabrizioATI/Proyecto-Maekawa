# Sistema Bancario Distribuido – Algoritmo de Maekawa

Simulación de un sistema bancario distribuido compuesto por **3 bancos**, coordinados mediante el **Algoritmo de Maekawa** para garantizar exclusión mutua en operaciones financieras concurrentes como depósitos, retiros y transferencias.

El proyecto permite ejecutar la arquitectura tanto en **una sola PC** o en **tres PCs diferentes**

---

## 🚀 Características principales

- 🏦 **Tres bancos distribuidos**, comunicándose entre sí.
- 🔐 **Login de usuarios y cuentas por cliente**.
- 📄 **Archivos CSV por banco**, actuando como sistema de archivos distribuido.
- 📨 **Implementación del Algoritmo de Maekawa**  
  - REQUEST  
  - REPLY  
  - RELEASE
- 🎨 **Interfaz gráfica desarrollada en Java Swing**.
- 🗂️ **Logs por banco** para auditoría de operaciones.

---

## 📁 Estructura del proyecto

- `/src/` — Código fuente en Java  
- `/banks/` — Archivos CSV de cada banco  
- `/logs/` — Logs generados por cada nodo  

---

## ⚙️ Requisitos

- **Java JDK 17** o superior  
- **Git** (si se clona desde GitHub)  
- **Docker & Docker Compose** (opcional)

---

## 🔧 Compilación manual

En la carpeta del proyecto, abrir **CMD** y ejecutar:

```bash
mkdir out
javac -d out src/maekawa/*.java
jar cfe banco-gui.jar maekawa.Main -C out .
jar tf banco-gui.jar   # Verificar contenido del JAR
```


## 🖥️ CASO 1: Simular TODO en UNA sola PC con interfaz gráfica
Solo ejecutas este JAR:

```bash
java -jar banco-gui.jar
```

Este levanta:
- Login GUI
- Ventana de bancos
- Los 3 nodos Maekawa internos en la misma JVM
- Toda la lógica completa


## 🖥️ CASO 2: Correr en 3 máquinas distintas (sistema distribuido real)
En cada PC ejecutas SOLO:
```bash
java -jar banco-gui.jar <ID_DEL_BANCO>
# PC A (Banco 0):
java -jar banco-gui.jar 0
# PC B (Banco 1):
java -jar banco-gui.jar 1
# PC C (Banco 2):
java -jar banco-gui.jar 2
```

- Cada PC tendrá GUI y a la vez actuará como servidor de ese banco.