# ============================================================
# Stage 1: Build React application
# ============================================================

FROM node:22-alpine AS builder

WORKDIR /app

# Copy dependency files first
# to improve Docker layer caching.

COPY package*.json ./

RUN npm ci

# Copy source code

COPY . .

# Build frontend

RUN npm run build


# ============================================================
# Stage 2: Nginx production server
# ============================================================

FROM nginx:1.27-alpine

# Remove default Nginx files

RUN rm -rf /usr/share/nginx/html/*

# Copy React build

COPY --from=builder \
     /app/dist \
     /usr/share/nginx/html


# ============================================================
# SPA routing
# ============================================================

RUN printf '%s\n' \
'server {' \
'    listen 80;' \
'    server_name _;' \
'' \
'    root /usr/share/nginx/html;' \
'' \
'    location / {' \
'        try_files $uri $uri/ /index.html;' \
'    }' \
'' \
'    location /api/ {' \
'        proxy_pass http://api-gateway:8080/;' \
'        proxy_http_version 1.1;' \
'        proxy_set_header Host $host;' \
'        proxy_set_header X-Real-IP $remote_addr;' \
'        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;' \
'        proxy_set_header X-Forwarded-Proto $scheme;' \
'    }' \
'}' \
> /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]