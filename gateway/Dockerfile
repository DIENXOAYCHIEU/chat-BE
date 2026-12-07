FROM nginx:1.27-alpine

RUN rm -f /etc/nginx/conf.d/default.conf
COPY nginx.conf /etc/nginx/conf.d/default.conf.dev
COPY nginx.prod.conf /etc/nginx/conf.d/default.conf.prod
COPY docker-entrypoint.d/10-select-env-config.sh /docker-entrypoint.d/10-select-env-config.sh
RUN chmod +x /docker-entrypoint.d/10-select-env-config.sh \
    && cp /etc/nginx/conf.d/default.conf.dev /etc/nginx/conf.d/default.conf

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
