$baseUrl = "http://localhost:8080/api"
$headers = @{ "Content-Type" = "application/json" }

# Helper Function
function Test-Endpoint {
    param (
        [string]$Method,
        [string]$Url,
        [string]$Body,
        [string]$Description
    )
    Write-Host "Testing: $Description [$Method $Url]" -NoNewline
    try {
        if ($Body) {
            # Ensure Body is UTF-8 encoded
            $enc = [System.Text.Encoding]::UTF8
            $bytes = $enc.GetBytes($Body)
            $response = Invoke-RestMethod -Method $Method -Uri $Url -Headers $headers -Body $bytes -ErrorAction Stop
        } else {
            $response = Invoke-RestMethod -Method $Method -Uri $Url -Headers $headers -ErrorAction Stop
        }
        Write-Host " - SUCCESS" -ForegroundColor Green
        return $response
    } catch {
        Write-Host " - FAILED" -ForegroundColor Red
        Write-Host "Error: $($_.Exception.Message)"
        if ($_.Exception.Response) {
            $stream = $_.Exception.Response.GetResponseStream()
            if ($stream) {
                $reader = New-Object System.IO.StreamReader $stream
                Write-Host "Server Response: $($reader.ReadToEnd())"
            }
        }
        return $null
    }
}

Write-Host "=== Starting API Specification Tests ===" -ForegroundColor Cyan

# ---------------------------------------------------------
# 1. Category API
# ---------------------------------------------------------
Write-Host "`n[1. Category API]" -ForegroundColor Yellow
$categoryBody = '{
    "name": "Test Category ' + (Get-Date -Format "HHmmss") + '"
}'
$categoryRes = Test-Endpoint -Method POST -Url "$baseUrl/categories" -Body $categoryBody -Description "1.1 Create Category"
$categoryId = $categoryRes.categoryId

Test-Endpoint -Method GET -Url "$baseUrl/categories" -Description "1.2 List Categories (Page)" | Out-Null
Test-Endpoint -Method GET -Url "$baseUrl/categories/all" -Description "1.3 List All Categories (List)" | Out-Null

if ($categoryId) {
    Test-Endpoint -Method GET -Url "$baseUrl/categories/$categoryId" -Description "1.4 Get Category Detail" | Out-Null
    
    Test-Endpoint -Method GET -Url "$baseUrl/categories/search?name=Test" -Description "1.5 Search Category" | Out-Null

    $updateCatBody = '{ "name": "Updated Category" }'
    Test-Endpoint -Method PUT -Url "$baseUrl/categories/$categoryId" -Body $updateCatBody -Description "1.6 Update Category" | Out-Null
}

# ---------------------------------------------------------
# 2. Item API
# ---------------------------------------------------------
Write-Host "`n[2. Item API]" -ForegroundColor Yellow
$bookBody = '{
    "name": "JPA Test Book ' + (Get-Date -Format "HHmmss") + '",
    "price": 35000,
    "stockQuantity": 100,
    "author": "Test Author",
    "isbn": "Test-ISBN-' + (Get-Random -Minimum 1000 -Maximum 9999) + '"
}'
$itemRes = Test-Endpoint -Method POST -Url "$baseUrl/items/books" -Body $bookBody -Description "2.1 Create Item (Book)"
$itemId = $itemRes.itemId

Test-Endpoint -Method GET -Url "$baseUrl/items" -Description "2.2 List Items" | Out-Null
Test-Endpoint -Method GET -Url "$baseUrl/items/search?minPrice=1000" -Description "2.3 Search Items" | Out-Null

if ($itemId) {
    Test-Endpoint -Method GET -Url "$baseUrl/items/$itemId" -Description "2.4 Get Item Detail" | Out-Null

    $updateItemBody = '{
        "name": "Updated Book Name",
        "price": 40000,
        "stockQuantity": 120
    }'
    Test-Endpoint -Method PUT -Url "$baseUrl/items/$itemId" -Body $updateItemBody -Description "2.5 Update Item" | Out-Null

    Test-Endpoint -Method POST -Url "$baseUrl/items/$itemId/stock/add?quantity=10" -Description "2.7 Stock Add" | Out-Null
    Test-Endpoint -Method POST -Url "$baseUrl/items/$itemId/stock/remove?quantity=5" -Description "2.7 Stock Remove" | Out-Null
}

# ---------------------------------------------------------
# 3. Member API
# ---------------------------------------------------------
Write-Host "`n[3. Member API]" -ForegroundColor Yellow
$email = "user" + (Get-Random -Minimum 1000 -Maximum 9999) + "@example.com"
$memberBody = '{
    "name": "Test User",
    "email": "' + $email + '",
    "password": "password123",
    "phone": "010-1234-5678",
    "address": {
      "city": "Seoul",
      "street": "Test Street 1",
      "zipCode": "12345"
    }
}'
$memberRes = Test-Endpoint -Method POST -Url "$baseUrl/members" -Body $memberBody -Description "1.1 Create Member"
$memberId = $memberRes.memberId

