# Semana 14 · Config Server y resiliencia

Desde esta carpeta, ejecuta `./iniciar-lab.ps1` con JDK 17, Maven y Git.
El script compila los módulos y crea un repositorio Git local con los perfiles de
`config-repo`. Para usar un repositorio propio, ejecuta Config Server con la variable
`CONFIG_REPO_URI` apuntando a su URL y usa la rama main.

- Config Server: http://127.0.0.1:8888/cliente-service/dev
- Eureka: http://127.0.0.1:8761/
- Producto: http://127.0.0.1:8083/api/productos
- Pedido: http://127.0.0.1:8084/api/pedidos
- Pedidos de un cliente: http://127.0.0.1:8081/api/clientes/1/pedidos

El perfil dev utiliza una base H2 local por servicio. El perfil prod usa MySQL;
define DB_HOST, DB_USER y DB_PASSWORD en el entorno y prepara las tablas. La guía
de esta práctica se verifica con dev. Para simular lentitud, inicia el JAR del
servicio correspondiente con `--lab.delay-ms=5000` o `--lab.delay-ms=10000`.
Los eventos de Resilience4j se exponen localmente en Actuator; por ejemplo,
`/actuator/retryevents` y `/actuator/bulkheadevents`.
