#!/bin/sh
set -eu

ENV_LOWER=$(printf '%s' "${APP_ENV:-local}" | tr '[:upper:]' '[:lower:]')

if [ "$ENV_LOWER" = "prod" ] || [ "$ENV_LOWER" = "production" ]; then
    echo "Nginx Gateway: APP_ENV=$ENV_LOWER -> blocking /docs/* routes (production mode)"
    cp /etc/nginx/conf.d/default.conf.prod /etc/nginx/conf.d/default.conf
else
    echo "Nginx Gateway: APP_ENV=$ENV_LOWER -> enabling /docs/api and /docs/ws routes"
    cp /etc/nginx/conf.d/default.conf.dev /etc/nginx/conf.d/default.conf
fi
