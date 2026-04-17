$ErrorActionPreference = "Stop"

$projectRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
$controllerRoot = Join-Path $projectRoot "src/main/java/com/dannycodes/danipay"
$outputDir = Join-Path $projectRoot "postman"
$outputFile = Join-Path $outputDir "Danipay.postman_collection.json"

if (-not (Test-Path $outputDir)) {
	New-Item -ItemType Directory -Path $outputDir | Out-Null
}

$bodyTemplates = @{
	"POST /api/auth/register" = "{`n  `"firstName`": `"John`",`n  `"lastName`": `"Doe`",`n  `"middleName`": `"Michael`",`n  `"email`": `"john.doe@example.com`",`n  `"phoneNumber`": `"+2348012345678`",`n  `"password`": `"Password123!`",`n  `"otpChannel`": `"EMAIL`"`n}"
	"POST /api/auth/login" = "{`n  `"identifier`": `"{{adminIdentifier}}`",`n  `"password`": `"{{adminPassword}}`",`n  `"otpChannel`": `"EMAIL`"`n}"
	"POST /api/auth/refresh" = "{`n  `"refreshToken`": `"{{refreshToken}}`"`n}"
	"POST /api/auth/verify-otp" = "{`n  `"channel`": `"EMAIL`",`n  `"code`": `"123456`"`n}"
	"POST /api/auth/resend-otp" = "{`n  `"channel`": `"SMS`"`n}"
	"PUT /api/profile/me" = "{`n  `"firstName`": `"John`",`n  `"lastName`": `"Doe`",`n  `"city`": `"Lagos`",`n  `"state`": `"Lagos`",`n  `"country`": `"NG`",`n  `"sourceOfFunds`": `"SALARY`"`n}"
	"POST /api/wallets" = "{`n  `"currency`": `"NGN`"`n}"
	"POST /api/wallets/{walletId}/fund" = "{`n  `"reference`": `"FUND-{{$timestamp}}`",`n  `"amount`": 1000.00`n}"
	"POST /api/wallets/me/fund" = "{`n  `"reference`": `"FUND-{{$timestamp}}`",`n  `"amount`": 1000.00`n}"
	"POST /api/transfers" = "{`n  `"reference`": `"TRF-{{$timestamp}}`",`n  `"fromWalletId`": {{walletId}},`n  `"toWalletId`": {{toWalletId}},`n  `"amount`": 500.00`n}"
	"POST /api/kyc/submit" = "{`n  `"fullName`": `"John Doe`",`n  `"dateOfBirth`": `"1990-01-01`",`n  `"address`": `"12 Marina Road`",`n  `"bvn`": `"12345678901`",`n  `"nin`": `"12345678901`"`n}"
	"POST /api/bills/catalog/verify-customer" = "{`n  `"serviceId`": `"ikeja-electric`",`n  `"customerId`": `"12345678901`",`n  `"type`": `"prepaid`"`n}"
	"POST /api/bills/airtime" = "{`n  `"reference`": `"AIR-{{$timestamp}}`",`n  `"walletId`": {{walletId}},`n  `"phoneNumber`": `"08012345678`",`n  `"network`": `"MTN`",`n  `"amount`": 1000.00`n}"
	"POST /api/bills/data" = "{`n  `"reference`": `"DATA-{{$timestamp}}`",`n  `"walletId`": {{walletId}},`n  `"phoneNumber`": `"08012345678`",`n  `"network`": `"MTN`",`n  `"variationCode`": `"mtn-10gb`",`n  `"amount`": 3500.00`n}"
	"POST /api/bills/electricity" = "{`n  `"reference`": `"ELEC-{{$timestamp}}`",`n  `"walletId`": {{walletId}},`n  `"phoneNumber`": `"08012345678`",`n  `"disco`": `"ikeja-electric`",`n  `"meterNumber`": `"12345678901`",`n  `"meterType`": `"PREPAID`",`n  `"amount`": 5000.00`n}"
	"POST /api/bills/tv" = "{`n  `"reference`": `"TV-{{$timestamp}}`",`n  `"walletId`": {{walletId}},`n  `"phoneNumber`": `"08012345678`",`n  `"service`": `"dstv`",`n  `"smartcardNumber`": `"0123456789`",`n  `"variationCode`": `"dstv-padi`",`n  `"amount`": 3600.00`n}"
	"POST /api/payments/paystack/initialize" = "{`n  `"walletId`": {{walletId}},`n  `"amount`": 5000.00,`n  `"callbackUrl`": `"https://example.com/paystack-callback`"`n}"
	"POST /api/agent/bills/airtime" = "{`n  `"reference`": `"AG-AIR-{{$timestamp}}`",`n  `"agentWalletId`": {{walletId}},`n  `"customerPhoneNumber`": `"08012345678`",`n  `"network`": `"MTN`",`n  `"amount`": 1000.00,`n  `"cashCollectedAmount`": 1000.00`n}"
	"POST /api/agent/bills/data" = "{`n  `"reference`": `"AG-DATA-{{$timestamp}}`",`n  `"agentWalletId`": {{walletId}},`n  `"customerPhoneNumber`": `"08012345678`",`n  `"network`": `"MTN`",`n  `"variationCode`": `"mtn-10gb`",`n  `"amount`": 3500.00,`n  `"cashCollectedAmount`": 3500.00`n}"
	"POST /api/agent/bills/electricity" = "{`n  `"reference`": `"AG-ELEC-{{$timestamp}}`",`n  `"agentWalletId`": {{walletId}},`n  `"customerPhoneNumber`": `"08012345678`",`n  `"disco`": `"ikeja-electric`",`n  `"meterNumber`": `"12345678901`",`n  `"meterType`": `"PREPAID`",`n  `"amount`": 5000.00,`n  `"cashCollectedAmount`": 5000.00`n}"
	"POST /api/agent/bills/tv" = "{`n  `"reference`": `"AG-TV-{{$timestamp}}`",`n  `"agentWalletId`": {{walletId}},`n  `"customerPhoneNumber`": `"08012345678`",`n  `"service`": `"dstv`",`n  `"smartcardNumber`": `"0123456789`",`n  `"variationCode`": `"dstv-padi`",`n  `"amount`": 3600.00,`n  `"cashCollectedAmount`": 3600.00`n}"
	"POST /api/partners/org/members" = "{`n  `"email`": `"member{{$timestamp}}@example.com`",`n  `"phoneNumber`": `"+2348010000000`",`n  `"password`": `"Password123!`",`n  `"firstName`": `"Jane`",`n  `"lastName`": `"Doe`",`n  `"middleName`": `"Ann`",`n  `"memberRole`": `"SALES_OFFICER`",`n  `"supervisorMemberId`": null`n}"
	"PUT /api/partners/org/members/{memberId}/role" = "{`n  `"memberRole`": `"TEAM_LEAD`"`n}"
	"PUT /api/partners/org/members/{memberId}/supervisor" = "{`n  `"supervisorMemberId`": {{teamLeadMemberId}}`n}"
	"PUT /api/admin/users/{userId}/status" = "{`n  `"status`": `"ACTIVE`"`n}"
	"PUT /api/admin/wallets/{walletId}/status" = "{`n  `"status`": `"ACTIVE`"`n}"
	"PUT /api/admin/kyc/{userId}/status" = "{`n  `"status`": `"APPROVED`",`n  `"note`": `"Reviewed`"`n}"
	"POST /api/admin/partners" = "{`n  `"name`": `"Acme Partner`"`n}"
	"POST /api/admin/partners/{organizationId}/sales-officers" = "{`n  `"email`": `"sales{{$timestamp}}@example.com`",`n  `"phoneNumber`": `"+2348020000000`",`n  `"password`": `"Password123!`",`n  `"firstName`": `"Sales`",`n  `"lastName`": `"Officer`",`n  `"middleName`": `"A`",`n  `"teamLeadMemberId`": null`n}"
	"POST /api/admin/partners/{organizationId}/team-leads" = "{`n  `"email`": `"lead{{$timestamp}}@example.com`",`n  `"phoneNumber`": `"+2348030000000`",`n  `"password`": `"Password123!`",`n  `"firstName`": `"Team`",`n  `"lastName`": `"Lead`",`n  `"middleName`": `"B`"`n}"
	"PUT /api/admin/partners/{organizationId}/sales-officers/{salesOfficerMemberId}/supervisor" = "{`n  `"supervisorMemberId`": {{teamLeadMemberId}}`n}"
	"POST /api/admin/approvals/tier-upgrade" = "{`n  `"userId`": {{userId}},`n  `"targetTier`": `"TIER_2`",`n  `"note`": `"Upgrade request`"`n}"
	"POST /api/admin/approvals/reversal" = "{`n  `"transactionReference`": `"{{transactionReference}}`",`n  `"note`": `"Reverse transaction`"`n}"
	"POST /api/admin/approvals/{id}/approve" = "{`n  `"note`": `"Approved`"`n}"
	"POST /api/admin/approvals/{id}/reject" = "{`n  `"note`": `"Rejected`"`n}"
	"POST /api/admin/security/roles" = "{`n  `"name`": `"CUSTOM_ROLE`",`n  `"description`": `"Custom role`"`n}"
	"PUT /api/admin/security/roles/{roleId}/permissions" = "{`n  `"permissionCodes`": [`"USER_READ`", `"REPORT_VIEW`"]`n}"
	"PUT /api/admin/security/users/{userId}/roles" = "{`n  `"roleNames`": [`"ADMIN`", `"AGENT`"]`n}"
	"POST /api/webhooks/paystack" = "{`n  `"event`": `"charge.success`",`n  `"data`": {`n    `"reference`": `"{{transactionReference}}`"`n  }`n}"
}

