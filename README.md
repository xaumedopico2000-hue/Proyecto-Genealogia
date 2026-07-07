# ArbIndex - Sistema de Gestión de Árbol Genealógico Completo (DAG)

Este proyecto es una aplicación de escritorio desarrollada en **Java** utilizando una **Interfaz Gráfica de Usuario (GUI)** con Swing. El sistema modela un árbol genealógico completo mediante un **Grafo Dirigido Acíclico (DAG)**, permitiendo la manipulación de nodos familiares (personas) y aristas parentales (relaciones) bajo estrictas restricciones lógicas y biológicas.

Desarrollado para la materia **Técnicas de Programación 3** en la **Universidad Nacional Experimental de Guayana (UNEG)**.

---

## 🚀 Características y Requerimientos Resueltos

- **Validación de Paradojas Temporales (Ciclos):** Mediante un algoritmo de búsqueda en profundidad (**DFS**), el sistema bloquea cualquier intento de registrar una relación que quiebre la linealidad del tiempo (por ejemplo, que un descendiente sea asignado como ancestro de su propio progenitor).
- **Restricción Biológica de Entrada:** El grafo inverso controla de forma estricta que ningún integrante posea más de dos (2) progenitores biológicos entrantes.
- **Análisis de Ancestros Comunes Más Cercanos (LCA):** Implementa un recorrido inverso simultáneo para ubicar con precisión matemática el nodo común más próximo entre dos parientes cualesquiera.
- **Cálculo de Coeficiente de Consanguineidad:** Aplica lógica de distancias generacionales en el flujo del grafo para determinar el grado de parentesco crítico y alertar sobre un alto índice de coincidencia biológica.

---

## 🏗️ Arquitectura del Sistema (3 Capas)

El software sigue fielmente un diseño arquitectónico modular separado por responsabilidades:

1. **`model` (Capa de Datos):** Contiene la lógica de la entidad pura `Persona`, manejando identificadores únicos y encapsulamiento de atributos.
2. **`service` (Capa de Negocio):** Centraliza las estructuras de datos complejas (`Maps`, `Lists` de adyacencia) y los algoritmos matemáticos del grafo dirigido (`tieneCaminoDFS`, `obtenerAncestroComunMasCercano`, `calcularConsanguineidad`).
3. **`view` (Capa de Presentación):** Gestiona la interfaz gráfica interactiva, la captura de datos en tablas y los cuadros de diálogo informativos para el usuario ante excepciones o alertas de ciclos.

---

## 🛠️ Instrucciones de Instalación y Configuración

Siga estos pasos para ejecutar el entorno localmente:

### Prerrequisitos
- **Java Development Kit (JDK):** Versión 8 o superior instalado en el sistema.
- **IDE Recomendado:** NetBeans, IntelliJ IDEA o Eclipse.

### Pasos para la ejecución:
1. **Clonar el repositorio:**
   ```bash
   git clone [https://github.com/TU_USUARIO_DE_GITHUB/NOMBRE_DEL_REPOSITORIO.git](https://github.com/TU_USUARIO_DE_GITHUB/NOMBRE_DEL_REPOSITORIO.git)
