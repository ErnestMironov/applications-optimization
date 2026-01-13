#!/bin/bash

# Script for load testing endpoints using Apache Bench (ab) or curl
# This script generates multiple concurrent requests to measure performance

BASE_URL="http://localhost:8080"
ENDPOINT_TYPE="${1:-traditional}"
NUM_REQUESTS="${2:-100}"
CONCURRENCY="${3:-10}"

if [ "$ENDPOINT_TYPE" != "traditional" ] && [ "$ENDPOINT_TYPE" != "virtual" ]; then
    echo "Usage: $0 [traditional|virtual] [num_requests] [concurrency]"
    echo "Example: $0 traditional 100 10"
    exit 1
fi

ENDPOINT_URL="${BASE_URL}/api/performance/${ENDPOINT_TYPE}"

echo "=========================================="
echo "Load testing ${ENDPOINT_TYPE} threads endpoint"
echo "=========================================="
echo "Endpoint: ${ENDPOINT_URL}"
echo "Requests: ${NUM_REQUESTS}"
echo "Concurrency: ${CONCURRENCY}"
echo ""

# Check if Apache Bench is available
if command -v ab &> /dev/null; then
    echo "Using Apache Bench (ab)..."
    ab -n ${NUM_REQUESTS} -c ${CONCURRENCY} "${ENDPOINT_URL}"
else
    echo "Apache Bench not found. Using curl with parallel requests..."
    echo ""
    
    # Simple parallel load test using background processes
    START_TIME=$(date +%s.%N)
    
    for i in $(seq 1 ${NUM_REQUESTS}); do
        curl -s "${ENDPOINT_URL}" > /dev/null &
        
        # Limit concurrency
        if (( i % ${CONCURRENCY} == 0 )); then
            wait
        fi
    done
    wait
    
    END_TIME=$(date +%s.%N)
    DURATION=$(echo "$END_TIME - $START_TIME" | bc)
    RPS=$(echo "scale=2; $NUM_REQUESTS / $DURATION" | bc)
    
    echo "=========================================="
    echo "Results:"
    echo "  Total requests: ${NUM_REQUESTS}"
    echo "  Concurrency: ${CONCURRENCY}"
    echo "  Total time: ${DURATION} seconds"
    echo "  Requests per second: ${RPS}"
    echo "=========================================="
fi