$queryTemplates = @{
	"GET /api/transactions" = "walletId={{walletId}}&page=0&size=50"
	"GET /api/bills/payments" = "walletId={{walletId}}&page=0&size=50"
	"GET /api/bills/catalog/services" = "identifier=electricity"
	"GET /api/agent/reports/summary" = "from=&to="
	"GET /api/agent/reports/summary.csv" = "from=&to="
	"GET /api/agent/reports/team" = "from=&to="
	"GET /api/agent/reports/team.csv" = "from=&to="
	"GET /api/partners/org/reports/bills-summary" = "from=&to="
	"GET /api/partners/org/reports/bills-summary.csv" = "from=&to="
	"GET /api/admin/users" = "q=&status=&legacyRole=&emailVerified=&phoneVerified=&from=&to=&page=0&size=50"
	"GET /api/admin/users/export.csv" = "q=&status=&legacyRole=&emailVerified=&phoneVerified=&from=&to=&chunkSize=1000"
	"GET /api/admin/wallets" = "userId=&currency=&category=&status=&from=&to=&page=0&size=50"
	"GET /api/admin/wallets/export.csv" = "userId=&currency=&category=&status=&from=&to=&chunkSize=1000"
	"GET /api/admin/transactions" = "reference=&type=&status=&currency=&walletId=&fromWalletId=&toWalletId=&from=&to=&page=0&size=50"
	"GET /api/admin/transactions/export.csv" = "reference=&type=&status=&currency=&walletId=&fromWalletId=&toWalletId=&from=&to=&chunkSize=1000"
	"GET /api/admin/bill-payments" = "reference=&walletId=&billType=&status=&provider=&payerType=&performedByUserId=&from=&to=&page=0&size=50"
	"GET /api/admin/bill-payments/export.csv" = "reference=&walletId=&billType=&status=&provider=&payerType=&performedByUserId=&from=&to=&chunkSize=1000"
	"GET /api/admin/kyc" = "q=&userId=&status=&method=&from=&to=&page=0&size=50"
	"GET /api/admin/kyc/export.csv" = "q=&userId=&status=&method=&from=&to=&chunkSize=1000"
	"GET /api/admin/reports/bills" = "from=&to="
	"GET /api/admin/reports/bills.csv" = "from=&to="
	"GET /api/admin/approvals" = "status=&type=&makerUserId=&checkerUserId=&from=&to=&page=0&size=50"
	"GET /api/admin/audit/logs" = "userId=&action=&entityType=&entityId=&from=&to=&page=0&size=50"
}

