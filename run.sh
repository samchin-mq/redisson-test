#!/bin/bash

# Redisson Test Application Runner
# This script runs the Redisson test application

echo "Starting Redisson Test Application..."
echo "Make sure Redis is running on localhost:6379"
echo ""

# Check if Redis is running
if ! command -v redis-cli &> /dev/null; then
    echo "Warning: redis-cli not found. Cannot verify if Redis is running."
else
    if redis-cli ping &> /dev/null; then
        echo "✓ Redis is running"
    else
        echo "✗ Redis is not running. Please start Redis first."
        echo ""
        echo "To start Redis:"
        echo "  macOS: brew services start redis"
        echo "  Linux: sudo systemctl start redis-server"
        echo "  Docker: docker run -d --name redis -p 6379:6379 redis:latest"
        exit 1
    fi
fi

echo ""
echo "Running application..."
echo ""

mvn exec:java -Dexec.mainClass="com.redissontest.RedissonTestApp"
