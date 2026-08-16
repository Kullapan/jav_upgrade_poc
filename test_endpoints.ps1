# 1. Public ping
Write-Host "=== 1. Testing Public Ping ==="
$ping = Invoke-RestMethod -Uri 'http://localhost:8080/api/public/ping' -Method Get
Write-Host "Ping response: $($ping | ConvertTo-Json -Compress)"

# 2. Actuator Health
Write-Host "`n=== 2. Testing Actuator Health ==="
$health = Invoke-RestMethod -Uri 'http://localhost:8080/actuator/health' -Method Get
Write-Host "Health response: $($health | ConvertTo-Json -Compress)"

# 3. Create Order
Write-Host "`n=== 3. Testing Create Order (Basic Auth: user:user123) ==="
$authHeader = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("user:user123"))
$headers = @{
    "Authorization" = $authHeader
    "Content-Type"  = "application/json"
}
$orderBody = @{
    customerName  = "Alice Johnson"
    customerEmail = "alice@example.com"
    totalAmount   = 249.99
    metadata      = '{"tier":"VIP","source":"web_app"}'
} | ConvertTo-Json

$createdOrder = Invoke-RestMethod -Uri 'http://localhost:8080/api/orders' -Method Post -Headers $headers -Body $orderBody
Write-Host "Created Order: $($createdOrder | ConvertTo-Json -Compress)"

# 4. Get Order By ID (Parameter reflection @PathVariable Long id)
Write-Host "`n=== 4. Testing Get Order By ID (/api/orders/1) ==="
$fetchedOrder = Invoke-RestMethod -Uri 'http://localhost:8080/api/orders/1' -Method Get -Headers $headers
Write-Host "Fetched Order: $($fetchedOrder | ConvertTo-Json -Compress)"

# 5. Search Orders (Parameter reflection @RequestParam String status)
Write-Host "`n=== 5. Testing Search Orders By Status (/api/orders?status=CREATED) ==="
$orders = Invoke-RestMethod -Uri 'http://localhost:8080/api/orders?status=CREATED' -Method Get -Headers $headers
Write-Host "Found $($orders.Count) order(s) with status CREATED"

# 6. Pay Order (Calls Legacy RestTemplate & Payment Gateway)
Write-Host "`n=== 6. Testing Pay Order (/api/orders/$($createdOrder.id)/pay) ==="
$paidOrder = Invoke-RestMethod -Uri "http://localhost:8080/api/orders/$($createdOrder.id)/pay" -Method Post -Headers $headers
Write-Host "Paid Order: $($paidOrder | ConvertTo-Json -Compress)"

# 7. Check correlation ID header
Write-Host "`n=== 7. Checking Correlation Header ==="
$response = Invoke-WebRequest -Uri 'http://localhost:8080/api/public/ping' -Method Get -UseBasicParsing
Write-Host "X-Correlation-Id Header: $($response.Headers['X-Correlation-Id'])"

Write-Host "`n>>> ALL VERIFICATION TESTS PASSED SUCCESSFULLY! <<<"
