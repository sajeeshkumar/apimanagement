#!/bin/bash
set -e

echo ">>> Building Project..."
trap "echo '>>> Shutting down...'; docker-compose down" EXIT

mvn clean package -DskipTests

echo ">>> Starting Docker Services..."
docker-compose up -d --build

echo ">>> Waiting for Control Plane to start (45s)..."
sleep 45

echo ">>> 1. Creating API 'httpbin'..."
API_RES=$(curl -s -X POST http://localhost:9081/api/v1/marketplace/publish \
  -H "Content-Type: application/json" \
  -d '{
    "name": "HttpBin Service",
    "contextPath": "/httpbin",
    "targetUrl": "http://httpbin.org",
    "openApiSpec": "{\"openapi\": \"3.0.0\", \"info\": {\"title\": \"HttpBin\", \"version\": \"1.0.0\"}, \"paths\": {}}"
  }')
echo "Response: $API_RES"
API_ID=$(echo "$API_RES" | jq -r '.id')

if [ "$API_ID" == "null" ]; then
  echo "Failed to create API"
  exit 1
fi
echo "API Created: $API_ID"
echo ""

echo ">>> 2. Creating Client..."
CLIENT_RES=$(curl -s -X POST http://localhost:9081/api/v1/marketplace/register-client \
  -H "Content-Type: application/json" \
  -d '{
    "name": "My Client App",
    "ownerId": "user_123"
  }')
echo "Response: $CLIENT_RES"
CLIENT_ID=$(echo "$CLIENT_RES" | jq -r '.clientId')
CLIENT_SECRET=$(echo "$CLIENT_RES" | jq -r '.clientSecret')

if [ "$CLIENT_ID" == "null" ]; then
  echo "Failed to create Client"
  exit 1
fi
echo "Client Created: $CLIENT_ID / $CLIENT_SECRET"
echo ""

echo ">>> 3. Subscribing Client to API (FREE Plan - 5 req/min)..."
SUB_RES=$(curl -s -X POST http://localhost:9081/api/v1/marketplace/subscribe \
  -H "Content-Type: application/json" \
  -d "{
    \"clientId\": \"$CLIENT_ID\",
    \"apiId\": \"$API_ID\",
    \"slaTier\": \"FREE\"
  }")
echo "Response: $SUB_RES"
echo ""

echo ">>> Waiting for Data Plane Sync (15s)..."
sleep 15

echo ">>> 4. Testing Gateway (Port 9080)..."

echo "   [TEST] No Auth (Expect 401)..."
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:9080/httpbin/get)
if [ "$HTTP_CODE" == "401" ]; then
    echo "SUCCESS: Got 401"
else
    echo "FAILED: Got $HTTP_CODE"
fi

echo "   [TEST] Valid Auth (Expect 200)..."
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" -H "X-Client-Id: $CLIENT_ID" -H "X-Client-Secret: $CLIENT_SECRET" http://localhost:9080/httpbin/get)
if [ "$HTTP_CODE" == "200" ]; then
    echo "SUCCESS: Got 200"
else
    echo "FAILED: Got $HTTP_CODE"
fi

echo "   [TEST] Rate Limit Burst..."
for i in {1..7}; do
   echo -n "Request $i: "
   curl -s -o /dev/null -w "%{http_code}\n" -H "X-Client-Id: $CLIENT_ID" -H "X-Client-Secret: $CLIENT_SECRET" http://localhost:9080/httpbin/get
done

echo ">>> Demo Complete. Shutting down in 5s..."
sleep 5
# Trap will handle down
