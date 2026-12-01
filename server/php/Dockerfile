FROM php:8.2-apache

RUN docker-php-ext-install mysqli \
 && echo "date.timezone=Europe/Madrid" > /usr/local/etc/php/conf.d/timezone.ini \
 && echo "display_errors=Off" > /usr/local/etc/php/conf.d/errors.ini \
 && echo "log_errors=On" >> /usr/local/etc/php/conf.d/errors.ini
