# ---- Etapa 1: compilar ----
FROM tomcat:10.1-jdk17 AS build
WORKDIR /app
COPY src ./src
RUN mkdir -p /out/WEB-INF/classes \
 && javac -encoding UTF-8 \
      -cp "src/main/webapp/WEB-INF/lib/*:/usr/local/tomcat/lib/*" \
      -d /out/WEB-INF/classes $(find src/main/java -name "*.java") \
 && cp -r src/main/webapp/* /out/

# ---- Etapa 2: ejecutar en Tomcat ----
FROM tomcat:10.1-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /out /usr/local/tomcat/webapps/ROOT
# Las plataformas cloud indican el puerto en $PORT
CMD ["sh", "-c", "sed -i \"s/port=\\\"8080\\\"/port=\\\"${PORT:-8080}\\\"/\" /usr/local/tomcat/conf/server.xml && catalina.sh run"]
