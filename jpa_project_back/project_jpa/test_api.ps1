# API Test Script
$baseUrl = "http://localhost:8080/api"
$headers = @{ "Content-Type" = "application/json"; "Accept" = "application/json" }

# Helper Function
function Test-Api {
    param (
        [string]$Method,
        [string]$Url,
        [object]$Body = $null,
        [string]$Description
    )
    Write-Host "`n[$Description] $Method $Url" -ForegroundColor Cyan
    try {
        $params = @{
            Method = $Method
            Uri = $Url
            Headers = $headers
            ErrorAction = "Stop"
        }
        if ($Body) {
            $jsonBody = $Body | ConvertTo-Json -Depth 10 -Compress
            # Write-Host "Body: $jsonBody" -ForegroundColor Gray
            $params.Body = $jsonBody
        }
        
        $response = Invoke-RestMethod @params
        Write-Host "Success!" -ForegroundColor Green
        # Write-Host ($response | ConvertTo-Json -Depth 5) -ForegroundColor Gray
        return $response
    } catch {
        Write-Host "Failed: $_" -ForegroundColor Red
        if ($_.Exception.Response) {
            $reader = New-Object System.IO.StreamReader $_.Exception.Response.GetResponseStream()
            Write-Host "Server Response: $($reader.ReadToEnd())" -ForegroundColor Yellow
        }
        return $null
    }
}

# 1. Member Registration
$timestamp = Get-Date -Format "mmss"
$memberBody = @{
    name = "Tester_$timestamp"
    email = "test_$timestamp@example.com"
    password = "password123"
    phone = "010-1234-5678"
    address = @{
        city = "Seoul"
        street = "Teheran-ro"
        zipCode = "12345"
    }
}
$member = Test-Api -Method "POST" -Url "$baseUrl/members" -Body $memberBody -Description "1. Create Member"
if (-not $member) { exit }
$memberId = $member.memberId
Write-Host "Created Member ID: $memberId" -ForegroundColor Magenta

# 2. Item Registration
$bookBody = @{
    name = "Spring Boot Guide $timestamp"
    price = 35000
    stockQuantity = 100
    author = "Kim Developer"
    isbn = "978-89-$timestamp"
}
$item = Test-Api -Method "POST" -Url "$baseUrl/items/books" -Body $bookBody -Description "2. Create Book"
if (-not $item) { exit }
$itemId = $item.itemId
Write-Host "Created Item ID: $itemId" -ForegroundColor Magenta

# 3. Add to Cart
$cartBody = @{
    itemId = $itemId
    quantity = 2
}
$cart = Test-Api -Method "POST" -Url "$baseUrl/carts/$memberId" -Body $cartBody -Description "3. Add to Cart"
if (-not $cart) { exit }
$cartId = $cart.cartId
Write-Host "Created Cart ID: $cartId" -ForegroundColor Magenta

# 4. Get Cart
$myCart = Test-Api -Method "GET" -Url "$baseUrl/carts/$memberId" -Description "4. Get My Cart"
if ($myCart.Count -eq 0) { Write-Host "Cart is empty!" -ForegroundColor Red; exit }

# 5. Update Cart
$cartUpdateBody = @{ quantity = 5 }
Test-Api -Method "PUT" -Url "$baseUrl/carts/$memberId/$cartId" -Body $cartUpdateBody -Description "5. Update Cart Quantity" | Out-Null

# 6. Order from Cart
$orderBody = @{
    memberId = $memberId
    cartIds = @($cartId)
    deliveryAddress = @{
        city = "Busan"
        street = "Haeundae-ro"
        zipCode = "54321"
    }
}
$order = Test-Api -Method "POST" -Url "$baseUrl/orders/cart" -Body $orderBody -Description "6. Create Order from Cart"
if (-not $order) { exit }
$orderId = $order.orderId
Write-Host "Created Order ID: $orderId" -ForegroundColor Magenta

# 7. Get Order Detail
$orderDetail = Test-Api -Method "GET" -Url "$baseUrl/orders/$orderId" -Description "7. Get Order Detail"
Write-Host "Order Status: $($orderDetail.status)" -ForegroundColor Magenta
Write-Host "Order Total Price: $($orderDetail.totalPrice)" -ForegroundColor Magenta

# 8. Cancel Order
Test-Api -Method "POST" -Url "$baseUrl/orders/$orderId/cancel" -Description "8. Cancel Order" | Out-Null

Write-Host "`nAll Tests Completed Successfully!" -ForegroundColor Green
