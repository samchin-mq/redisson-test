#!/bin/bash

# Time Service Application Runner
# This script runs the Time Service application that demonstrates:
# - Setting current time to Redis every 10 seconds
# - Reading time from Redis every 5 seconds

echo "Starting Time Service Application..."
echo "This application will:"
echo "  ✓ Set current time to Redis every 10 seconds"
echo "  ✓ Read time from Redis every 5 seconds"
echo ""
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
echo "Starting Time Service Application..."
echo "Press Ctrl+C to stop"
echo "=" | head -c 50; echo ""

mvn exec:java -Dexec.mainClass="com.redissontest.TimeServiceApp"