Test-Endpoint -Method GET -Url "$baseUrl/members" -Description "1.2 List Members" | Out-Null
Test-Endpoint -Method GET -Url "$baseUrl/members/search?email=user" -Description "1.3 Search Members" | Out-Null

if ($memberId) {
    Test-Endpoint -Method GET -Url "$baseUrl/members/$memberId" -Description "1.4 Get Member Detail" | Out-Null
}

# ---------------------------------------------------------
# 4. Cart API
# ---------------------------------------------------------
Write-Host "`n[4. Cart API]" -ForegroundColor Yellow
$cartId = $null
if ($memberId -and $itemId) {
    $cartBody = '{
        "itemId": ' + $itemId + ',
        "quantity": 2
    }'
    $cartRes = Test-Endpoint -Method POST -Url "$baseUrl/carts/$memberId" -Body $cartBody -Description "3.1 Add to Cart"
    $cartId = $cartRes.cartId

    Test-Endpoint -Method GET -Url "$baseUrl/carts/$memberId" -Description "3.2 Get My Cart" | Out-Null

    if ($cartId) {
        $updateCartBody = '{ "quantity": 3 }'
        Test-Endpoint -Method PUT -Url "$baseUrl/carts/$memberId/$cartId" -Body $updateCartBody -Description "3.3 Update Cart Item" | Out-Null
    }
}

# ---------------------------------------------------------
# 5. Order API
# ---------------------------------------------------------
Write-Host "`n[5. Order API]" -ForegroundColor Yellow

# 5.1 Direct Order
if ($memberId -and $itemId) {
    $orderBody = '{
        "memberId": ' + $memberId + ',
        "deliveryAddress": { "city": "Seoul", "street": "Order Street 1", "zipCode": "11111" },
        "orderItems": [
            { "itemId": ' + $itemId + ', "quantity": 1, "orderPrice": 35000 }
        ]
    }'
    $orderRes = Test-Endpoint -Method POST -Url "$baseUrl/orders" -Body $orderBody -Description "4.1 Create Order (Direct)"
    $orderId = $orderRes.orderId

    Test-Endpoint -Method GET -Url "$baseUrl/orders" -Description "4.3 List Orders" | Out-Null

    if ($orderId) {
        Test-Endpoint -Method GET -Url "$baseUrl/orders/$orderId" -Description "4.4 Get Order Detail" | Out-Null

        $deliveryBody = '{ "status": "IN_PROGRESS" }'
        Test-Endpoint -Method PATCH -Url "$baseUrl/orders/$orderId/delivery" -Body $deliveryBody -Description "4.6 Update Delivery Status" | Out-Null

            Test-Endpoint -Method POST -Url "$baseUrl/orders/$orderId/cancel" -Description "4.5 Cancel Order" | Out-Null

            }

        }

        

        # 5.2 Cart Order

        if ($memberId -and $cartId) {

            # Note: Cart item might be consumed if we logic allows it, but let's try.

            # The previous test updated cart item.

            $orderCartBody = '{

                "memberId": ' + $memberId + ',

                "cartIds": [' + $cartId + '],

                "deliveryAddress": { "city": "Seoul", "street": "Cart Order Street", "zipCode": "22222" }

            }'

            Test-Endpoint -Method POST -Url "$baseUrl/orders/cart" -Body $orderCartBody -Description "4.2 Create Order From Cart" | Out-Null

        }

        

        # ---------------------------------------------------------

        # Cleanup (Optional)

        # ---------------------------------------------------------

        Write-Host "`n[Cleanup]" -ForegroundColor Yellow

        if ($categoryId) {

           Test-Endpoint -Method DELETE -Url "$baseUrl/categories/$categoryId" -Description "5.7 Delete Category" | Out-Null

        }

        

        if ($itemId) {

            Write-Host "Testing: 2.6 Delete Item (Expect 409 Conflict if ordered) [$baseUrl/items/$itemId]" -NoNewline

            try {

                Invoke-RestMethod -Method DELETE -Uri "$baseUrl/items/$itemId" -Headers $headers -ErrorAction Stop

                Write-Host " - SUCCESS (Deleted)" -ForegroundColor Green

            } catch {

                if ($_.Exception.Response.StatusCode -eq [System.Net.HttpStatusCode]::Conflict) {

                     Write-Host " - SUCCESS (409 Conflict as expected due to existing order)" -ForegroundColor Green

                } else {

                     Write-Host " - FAILED" -ForegroundColor Red

                     Write-Host "Error: $($_.Exception.Message)"

                }

            }

        }

        