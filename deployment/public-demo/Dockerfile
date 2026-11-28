FROM node:24-alpine AS frontend-build
WORKDIR /source
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/angular.json frontend/tsconfig*.json ./
COPY frontend/src ./src
COPY frontend/public ./public
RUN npm run build && sed -i 's#<title>Meu Assistente TI</title>#<title>Meu Assistente TI · Demonstração</title>#' dist/frontend/browser/index.html

FROM eclipse-temurin:21-jdk-alpine AS backend-build
WORKDIR /source
COPY backend/gradlew ./
COPY backend/gradle ./gradle
COPY backend/build.gradle backend/settings.gradle ./
COPY backend/src/main ./src/main
RUN --mount=type=cache,target=/root/.gradle chmod +x gradlew && ./gradlew bootJar --no-daemon -x test && cp build/libs/*-SNAPSHOT.jar /source/app.jar

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache nginx gettext tini && addgroup -S -g 10001 mati && adduser -S -D -H -u 10001 -G mati mati
WORKDIR /app
COPY --from=backend-build /source/app.jar /app/app.jar
COPY --from=frontend-build /source/dist/frontend/browser /app/html
COPY deployment/public-demo/nginx.conf.template /app/nginx.conf.template
COPY deployment/public-demo/start.sh /app/start.sh
RUN chmod 555 /app/start.sh && chmod -R a-w /app
USER 10001:10001
ENV PORT=10000 SPRING_PROFILES_ACTIVE=prod,public-demo APP_SEED_DEMO_ENABLED=false APP_PUBLIC_DEMO_ENABLED=true
EXPOSE 10000
HEALTHCHECK --interval=30s --timeout=5s --start-period=180s --retries=3 CMD wget -q -O /dev/null http://127.0.0.1:${PORT}/healthz || exit 1
ENTRYPOINT ["/sbin/tini", "--", "/app/start.sh"]
