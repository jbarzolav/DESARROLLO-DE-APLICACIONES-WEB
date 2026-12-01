# Semana 15 · Observabilidad

Ejecuta `./iniciar-lab.ps1` con Java 17, Maven y Git desde esta carpeta para
arrancar Config Server, Eureka y los microservicios con el perfil local dev.

- Actuator de producto: http://127.0.0.1:8083/actuator
- Prometheus: http://127.0.0.1:9090/targets
- Grafana: http://127.0.0.1:3000

Arranca Prometheus con `--config.file=observabilidad/prometheus.yml`, un
directorio de datos propio mediante `--storage.tsdb.path` y
`--web.listen-address=127.0.0.1:9090`.

Para aprovisionar Grafana, apunta `GF_PATHS_PROVISIONING` al directorio
`observabilidad/grafana` y `LAB_GRAFANA_DASHBOARDS` a
`observabilidad/grafana/dashboards-json` mediante rutas absolutas. Usa el
puerto 3000 y limita la escucha a 127.0.0.1. Grafana carga Prometheus como
fuente predeterminada y el tablero Semana 15 — Observabilidad.

Los cinco servicios exponen salud, métricas y formato Prometheus. Para
comprobar la propagación de una traza, crea una categoría y un producto
relacionado y consulta el producto. Los logs de producto y categoría
muestran el mismo identificador de traza con spans distintos.
