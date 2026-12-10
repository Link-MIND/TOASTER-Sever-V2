# 웹(Next.js) 운영 이미지. output: "standalone" 으로 필요한 파일만 담는다 (node_modules 전체를 싣지 않음).
# NEXT_PUBLIC_* 와 SITE_URL 은 빌드 때 화면에 박히므로 build arg 로 넘긴다 (docker-compose.yml 의 web.build.args).
FROM --platform=$BUILDPLATFORM node:24-alpine AS build
WORKDIR /src
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
ARG SITE_URL=http://localhost:3000
# next.config 의 /api 프록시 대상 (빌드 때 고정). 운영에서는 nginx 가 /api 를 Spring 으로 바로 보내므로 Next 를 거치지 않는다
ARG API_ORIGIN=http://app:8080
ARG NEXT_PUBLIC_KAKAO_REST_API_KEY=
ARG NEXT_PUBLIC_KAKAO_JS_KEY=
ARG NEXT_PUBLIC_APPLE_SERVICES_ID=
ARG NEXT_PUBLIC_APP_STORE_URL=
ENV NEXT_TELEMETRY_DISABLED=1 SITE_URL=$SITE_URL API_ORIGIN=$API_ORIGIN \
    NEXT_PUBLIC_KAKAO_REST_API_KEY=$NEXT_PUBLIC_KAKAO_REST_API_KEY NEXT_PUBLIC_KAKAO_JS_KEY=$NEXT_PUBLIC_KAKAO_JS_KEY \
    NEXT_PUBLIC_APPLE_SERVICES_ID=$NEXT_PUBLIC_APPLE_SERVICES_ID NEXT_PUBLIC_APP_STORE_URL=$NEXT_PUBLIC_APP_STORE_URL
RUN npm run build

FROM node:24-alpine
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 HOSTNAME=0.0.0.0 PORT=3000
COPY --from=build --chown=node /src/.next/standalone ./
COPY --from=build --chown=node /src/.next/static ./.next/static
COPY --from=build --chown=node /src/public ./public
USER node
EXPOSE 3000
CMD ["node", "server.js"]
