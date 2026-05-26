#!/bin/bash
# SmartQA API Test Script

BASE_URL="http://localhost:8080/api"

echo "==================================="
echo "SmartQA API Test"
echo "==================================="

# 1. Register
echo -e "\n1. Register user..."
curl -s -X POST "$BASE_URL/auth/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456","nickname":"Test User"}' | jq .

# 2. Login
echo -e "\n2. Login..."
TOKEN=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"123456"}' | jq -r '.data.token')

echo "Token: $TOKEN"

if [ -z "$TOKEN" ] || [ "$TOKEN" == "null" ]; then
  echo "Login failed!"
  exit 1
fi

# 3. Create Knowledge Base
echo -e "\n3. Create knowledge base..."
KB_ID=$(curl -s -X POST "$BASE_URL/kb" \
  -H "Content-Type: application/json" \
  -H "Authorization: $TOKEN" \
  -d '{"name":"Test KB","description":"A test knowledge base"}' | jq -r '.data.id')

echo "KB ID: $KB_ID"

# 4. List Knowledge Bases
echo -e "\n4. List knowledge bases..."
curl -s -X GET "$BASE_URL/kb" \
  -H "Authorization: $TOKEN" | jq .

# 5. Upload Document (create a test file first)
echo -e "\n5. Create and upload test document..."
echo "This is a test document content for RAG retrieval. It contains information about SmartQA." > /tmp/test.txt
curl -s -X POST "$BASE_URL/kb/$KB_ID/documents" \
  -H "Authorization: $TOKEN" \
  -F "file=@/tmp/test.txt" | jq .

# 6. List Documents
echo -e "\n6. List documents..."
curl -s -X GET "$BASE_URL/kb/$KB_ID/documents" \
  -H "Authorization: $TOKEN" | jq .

# 7. RAG Query
echo -e "\n7. RAG query..."
curl -s -X POST "$BASE_URL/kb/rag/query" \
  -H "Content-Type: application/json" \
  -H "Authorization: $TOKEN" \
  -d "{\"kbId\":$KB_ID,\"question\":\"What is SmartQA?\",\"topK\":3}" | jq .

# 8. Send Chat Message (SSE)
echo -e "\n8. Send chat message (SSE)..."
curl -s -X POST "$BASE_URL/chat/send" \
  -H "Content-Type: application/json" \
  -H "Authorization: $TOKEN" \
  -d '{"message":"Hello, what can you do?"}' 

echo -e "\n\n==================================="
echo "Test completed!"
echo "==================================="