#!/bin/bash

# ========================================
# Quick Start Script
# ========================================
# Automates the setup and running of the
# Bulk Product Upload API

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

clear

echo -e "${BLUE}"
cat << "EOF"
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║     Bulk Product Upload API - Quick Start               ║
║     Enterprise Spring Boot REST API                      ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
EOF
echo -e "${NC}\n"

# Function to print step
print_step() {
    echo -e "${YELLOW}▶ $1${NC}"
}

# Function to print success
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

# Function to print error
print_error() {
    echo -e "${RED}✗ $1${NC}"
}

# Check prerequisites
print_step "Checking prerequisites..."

# Check Java
if command -v java >/dev/null 2>&1; then
    JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
    if [ "$JAVA_VERSION" -ge 17 ]; then
        print_success "Java $JAVA_VERSION found"
    else
        print_error "Java 17 or higher required (found Java $JAVA_VERSION)"
        exit 1
    fi
else
    print_error "Java not found. Please install Java 17 or higher"
    exit 1
fi

# Check Maven
if command -v mvn >/dev/null 2>&1; then
    print_success "Maven found"
else
    print_error "Maven not found. Please install Maven 3.8+"
    exit 1
fi

echo ""

# Ask user what they want to do
echo "What would you like to do?"
echo "1) Build and run the application"
echo "2) Run with Docker Compose"
echo "3) Generate test images"
echo "4) Run API tests"
echo "5) Open Swagger UI (requires app running)"
echo "6) Clean and build"
echo "7) Exit"
echo ""
read -p "Enter choice [1-7]: " choice

case $choice in
    1)
        print_step "Building application..."
        mvn clean package -DskipTests
        
        print_step "Starting application..."
        echo -e "${YELLOW}Press Ctrl+C to stop${NC}\n"
        sleep 2
        
        java -jar target/*.jar
        ;;
        
    2)
        if ! command -v docker >/dev/null 2>&1; then
            print_error "Docker not found. Please install Docker"
            exit 1
        fi
        
        if ! command -v docker-compose >/dev/null 2>&1; then
            print_error "Docker Compose not found. Please install Docker Compose"
            exit 1
        fi
        
        print_step "Starting with Docker Compose..."
        docker-compose up --build
        ;;
        
    3)
        print_step "Generating test images..."
        chmod +x generate-test-images.sh
        ./generate-test-images.sh
        ;;
        
    4)
        print_step "Running API tests..."
        echo -e "${YELLOW}Make sure the application is running first!${NC}"
        read -p "Continue? (y/n): " confirm
        
        if [ "$confirm" = "y" ] || [ "$confirm" = "Y" ]; then
            chmod +x test-api.sh
            ./test-api.sh
        fi
        ;;
        
    5)
        print_step "Opening Swagger UI..."
        
        if command -v xdg-open >/dev/null 2>&1; then
            xdg-open http://localhost:8080/swagger-ui.html
        elif command -v open >/dev/null 2>&1; then
            open http://localhost:8080/swagger-ui.html
        else
            echo "Open this URL in your browser:"
            echo "http://localhost:8080/swagger-ui.html"
        fi
        ;;
        
    6)
        print_step "Cleaning and building..."
        mvn clean install
        print_success "Build complete!"
        ;;
        
    7)
        echo "Goodbye!"
        exit 0
        ;;
        
    *)
        print_error "Invalid choice"
        exit 1
        ;;
esac

echo -e "\n${GREEN}Done!${NC}\n"
