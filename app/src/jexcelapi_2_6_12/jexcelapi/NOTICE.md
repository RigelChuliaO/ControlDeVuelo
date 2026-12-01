# JExcelApi 2.6.12 — librería de terceros

Esta carpeta contiene **JExcelApi** (Java Excel API, también llamada *JXL*), una librería de terceros que la app usa para generar los informes de vuelo en formato Excel (`.xls`).

- **Versión:** 2.6.12
- **Autores / copyright:** Andrew (Andy) Khan y colaboradores (2002–2009; en Debian figuran también Eric Jung, Adam Caldwell y Al Mantei).
- **Web original:** http://jexcelapi.sourceforge.net/
- **Licencia:** GNU Lesser General Public License, versión 2.1 o (a tu elección) cualquier versión posterior. El texto completo está en [`LICENSE-LGPL-2.1.txt`](LICENSE-LGPL-2.1.txt) y los avisos de copyright se conservan en la cabecera de cada archivo fuente (por ejemplo `src/jxl/Workbook.java`).

La app la utiliza como librería a través de `jxl.jar` (ver `app/build.gradle`: `implementation files('src/jexcelapi_2_6_12/jexcelapi/jxl.jar')`). Se incluye también su código fuente tal como se añadió al proyecto en 2016–2017.

**Esta licencia (LGPL 2.1+) se aplica solo a esta carpeta.** El resto del proyecto ControlDeVuelo se publica con licencia MIT (ver `LICENSE` en la raíz del repositorio).