$folderOrder = @("Auth", "Self-Service", "Bills", "Payments", "Agent", "Partner (Agent)", "Admin", "Webhooks")
$folderItems = @{}
foreach ($name in $folderOrder) { $folderItems[$name] = @() }

function Resolve-Folder([string]$path) {
	if ($path.StartsWith("/api/auth")) { return "Auth" }
	if ($path.StartsWith("/api/bills")) { return "Bills" }
	if ($path.StartsWith("/api/payments")) { return "Payments" }
	if ($path.StartsWith("/api/agent")) { return "Agent" }
	if ($path.StartsWith("/api/partners")) { return "Partner (Agent)" }
	if ($path.StartsWith("/api/admin")) { return "Admin" }
	if ($path.StartsWith("/api/webhooks")) { return "Webhooks" }
	return "Self-Service"
}

function Normalize-Path([string]$basePath, [string]$subPath) {
	$left = if ([string]::IsNullOrWhiteSpace($basePath)) { "" } else { $basePath.Trim() }
	$right = if ([string]::IsNullOrWhiteSpace($subPath)) { "" } else { $subPath.Trim() }
	$combined = "$left$right"
	if (-not $combined.StartsWith("/")) { $combined = "/$combined" }
	while ($combined.Contains("//")) { $combined = $combined.Replace("//", "/") }
	return $combined
}

