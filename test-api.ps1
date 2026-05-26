# SmartQA API Test Script (PowerShell)

$BASE_URL = "http://localhost:8080/api"

Write-Host "===================================" -ForegroundColor Cyan
Write-Host "SmartQA API Test" -ForegroundColor Cyan
Write-Host "===================================" -ForegroundColor Cyan

# 1. Register
Write-Host "`n1. Register user..." -ForegroundColor Yellow
$registerResponse = Invoke-RestMethod -Uri "$BASE_URL/auth/register" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"username":"testuser","password":"123456","nickname":"Test User"}'
$registerResponse | ConvertTo-Json -Depth 3

# 2. Login
Write-Host "`n2. Login..." -ForegroundColor Yellow
$loginResponse = Invoke-RestMethod -Uri "$BASE_URL/auth/login" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"username":"testuser","password":"123456"}'
$TOKEN = $loginResponse.data.token
Write-Host "Token: $TOKEN"

if ([string]::IsNullOrEmpty($TOKEN) -or $TOKEN -eq "null") {
  Write-Host "Login failed!" -ForegroundColor Red
  exit 1
}

# 3. Create Knowledge Base
Write-Host "`n3. Create knowledge base..." -ForegroundColor Yellow
$kbResponse = Invoke-RestMethod -Uri "$BASE_URL/kb" `
  -Method Post `
  -ContentType "application/json" `
  -Headers @{"Authorization"=$TOKEN} `
  -Body '{"name":"Test KB","description":"A test knowledge base"}'
$KB_ID = $kbResponse.data.id
$kbResponse | ConvertTo-Json -Depth 3
Write-Host "KB ID: $KB_ID"

# 4. List Knowledge Bases
Write-Host "`n4. List knowledge bases..." -ForegroundColor Yellow
$listResponse = Invoke-RestMethod -Uri "$BASE_URL/kb" `
  -Method Get `
  -Headers @{"Authorization"=$TOKEN}
$listResponse | ConvertTo-Json -Depth 3

# 5. Upload Document
Write-Host "`n5. Create and upload test document..." -ForegroundColor Yellow
$testContent = "This is a test document content for RAG retrieval. It contains information about SmartQA, an AI smart notebook application."
$testContent | Out-File -FilePath "C:\temp\test.txt" -Encoding UTF8

# Create temp directory if not exists
if (-not (Test-Path "C:\temp")) {
  New-Item -ItemType Directory -Path "C:\temp"
}

$uploadResponse = Invoke-RestMethod -Uri "$BASE_URL/kb/$KB_ID/documents" `
  -Method Post `
  -Headers @{"Authorization"=$TOKEN} `
  -Form @{file=Get-Item "C:\temp\test.txt"}
$uploadResponse | ConvertTo-Json -Depth 3

# 6. List Documents
Write-Host "`n6. List documents..." -ForegroundColor Yellow
$docsResponse = Invoke-RestMethod -Uri "$BASE_URL/kb/$KB_ID/documents" `
  -Method Get `
  -Headers @{"Authorization"=$TOKEN}
$docsResponse | ConvertTo-Json -Depth 3

# 7. RAG Query
Write-Host "`n7. RAG query..." -ForegroundColor Yellow
$ragResponse = Invoke-RestMethod -Uri "$BASE_URL/kb/rag/query" `
  -Method Post `
  -ContentType "application/json" `
  -Headers @{"Authorization"=$TOKEN} `
  -Body "{`"kbId`":$KB_ID,`"question`":`"What is SmartQA?`",`"topK`":3}"
$ragResponse | ConvertTo-Json -Depth 3

# 8. Send Chat Message
Write-Host "`n8. Send chat message..." -ForegroundColor Yellow
$chatResponse = Invoke-RestMethod -Uri "$BASE_URL/chat/send" `
  -Method Post `
  -ContentType "application/json" `
  -Headers @{"Authorization"=$TOKEN} `
  -Body '{"message":"Hello, what can you do?"}'
$chatResponse

Write-Host "`n===================================" -ForegroundColor Cyan
Write-Host "Test completed!" -ForegroundColor Green
Write-Host "===================================" -ForegroundColor Cyan

# Cleanup
Remove-Item "C:\temp\test.txt" -ErrorAction SilentlyContinue