# demo-java-api-reactiva
APi de gestion de usuarios. Autenticacion y, autorizacion por roles (multi tenancy)

Demo practica que puede ser totalmente funcional en entornos productivos acomplandola a las necesitdades de negocio.

La api gestiona los siguientes funcionalidades:
  alta de usuarios
  login -> generacion de token a partir de una usuario y contraseña, esta diseñado para un login desde un front
  renovacion de token
  recuperacion de contraseña, (mediante envio de correo)
  auditoria para el rol de ADMIN

Se enfoca en los paradigmas de programacion reactiva con Spring Boot 4 y Java 25, que facilitan la programacion de seguridad y hilos virtuales
La base de datos con MongoDD y su controlador reactivo

El despliege en un ambientelocal require de Docker.
Para crear las imagenes de docker seguir los pasos.
1. Crear un directorio que contendra las imagenes de mongo
2. Crear el archivo docker-compose.yaml
3. Agregar el contenido al archivo docker-compose.yaml
   Ajustar los dorectorios a los del ambiente local

services:
  mongodb:
    image: mongo
    restart: always
    container_name: mongodb
    ports:
      - 27017:27017
    volumes:
      - ./mongodata:/home/tcruz/dev/docker/volumes/mongodb/demo
    environment:
      MONGO_INITDB_ROOT_USERNAME: root
      MONGO_INITDB_ROOT_PASSWORD: mongodb

  mongo-express:
    image: mongo-express
    container_name: mongo-express
    restart: always
    ports:
      - 8081:8081
    environment:
      ME_CONFIG_MONGODB_ADMINUSERNAME: root
      ME_CONFIG_MONGODB_ADMINPASSWORD: mongodb
      ME_CONFIG_MONGODB_URL: mongodb://root:mongodb@localhost:27017/
    depends_on:
      - mongodb

#Opcional para visualizar las metricas
  prometheus:
    image: prom/prometheus:latest
    container_name: prometheus
    volumes:
      #- ./monitoring/prometheus.yml:/etc/prometheus/prometheus.yml
      - ./monitoring/prometheus.yml:/home/tcruz/dev/docker/prometheus.yml
    ports:
      - "9090:9090"

  #Visualizar graficas de las metricas    
  grafana:
    image: grafana/grafana:latest
    container_name: grafana
    ports:
      - "3000:3000"
    depends_on:
      - prometheus


4. En el directorio creado, en consola iniciar las imagenes con el comando: docker-compose up -d o docker compose up

5. Iniciar el api como una aplicacion de spring-boot
6. Ingresar a la url http://localhost:8082/swagger-ui/index.html para visualizar los endpoint expuestos

Para visualizar los datos en Mongo se puede usar Mongo Compas.



Autor.
  Tadeo Cruz. 

Correo:
  tadeo.jose.cc@gmail.com

