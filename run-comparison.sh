#!/bin/bash

# Redisson vs Jedis Comparison Application Runner
# This script runs the comparison application that demonstrates:
# - Performance comparison between Redisson and Jedis
# - Feature comparison
# - Side-by-side time service demonstration

echo "Starting Redisson vs Jedis Comparison Application..."
echo "This application will:"
echo "  ✓ Compare performance between Redisson and Jedis"
echo "  ✓ Show feature differences"
echo "  ✓ Run both time services simultaneously"
echo "  ✓ Redisson uses key: 'current_time'"
echo "  ✓ Jedis uses key: 'jedis_current_time'"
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
echo "Starting Comparison Application..."
echo "Press Ctrl+C to stop"
echo "=" | head -c 60; echo ""

mvn exec:java -Dexec.mainClass="com.redissontest.ComparisonApp"