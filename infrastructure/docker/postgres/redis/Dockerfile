FROM redis:7-alpine

LABEL maintainer="AI Cloud Platform"

LABEL description="Redis cache for AI Cloud Platform"

COPY redis.conf /usr/local/etc/redis/redis.conf

EXPOSE 6379

CMD ["redis-server", "/usr/local/etc/redis/redis.conf"]