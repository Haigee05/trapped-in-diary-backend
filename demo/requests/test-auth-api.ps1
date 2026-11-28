param(
    [string]$BaseUrl = "http://localhost:8080",
    [ValidateLength(3, 50)]
    [string]$Username = "api-test-$([guid]::NewGuid().ToString('N'))",
    [string]$Email = "api-test-$([guid]::NewGuid().ToString('N'))@example.com",
    [ValidateLength(8, 72)]
    [string]$Password = "TestPass123!"
)

$ErrorActionPreference = "Stop"
$BaseUrl = $BaseUrl.TrimEnd("/")

function Invoke-JsonApi {
    param(
        [ValidateSet("GET", "POST")]
        [string]$Method,
        [string]$Path,
        [object]$Body,
        [hashtable]$Headers = @{}
    )

    $request = @{
        Uri         = "$BaseUrl$Path"
        Method      = $Method
        Headers     = $Headers
        ErrorAction = "Stop"
    }

    if ($null -ne $Body) {
        $request.ContentType = "application/json"
        $request.Body = ConvertTo-Json -InputObject $Body -Depth 5
    }

    try {
        return Invoke-RestMethod @request
    }
    catch {
        $statusCode = $null
        $responseBody = $null
        $response = $_.Exception.Response

        if ($null -ne $response) {
            $statusCode = [int]$response.StatusCode
            $stream = $response.GetResponseStream()
            if ($null -ne $stream) {
                $reader = New-Object System.IO.StreamReader($stream)
                $responseBody = $reader.ReadToEnd()
                $reader.Dispose()
            }
        }

        if ($statusCode) {
            throw "$Method $Path failed with HTTP $statusCode. $responseBody"
        }

        throw "$Method $Path failed: $($_.Exception.Message)"
    }
}

$registerBody = @{
    username = $Username
    email    = $Email
    password = $Password
}

Write-Host "Registering $Username..."
$registration = Invoke-JsonApi -Method POST -Path "/api/auth/register" -Body $registerBody
if ($registration.username -ne $Username) {
    throw "Registration response did not contain the expected username '$Username'."
}

Write-Host "Logging in..."
$loginBody = @{
    username = $Username
    password = $Password
}
$login = Invoke-JsonApi -Method POST -Path "/api/auth/login" -Body $loginBody
if ([string]::IsNullOrWhiteSpace($login.token)) {
    throw "Login response did not contain a JWT token."
}

Write-Host "Fetching profile with the login token..."
$profile = Invoke-JsonApi -Method GET -Path "/api/auth/me" -Headers @{
    Authorization = "Bearer $($login.token)"
}
if ($profile.username -ne $Username) {
    throw "The /me response username '$($profile.username)' does not match '$Username'."
}

Write-Host "All auth API checks passed."
$profile | ConvertTo-Json -Depth 5