function Parse-Mappings([string]$filePath) {
	$lines = Get-Content $filePath
	$basePath = ""
	foreach ($line in $lines) {
		if ($line -match '@RequestMapping\("([^"]+)"\)') {
			$basePath = $matches[1]
			break
		}
	}

	$results = @()
	foreach ($line in $lines) {
		if ($line -match '@(Get|Post|Put|Delete|Patch)Mapping(?:\((.*)\))?') {
			$method = $matches[1].ToUpperInvariant()
			$args = $matches[2]
			$subPath = ""
			if ($args -and $args -match '"([^"]+)"') {
				$subPath = $matches[1]
			}
			$path = Normalize-Path $basePath $subPath
			$results += [ordered]@{ method = $method; path = $path }
		}
	}
	return $results
}

$allControllers = Get-ChildItem -Recurse $controllerRoot -Filter *Controller.java
$seen = New-Object System.Collections.Generic.HashSet[string]

foreach ($controller in $allControllers) {
	foreach ($mapping in (Parse-Mappings $controller.FullName)) {
		$key = "$($mapping.method) $($mapping.path)"
		if ($seen.Contains($key)) { continue }
		$null = $seen.Add($key)

		$url = "{{baseUrl}}$($mapping.path)"
		if ($queryTemplates.ContainsKey($key)) {
			$url = "$url?$($queryTemplates[$key])"
		}

		$request = [ordered]@{
			method = $mapping.method
			header = @()
			url = $url
		}

		if (($mapping.method -in @("POST", "PUT", "PATCH")) -and $bodyTemplates.ContainsKey($key)) {
			$request.header += [ordered]@{ key = "Content-Type"; value = "application/json" }
			$request.body = [ordered]@{
				mode = "raw"
				raw = $bodyTemplates[$key]
				options = [ordered]@{ raw = [ordered]@{ language = "json" } }
			}
		}

		if ($mapping.path.EndsWith(".csv")) {
			$request.header += [ordered]@{ key = "Accept"; value = "text/csv" }
		}

		if ($key -in @("POST /api/auth/register", "POST /api/auth/login", "POST /api/auth/refresh", "POST /api/webhooks/paystack")) {
			$request.auth = [ordered]@{ type = "noauth" }
		}

		$item = [ordered]@{
			name = "$($mapping.method) $($mapping.path)"
			request = $request
		}

		if ($key -eq "POST /api/auth/login") {
			$item.event = @(
				[ordered]@{
					listen = "test"
					script = [ordered]@{
						type = "text/javascript"
						exec = @(
							"let json = {};",
							"try { json = pm.response.json(); } catch (e) {}",
							"if (json.token) pm.collectionVariables.set('accessToken', json.token);",
							"if (json.refreshToken) pm.collectionVariables.set('refreshToken', json.refreshToken);",
							"if (json.walletId) pm.collectionVariables.set('walletId', String(json.walletId));",
							"if (json.userId) pm.collectionVariables.set('userId', String(json.userId));"
						)
					}
				}
			)
		}

		if ($key -eq "POST /api/auth/refresh") {
			$item.event = @(
				[ordered]@{
					listen = "test"
					script = [ordered]@{
						type = "text/javascript"
						exec = @(
							"let json = {};",
							"try { json = pm.response.json(); } catch (e) {}",
							"if (json.token) pm.collectionVariables.set('accessToken', json.token);",
							"if (json.refreshToken) pm.collectionVariables.set('refreshToken', json.refreshToken);"
						)
					}
				}
			)
		}

		$folder = Resolve-Folder $mapping.path
		$folderItems[$folder] += $item
	}
}

