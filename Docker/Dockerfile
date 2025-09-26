FROM httpd:2.4-alpine

# Copy website files to Apache document root
COPY WebSite/ /usr/local/apache2/htdocs/

# Set default port
ENV PORT=4000

# Create a script to configure and start Apache
RUN echo '#!/bin/sh' > /start-apache.sh && \
    echo 'echo "Starting Apache on port $PORT"' >> /start-apache.sh && \
    echo 'sed -i "s/Listen 80/Listen $PORT/" /usr/local/apache2/conf/httpd.conf' >> /start-apache.sh && \
    echo 'echo "ServerName localhost:$PORT" >> /usr/local/apache2/conf/httpd.conf' >> /start-apache.sh && \
    echo 'httpd-foreground' >> /start-apache.sh && \
    chmod +x /start-apache.sh

# Expose the port
EXPOSE $PORT

# Start Apache using the script
CMD ["/start-apache.sh"]