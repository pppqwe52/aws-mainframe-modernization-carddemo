#!/bin/bash

# VSAM to PostgreSQL Data Migration Script
# Requirements: 9.1, 9.3
#
# Usage:
#   ./run-migration.sh [data_path] [tables]
#
# Examples:
#   ./run-migration.sh                                    # Migrate all tables from default path
#   ./run-migration.sh /path/to/data                      # Migrate all tables from custom path
#   ./run-migration.sh /path/to/data users,customers      # Migrate specific tables

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Default values
DATA_PATH="${1:-../../app/data/ASCII}"
TABLES="${2:-all}"

echo "================================================================================"
echo "VSAM to PostgreSQL Data Migration"
echo "================================================================================"
echo ""
echo "Data Path: $DATA_PATH"
echo "Tables: $TABLES"
echo ""

# Check if data path exists
if [ ! -d "$DATA_PATH" ]; then
    echo -e "${RED}Error: Data path does not exist: $DATA_PATH${NC}"
    exit 1
fi

# Check if JAR file exists
JAR_FILE="target/carddemo-backend-1.0.0.jar"
if [ ! -f "$JAR_FILE" ]; then
    echo -e "${YELLOW}JAR file not found. Building application...${NC}"
    ./mvnw clean package -DskipTests
fi

# Run migration
echo -e "${GREEN}Starting migration...${NC}"
echo ""

java -jar "$JAR_FILE" \
    --spring.profiles.active=migration \
    --migration.enabled=true \
    --migration.data.path="$DATA_PATH" \
    --migration.tables="$TABLES" \
    --logging.level.com.carddemo.migration=DEBUG

EXIT_CODE=$?

echo ""
if [ $EXIT_CODE -eq 0 ]; then
    echo -e "${GREEN}================================================================================${NC}"
    echo -e "${GREEN}Migration completed successfully!${NC}"
    echo -e "${GREEN}================================================================================${NC}"
else
    echo -e "${RED}================================================================================${NC}"
    echo -e "${RED}Migration failed with exit code: $EXIT_CODE${NC}"
    echo -e "${RED}================================================================================${NC}"
    exit $EXIT_CODE
fi