foreach ($name in $folderOrder) {
	$folderItems[$name] = @($folderItems[$name] | Sort-Object name)
}

$collection = [ordered]@{
	info = [ordered]@{
		_postman_id = [guid]::NewGuid().ToString()
		name = "Danipay API (Full)"
		description = "Generated collection with all controller endpoints."
		schema = "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
	}
	auth = [ordered]@{
		type = "bearer"
		bearer = @(
			[ordered]@{ key = "token"; value = "{{accessToken}}"; type = "string" }
		)
	}
	variable = @(
		[ordered]@{ key = "baseUrl"; value = "http://localhost:8080" },
		[ordered]@{ key = "adminIdentifier"; value = "admin" },
		[ordered]@{ key = "adminPassword"; value = "password" },
		[ordered]@{ key = "userIdentifier"; value = "john.doe@example.com" },
		[ordered]@{ key = "userPassword"; value = "Password123!" },
		[ordered]@{ key = "accessToken"; value = "" },
		[ordered]@{ key = "refreshToken"; value = "" },
		[ordered]@{ key = "userId"; value = "1" },
		[ordered]@{ key = "walletId"; value = "1" },
		[ordered]@{ key = "toWalletId"; value = "2" },
		[ordered]@{ key = "memberId"; value = "1" },
		[ordered]@{ key = "organizationId"; value = "1" },
		[ordered]@{ key = "teamLeadMemberId"; value = "1" },
		[ordered]@{ key = "salesOfficerMemberId"; value = "2" },
		[ordered]@{ key = "roleId"; value = "1" },
		[ordered]@{ key = "approvalId"; value = "1" },
		[ordered]@{ key = "transactionReference"; value = "TRX-{{$timestamp}}" }
	)
	item = @()
}

foreach ($folder in $folderOrder) {
	if ($folderItems[$folder].Count -eq 0) { continue }
	$collection.item += [ordered]@{
		name = $folder
		item = @($folderItems[$folder])
	}
}

$json = $collection | ConvertTo-Json -Depth 20
Set-Content -Path $outputFile -Value $json -Encoding UTF8
Write-Output "Generated: $outputFile"
