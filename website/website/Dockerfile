# Multi-stage build for Docusaurus documentation website
FROM node:20-alpine AS builder

# Set working directory
WORKDIR /app

# Copy package files
COPY package*.json ./

# Install dependencies
RUN npm ci

# Copy source files
COPY . .

# Build the documentation site
RUN npm run build

# Production stage - serve with nginx
FROM nginx:alpine

# Copy built files from builder stage to nginx html directory
COPY --from=builder /app/build /usr/share/nginx/html

# Copy custom nginx config
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Expose port 18009
EXPOSE 18009

# Start nginx
CMD ["nginx", "-g", "daemon off;"]
