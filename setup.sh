#!/bin/bash

# Email Management Application - Initial Setup Script
# This script helps with the initial setup of the improved application

set -e

echo "=========================================="
echo "Email Management Application - Setup"
echo "=========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Step 1: Check prerequisites
echo -e "${BLUE}Step 1: Checking prerequisites...${NC}"

if ! command -v java &> /dev/null; then
    echo -e "${YELLOW}⚠️  Java is not installed. Please install Java 17 or later.${NC}"
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo -e "${YELLOW}⚠️  Maven is not installed. Please install Maven.${NC}"
    exit 1
fi

if ! command -v npm &> /dev/null; then
    echo -e "${YELLOW}⚠️  npm is not installed. Please install Node.js and npm.${NC}"
    exit 1
fi

if ! command -v docker &> /dev/null; then
    echo -e "${YELLOW}⚠️  Docker is not installed. Please install Docker.${NC}"
    exit 1
fi

echo -e "${GREEN}✓ All prerequisites met${NC}"
echo ""

# Step 2: Setup environment variables
echo -e "${BLUE}Step 2: Setting up environment variables...${NC}"

if [ ! -f .env ]; then
    echo -e "${YELLOW}Creating .env file from template...${NC}"
    cp .env.example .env
    echo -e "${GREEN}✓ .env file created${NC}"
    echo -e "${YELLOW}⚠️  Please edit .env file with your actual values${NC}"
else
    echo -e "${GREEN}✓ .env file already exists${NC}"
fi
echo ""

# Step 3: Build Java application
echo -e "${BLUE}Step 3: Building Java application...${NC}"
mvn clean install
echo -e "${GREEN}✓ Java build complete${NC}"
echo ""

# Step 4: Install Node dependencies
echo -e "${BLUE}Step 4: Installing Node dependencies...${NC}"
npm install
echo -e "${GREEN}✓ Node dependencies installed${NC}"
echo ""

# Step 5: Start Docker services
echo -e "${BLUE}Step 5: Starting Docker services...${NC}"
docker-compose up -d
echo -e "${GREEN}✓ Docker services started${NC}"
echo ""

# Step 6: Check services
echo -e "${BLUE}Step 6: Verifying services...${NC}"
sleep 5

# Check PostgreSQL
if docker exec email-management-db pg_isready -U postgres > /dev/null 2>&1; then
    echo -e "${GREEN}✓ PostgreSQL is running${NC}"
else
    echo -e "${YELLOW}⚠️  PostgreSQL may not be ready, try again in a few seconds${NC}"
fi

# Check MailHog
if curl -s http://localhost:8025/api/v1/nameservers > /dev/null 2>&1; then
    echo -e "${GREEN}✓ MailHog is running${NC}"
else
    echo -e "${YELLOW}⚠️  MailHog may not be ready${NC}"
fi
echo ""

# Summary
echo "=========================================="
echo -e "${GREEN}Setup Complete!${NC}"
echo "=========================================="
echo ""
echo "Next steps:"
echo ""
echo "1. Edit .env file with your credentials:"
echo "   nano .env"
echo ""
echo "2. Run the application (Terminal 1):"
echo "   mvn spring-boot:run -Dspring-boot.run.arguments=\"--spring.profiles.active=dev\""
echo ""
echo "3. Start the frontend (Terminal 2):"
echo "   npm run dev"
echo ""
echo "4. Access the application:"
echo "   - API: http://localhost:8080/api/v1/..."
echo "   - Swagger UI: http://localhost:8080/swagger-ui.html"
echo "   - Health Check: http://localhost:8080/actuator/health"
echo "   - Frontend: http://localhost:5173"
echo "   - MailHog: http://localhost:8025"
echo ""
echo "5. View logs:"
echo "   docker logs email-management-db"
echo "   docker logs email-management-mailhog"
echo ""
echo "For more information, see:"
echo "   - QUICKSTART.md - Quick getting started guide"
echo "   - IMPROVEMENTS.md - Detailed improvement documentation"
echo "   - DEPLOYMENT.md - Production deployment guide"
echo ""

