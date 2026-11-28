$baseUrl = "http://localhost:8080/api/auth"

Write-Host "`n=== 1. Testing Register ===" -ForegroundColor Cyan
$regBody = @{
    username = "student01"
    email = "student01@kku.ac.th"
    password = "password123"
    role = "STUDENT"
    researchCode = "STD-001"
} | ConvertTo-Json

try {
    $regRes = Invoke-RestMethod -Uri "$baseUrl/register" -Method Post -Body $regBody -ContentType "application/json"
    Write-Host "[SUCCESS] Register:" ($regRes | ConvertTo-Json -Compress) -ForegroundColor Green
} catch {
    Write-Host "[NOTE] Register Response:" $_.Exception.Message -ForegroundColor Yellow
}

Write-Host "`n=== 2. Testing Login ===" -ForegroundColor Cyan
$loginBody = @{
    username = "student01"
    password = "password123"
} | ConvertTo-Json

try {
    $loginRes = Invoke-RestMethod -Uri "$baseUrl/login" -Method Post -Body $loginBody -ContentType "application/json"
    $token = $loginRes.token
    Write-Host "[SUCCESS] Login! Token received." -ForegroundColor Green
    
    Write-Host "`n=== 3. Testing /api/auth/me (Protected Route) ===" -ForegroundColor Cyan
    $headers = @{ Authorization = "Bearer $token" }
    $meRes = Invoke-RestMethod -Uri "$baseUrl/me" -Method Get -Headers $headers
    Write-Host "[SUCCESS] User Profile:" ($meRes | ConvertTo-Json -Compress) -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Request Failed:" $_.Exception.Message -ForegroundColor Red
}
