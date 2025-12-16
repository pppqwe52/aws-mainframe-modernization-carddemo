# Multi-stage build for CardDemo Frontend
# Stage 1: Build
FROM node:18-alpine AS builder

WORKDIR /app

# Copy package files and install dependencies (cached layer)
COPY package*.json ./
RUN npm ci

# Copy source code and build
COPY . .
RUN npm run build

# Stage 2: Runtime with Nginx
FROM nginx:1.25-alpine

# Copy custom nginx configuration
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copy built assets from builder stage
COPY --from=builder /app/dist /usr/share/nginx/html

# Copy custom error page
COPY public/50x.html /usr/share/nginx/html/50x.html

# Create non-root user for security
RUN addgroup -S carddemo && adduser -S carddemo -G carddemo && \
    chown -R carddemo:carddemo /usr/share/nginx/html && \
    chown -R carddemo:carddemo /var/cache/nginx && \
    chown -R carddemo:carddemo /var/log/nginx && \
    touch /var/run/nginx.pid && \
    chown -R carddemo:carddemo /var/run/nginx.pid

# Switch to non-root user
USER carddemo

# Expose port
EXPOSE 80

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:80/ || exit 1

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
