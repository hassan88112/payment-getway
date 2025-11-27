#!/bin/bash

# Payment Gateway - Quick Start Script
# This script helps you quickly start the application with Docker

set -e

echo "==================================="
echo "Payment Gateway - Quick Start"
echo "==================================="
echo ""

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    echo "❌ Error: Docker is not installed."
    echo "Please install Docker from https://docs.docker.com/get-docker/"
    exit 1
fi

# Check if Docker Compose is installed
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Error: Docker Compose is not installed."
    echo "Please install Docker Compose from https://docs.docker.com/compose/install/"
    exit 1
fi

echo "✅ Docker and Docker Compose are installed"
echo ""

# Check if .env file exists
if [ ! -f .env ]; then
    echo "⚠️  .env file not found. Creating from .env.example..."
    if [ -f .env.example ]; then
        cp .env.example .env
        echo "✅ .env file created. Please edit it with your credentials before continuing."
        echo ""
        echo "Required variables to configure:"
        echo "  - DB_PASSWORD (database password)"
        echo "  - STRIPE_SECRET_KEY (your Stripe API key)"
        echo "  - PAYMOB_API_KEY (your Paymob API key)"
        echo "  - PAYMOB_CARD_INTEGRATION_ID"
        echo "  - PAYMOB_IFRAME_ID"
        echo ""
        read -p "Press Enter after you've configured .env file..."
    else
        echo "❌ Error: .env.example not found"
        exit 1
    fi
fi

echo "✅ Environment file found"
echo ""

# Ask user what to do
echo "What would you like to do?"
echo "1) Start services (docker-compose up -d)"
echo "2) Start services with logs (docker-compose up)"
echo "3) Stop services (docker-compose down)"
echo "4) Rebuild and start (docker-compose up --build -d)"
echo "5) View logs (docker-compose logs -f)"
echo "6) Check status (docker-compose ps)"
echo ""
read -p "Enter your choice (1-6): " choice

case $choice in
    1)
        echo ""
        echo "🚀 Starting services in background..."
        docker-compose up -d
        echo ""
        echo "✅ Services started!"
        echo ""
        echo "Access points:"
        echo "  - API: http://localhost:8080"
        echo "  - Swagger UI: http://localhost:8080/swagger-ui.html"
        echo "  - Health Check: http://localhost:8080/actuator/health"
        echo ""
        echo "View logs: docker-compose logs -f"
        echo "Stop services: docker-compose down"
        ;;
    2)
        echo ""
        echo "🚀 Starting services with logs..."
        echo "Press Ctrl+C to stop"
        echo ""
        docker-compose up
        ;;
    3)
        echo ""
        echo "🛑 Stopping services..."
        docker-compose down
        echo "✅ Services stopped"
        ;;
    4)
        echo ""
        echo "🔨 Rebuilding and starting services..."
        docker-compose up --build -d
        echo ""
        echo "✅ Services rebuilt and started!"
        echo ""
        echo "Access points:"
        echo "  - API: http://localhost:8080"
        echo "  - Swagger UI: http://localhost:8080/swagger-ui.html"
        echo ""
        ;;
    5)
        echo ""
        echo "📋 Viewing logs (Press Ctrl+C to exit)..."
        docker-compose logs -f
        ;;
    6)
        echo ""
        echo "📊 Service Status:"
        docker-compose ps
        ;;
    *)
        echo "❌ Invalid choice"
        exit 1
        ;;
esac

echo ""


