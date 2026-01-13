#!/bin/bash

# Script for measuring HTTP request throughput using Actuator metrics
# This script performs a long request and measures throughput

BASE_URL="http://localhost:8080"
ACTUATOR_URL="${BASE_URL}/actuator/metrics/http.server.requests"
ENDPOINT_TYPE="${1:-traditional}"  # Default to traditional, can be 'virtual'

if [ "$ENDPOINT_TYPE" != "traditional" ] && [ "$ENDPOINT_TYPE" != "virtual" ]; then
    echo "Usage: $0 [traditional|virtual]"
    echo "Example: $0 traditional"
    exit 1
fi

ENDPOINT_URL="${BASE_URL}/api/performance/${ENDPOINT_TYPE}"

echo "=========================================="
echo "Measuring throughput for ${ENDPOINT_TYPE} threads"
echo "=========================================="
echo ""

# Function to get metric count
get_metric_count() {
    local metric_response=$(curl -s "${ACTUATOR_URL}?tag=uri:/api/performance/${ENDPOINT_TYPE}")
    # Try different ways to extract count
    local count=$(echo "$metric_response" | python3 -c "import sys, json; data=json.load(sys.stdin); print(data.get('measurements', [{}])[0].get('value', 0))" 2>/dev/null)
    if [ -z "$count" ] || [ "$count" = "None" ]; then
        # Fallback to grep
        count=$(echo "$metric_response" | grep -o '"count":[0-9.]*' | grep -o '[0-9.]*' | head -1)
    fi
    echo "$count"
}

# Get initial count
echo "Step 1: Getting initial metric count..."
INITIAL_COUNT=$(get_metric_count)
echo "Initial count: ${INITIAL_COUNT:-0}"
echo ""

# Perform a long request
echo "Step 2: Executing long request to ${ENDPOINT_URL}..."
START_TIME=$(date +%s)
curl -s "${ENDPOINT_URL}" > /dev/null
END_TIME=$(date +%s)
REQUEST_DURATION=$((END_TIME - START_TIME))
echo "Request completed in ${REQUEST_DURATION} seconds"
echo ""

# Wait 10 seconds
echo "Step 3: Waiting 10 seconds..."
sleep 10
echo ""

# Get final count
echo "Step 4: Getting final metric count..."
FINAL_COUNT=$(get_metric_count)
echo "Final count: ${FINAL_COUNT:-0}"
echo ""

# Calculate throughput
if [ -n "$INITIAL_COUNT" ] && [ -n "$FINAL_COUNT" ]; then
    COUNT_DIFF=$(echo "$FINAL_COUNT - $INITIAL_COUNT" | bc)
    THROUGHPUT=$(echo "scale=2; $COUNT_DIFF / 10" | bc)
    
    echo "=========================================="
    echo "Results:"
    echo "  Initial count: ${INITIAL_COUNT}"
    echo "  Final count: ${FINAL_COUNT}"
    echo "  Count difference: ${COUNT_DIFF}"
    echo "  Throughput: ${THROUGHPUT} requests/second"
    echo "=========================================="
    
    # Save results to file
    RESULTS_FILE="report/measurements.txt"
    mkdir -p "$(dirname "$RESULTS_FILE")"
    echo "[$(date)] ${ENDPOINT_TYPE} threads throughput: ${THROUGHPUT} req/s" >> "$RESULTS_FILE"
    echo "Results saved to ${RESULTS_FILE}"
else
    echo "Error: Could not retrieve metric counts. Make sure the application is running and Actuator is enabled."
    exit 1
fi
