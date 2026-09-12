# Smoke test - ASCII only (avoid PowerShell 5.1 encoding issues)
$base = "http://localhost:8080/api"
$pass = 0; $fail = 0

function Check($name, $ok, $extra = "") {
  if ($ok) { $script:pass++; Write-Output "[PASS] $name $extra" }
  else { $script:fail++; Write-Output "[FAIL] $name $extra" }
}

# ============ 1. Public APIs ============
$r = Invoke-RestMethod "$base/products?page=1&size=5"
Check "product-list" ($r.code -eq 200 -and $r.data.total -eq 24) "total=$($r.data.total)"

$r = Invoke-RestMethod "$base/products/1"
Check "product-detail" ($r.code -eq 200 -and $r.data.name -like "*iPhone*") "lowest=$($r.data.lowestFinalPrice) platforms=$($r.data.platformCount)"

$r = Invoke-RestMethod "$base/categories"
Check "category-list" ($r.code -eq 200 -and $r.data.Count -eq 6)

$r = Invoke-RestMethod "$base/compare/products/1/prices"
$low = @($r.data | Where-Object { $_.lowest })
Check "multi-platform-prices" ($r.code -eq 200 -and $r.data.Count -ge 4 -and $low.Count -eq 1) "platforms=$($r.data.Count) lowest=$($low[0].platformName) final=$($low[0].finalPrice)"
$sample = $r.data[0]
$expect = [math]::Round($sample.currentPrice + $sample.shippingFee - $sample.couponAmount, 2)
Check "final-price-formula" ([math]::Abs($sample.finalPrice - $expect) -lt 0.01) "final=$($sample.finalPrice) expect=$expect"

$r = Invoke-RestMethod "$base/compare/products/1/lowest"
Check "lowest-recommend" ($r.code -eq 200 -and $r.data.lowest -eq $true)

$r = Invoke-RestMethod "$base/compare/products/1/history?days=90"
Check "history-trend" ($r.code -eq 200 -and $r.data.Count -ge 4 -and $r.data[0].points.Count -ge 90) "points=$($r.data[0].points.Count) (>=90, may include fresh collect points)"

# ============ 2. Auth ============
$r = Invoke-RestMethod -Method Post "$base/auth/login" -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes('{"username":"user","password":"user123"}'))
$userToken = $r.data.token
Check "user-login" ($r.code -eq 200 -and $userToken) "nickname=$($r.data.user.nickname)"
$uh = @{ Authorization = "Bearer $userToken" }

$r = Invoke-RestMethod -Method Post "$base/auth/login" -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes('{"username":"admin","password":"admin123"}'))
$adminToken = $r.data.token
Check "admin-login" ($r.code -eq 200 -and $r.data.user.role -eq "ADMIN")
$ah = @{ Authorization = "Bearer $adminToken" }

$r = Invoke-RestMethod "$base/auth/me" -Headers $uh
Check "auth-me" ($r.code -eq 200 -and $r.data.username -eq "user")

try {
  $r401 = Invoke-WebRequest "$base/cart" -UseBasicParsing
  $body401 = $r401.Content | ConvertFrom-Json
  Check "unauth-cart-401" ($body401.code -eq 401) "code=$($body401.code)"
} catch { Check "unauth-cart-401" $false $_.Exception.Message }

# ============ 3. Cart / Order / Pay ============
$r = Invoke-RestMethod -Method Post "$base/cart" -Headers $uh -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes('{"productId":3,"quantity":2}'))
Check "add-cart" ($r.code -eq 200 -and $r.data.items.Count -ge 1)

$item = $r.data.items[-1]
$r = Invoke-RestMethod -Method Put "$base/cart/$($item.id)" -Headers $uh -ContentType "application/json" -Body '{"quantity":3}'
Check "update-cart" ($r.code -eq 200)

$r = Invoke-RestMethod -Method Post "$base/orders" -Headers $uh -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes('{"items":[{"productId":3,"quantity":3}],"fromCart":false,"remark":"smoke-test"}'))
$orderId = $r.data
Check "create-order" ($r.code -eq 200 -and $orderId) "orderId=$orderId"

$r = Invoke-RestMethod "$base/orders/$orderId" -Headers $uh
Check "order-detail" ($r.code -eq 200 -and $r.data.status -eq "PENDING_PAYMENT") "amount=$($r.data.totalAmount)"

