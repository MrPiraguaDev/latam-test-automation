# language: es
Característica: Búsqueda de vuelos en LATAM
  Como pasajero registrado en la base de datos
  Quiero buscar vuelos desde el mercado de mi país
  Para conocer las opciones disponibles según el tipo de viaje y la cabina

  Antecedentes:
    Dado el usuario está en la página de LATAM de su país

  @solo_ida
  Esquema del escenario: Búsqueda internacional solo ida en cabina <cabina>
    Cuando selecciona tipo de viaje "solo ida"
    Y busca un vuelo internacional desde su país a otro destino
    Y ingresa la fecha de ida configurada en el entorno
    Y selecciona cabina "<cabina>"
    Y realiza la búsqueda
    Entonces se muestran los resultados de búsqueda para la ruta seleccionada

    Ejemplos:
      | cabina           |
      | Economy          |
      | Premium Economy  |
      | Premium Business |

  @ida_vuelta
  Esquema del escenario: Búsqueda internacional ida y vuelta en cabina <cabina>
    Cuando selecciona tipo de viaje "ida y vuelta"
    Y busca un vuelo internacional desde su país a otro destino
    Y ingresa las fechas de viaje configuradas en el entorno
    Y selecciona cabina "<cabina>"
    Y realiza la búsqueda
    Entonces se muestran los resultados de búsqueda para la ruta seleccionada

    Ejemplos:
      | cabina           |
      | Economy          |
      | Premium Economy  |
      | Premium Business |

  @multidestino
  Esquema del escenario: Búsqueda multidestino nacional en cabina <cabina>
    Cuando selecciona tipo de viaje "multidestino"
    Y busca una ruta multidestino nacional en su país
    Y selecciona cabina "<cabina>"
    Y realiza la búsqueda
    Entonces se muestra la página de resultados de búsqueda multidestino

    Ejemplos:
      | cabina           |
      | Economy          |
      | Premium Economy  |
      | Premium Business |
