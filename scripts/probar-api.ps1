$base = "http://localhost:8080"
$k = @{ "x-api-key" = "123456" }
$log = Join-Path $PSScriptRoot "..\resultado-pruebas.txt"
"" | Set-Content $log

function Test-Case($name, $script) {
    try {
        & $script
        "PASS - $name" | Tee-Object -FilePath $log -Append
    } catch {
        "FAIL - $name : $($_.Exception.Message)" | Tee-Object -FilePath $log -Append
    }
}

Test-Case "Sin API key devuelve error" {
    try {
        Invoke-WebRequest "$base/api/v1/polizas" -UseBasicParsing | Out-Null
        throw "Debia fallar"
    } catch {
        if ($_.Exception.Response.StatusCode.value__ -ne 401) { throw $_ }
    }
}

Test-Case "Listar polizas COLECTIVA ACTIVA" {
    $r = Invoke-RestMethod "$base/api/v1/polizas?tipo=COLECTIVA&estado=ACTIVA" -Headers $k
    if ($r.Count -lt 1) { throw "Sin resultados" }
}

Test-Case "GET riesgos de colectiva" {
    $r = Invoke-RestMethod "$base/api/v1/polizas/b2222222-2222-2222-2222-222222222222/riesgos" -Headers $k
    if ($r.Count -lt 1) { throw "Sin riesgos" }
}

Test-Case "POST core-mock evento" {
    Invoke-RestMethod "$base/core-mock/evento" -Method POST -Headers $k -ContentType "application/json" `
        -Body '{"evento":"ACTUALIZACION","polizaId":"b2222222-2222-2222-2222-222222222222"}' | Out-Null
}

Test-Case "Renovar poliza cancelada falla" {
    try {
        Invoke-RestMethod "$base/api/v1/polizas/c3333333-3333-3333-3333-333333333333/renovar" -Method POST -Headers $k `
            -ContentType "application/json" -Body '{"ipc":3}' | Out-Null
        throw "Debia fallar"
    } catch {
        if ($_.ErrorDetails.Message -notmatch "cancelada" -and $_.Exception.Response.StatusCode.value__ -ne 400) { throw $_ }
    }
}

Test-Case "Agregar riesgo a INDIVIDUAL falla (400)" {
    try {
        Invoke-RestMethod "$base/api/v1/polizas/a1111111-1111-1111-1111-111111111111/riesgos" -Method POST -Headers $k `
            -ContentType "application/json" -Body '{"descripcion":"X"}' | Out-Null
        throw "Debia fallar"
    } catch {
        $code = $_.Exception.Response.StatusCode.value__
        if ($code -ne 400) { throw "Esperaba 400, obtuvo $code" }
    }
}

Write-Host "`n=== RESULTADOS ===" -ForegroundColor Cyan
Get-Content $log