$r = Invoke-RestMethod -Method Post "$base/orders/$orderId/pay" -Headers $uh
$r = Invoke-RestMethod "$base/orders/$orderId" -Headers $uh
Check "mock-pay" ($r.data.status -eq "PAID" -and $r.data.payTime) "status=$($r.data.status)"

# ============ 4. Price alert + collect -> notification ============
# Task 1 collects JD (platform 1). Set the target above JD's worst-case post-collect
# final price (mock collector walks +/-5%, shipping up to 10, plus margin for a
# possible cron collect between read and manual run) so notification deterministically fires.
$r = Invoke-RestMethod "$base/compare/products/1/prices"
$jd = @($r.data | Where-Object { $_.platformId -eq 1 })[0]
$targetPrice = [math]::Round($jd.currentPrice * 1.11 + 20, 2)
$alertBody = '{"productId":1,"targetPrice":' + $targetPrice + '}'
$r = Invoke-RestMethod -Method Post "$base/price-alerts" -Headers $uh -ContentType "application/json; charset=utf-8" -Body ([Text.Encoding]::UTF8.GetBytes($alertBody))
Check "set-price-alert" ($r.code -eq 200) "target=$targetPrice"

$r = Invoke-RestMethod "$base/price-alerts" -Headers $uh
Check "my-price-alerts" ($r.code -eq 200 -and $r.data.Count -ge 1)

$r = Invoke-RestMethod -Method Post "$base/admin/collect-tasks/1/run" -Headers $ah
Check "run-collect-task" ($r.code -eq 200)
Start-Sleep -Seconds 8

$r = Invoke-RestMethod "$base/admin/collect-logs?page=1&size=5" -Headers $ah
$latest = $r.data.list[0]
Check "collect-log" ($r.code -eq 200 -and $latest.status -eq "SUCCESS") "task=$($latest.taskName) items=$($latest.itemsCount) cost=$($latest.costMs)ms"

$r = Invoke-RestMethod "$base/notifications?page=1&size=10" -Headers $uh
$dropNotice = @($r.data.list | Where-Object { $_.type -eq "PRICE_DROP" })
Check "price-drop-notification" ($dropNotice.Count -ge 1) "unread=$($r.data.unreadCount) title=$($dropNotice[0].title)"

# ============ 5. Admin APIs ============
$r = Invoke-RestMethod "$base/admin/dashboard/stats" -Headers $ah
Check "dashboard-stats" ($r.code -eq 200 -and $r.data.totalUsers -ge 5 -and $r.data.salesTrend.Count -gt 0) "sales=$($r.data.totalSales) orders=$($r.data.totalOrders) trendDays=$($r.data.salesTrend.Count)"

$r = Invoke-RestMethod "$base/admin/users?page=1&size=5" -Headers $ah
Check "admin-users" ($r.code -eq 200 -and $r.data.total -ge 5)

$r = Invoke-RestMethod "$base/admin/products?page=1&size=5" -Headers $ah
Check "admin-products" ($r.code -eq 200)

$r = Invoke-RestMethod "$base/admin/orders?page=1&size=5" -Headers $ah
Check "admin-orders" ($r.code -eq 200 -and $r.data.total -ge 15) "orders=$($r.data.total)"

$r = Invoke-RestMethod "$base/admin/payments?page=1&size=5" -Headers $ah
Check "admin-payments" ($r.code -eq 200 -and $r.data.total -ge 13)

$r = Invoke-RestMethod "$base/admin/platforms" -Headers $ah
Check "admin-platforms" ($r.code -eq 200 -and $r.data.Count -eq 5)

$r = Invoke-RestMethod "$base/admin/collect-tasks?page=1&size=10" -Headers $ah
Check "admin-collect-tasks" ($r.code -eq 200 -and $r.data.total -eq 5)

try {
  $r403 = Invoke-WebRequest "$base/admin/users" -Headers $uh -UseBasicParsing
  $body403 = $r403.Content | ConvertFrom-Json
  Check "user-access-admin-403" ($body403.code -eq 403)
} catch { Check "user-access-admin-403" $false $_.Exception.Message }

# ============ 6. Mark read ============
$r = Invoke-RestMethod -Method Put "$base/notifications/read-all" -Headers $uh
$r = Invoke-RestMethod "$base/notifications?page=1&size=5" -Headers $uh
Check "read-all" ($r.data.unreadCount -eq 0)

Write-Output ""
Write-Output "========== RESULT: PASS=$pass FAIL=$fail =========="
