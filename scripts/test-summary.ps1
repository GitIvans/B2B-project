param(
    [switch]$OpenCoverage
)

$ErrorActionPreference = "Stop"

function Get-CoveragePercent {
    param(
        [double]$Covered,
        [double]$Missed
    )

    $total = $Covered + $Missed
    if ($total -eq 0) {
        return "n/a"
    }

    return ("{0:N1}%" -f (($Covered / $total) * 100))
}

$root = Resolve-Path (Join-Path $PSScriptRoot "..")
$reportFiles = Get-ChildItem -Path $root -Recurse -Filter "TEST-*.xml" |
    Where-Object { $_.FullName -like "*\target\surefire-reports\*" }

if (-not $reportFiles) {
    Write-Host "No test reports found. Run 'mvn test' first." -ForegroundColor Yellow
    exit 0
}

$modules = @{}

foreach ($file in $reportFiles) {
    [xml]$xml = Get-Content $file.FullName
    $suite = $xml.testsuite
    if (-not $suite) {
        continue
    }

    $relative = $file.FullName.Substring($root.Path.Length + 1)
    $module = $relative.Split([IO.Path]::DirectorySeparatorChar)[0]

    if (-not $modules.ContainsKey($module)) {
        $modules[$module] = [ordered]@{
            Tests = 0
            Failures = 0
            Errors = 0
            Skipped = 0
        }
    }

    $modules[$module].Tests += [int]$suite.tests
    $modules[$module].Failures += [int]$suite.failures
    $modules[$module].Errors += [int]$suite.errors
    $modules[$module].Skipped += [int]$suite.skipped
}

$totalTests = 0
$totalFailures = 0
$totalErrors = 0
$totalSkipped = 0

Write-Host ""
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "------------" -ForegroundColor Cyan

foreach ($moduleName in ($modules.Keys | Sort-Object)) {
    $module = $modules[$moduleName]
    $totalTests += $module.Tests
    $totalFailures += $module.Failures
    $totalErrors += $module.Errors
    $totalSkipped += $module.Skipped

    Write-Host ("{0,-22} tests={1,3} failures={2,2} errors={3,2} skipped={4,2}" -f `
        $moduleName, $module.Tests, $module.Failures, $module.Errors, $module.Skipped)
}

Write-Host "------------" -ForegroundColor Cyan
Write-Host ("TOTAL                  tests={0,3} failures={1,2} errors={2,2} skipped={3,2}" -f `
    $totalTests, $totalFailures, $totalErrors, $totalSkipped) -ForegroundColor Green

$coverageCsvFiles = Get-ChildItem -Path $root -Recurse -Filter "jacoco.csv" |
    Where-Object { $_.FullName -like "*\target\site\jacoco\jacoco.csv" }

if ($coverageCsvFiles) {
    Write-Host ""
    Write-Host "Coverage Summary" -ForegroundColor Cyan
    Write-Host "----------------" -ForegroundColor Cyan

    $totalInstructionMissed = 0
    $totalInstructionCovered = 0
    $totalBranchMissed = 0
    $totalBranchCovered = 0
    $totalLineMissed = 0
    $totalLineCovered = 0

    foreach ($csvFile in ($coverageCsvFiles | Sort-Object FullName)) {
        $relative = $csvFile.FullName.Substring($root.Path.Length + 1)
        $moduleName = $relative.Split([IO.Path]::DirectorySeparatorChar)[0]
        $rows = Import-Csv $csvFile.FullName

        $instructionMissed = ($rows | Measure-Object -Property INSTRUCTION_MISSED -Sum).Sum
        $instructionCovered = ($rows | Measure-Object -Property INSTRUCTION_COVERED -Sum).Sum
        $branchMissed = ($rows | Measure-Object -Property BRANCH_MISSED -Sum).Sum
        $branchCovered = ($rows | Measure-Object -Property BRANCH_COVERED -Sum).Sum
        $lineMissed = ($rows | Measure-Object -Property LINE_MISSED -Sum).Sum
        $lineCovered = ($rows | Measure-Object -Property LINE_COVERED -Sum).Sum

        $totalInstructionMissed += $instructionMissed
        $totalInstructionCovered += $instructionCovered
        $totalBranchMissed += $branchMissed
        $totalBranchCovered += $branchCovered
        $totalLineMissed += $lineMissed
        $totalLineCovered += $lineCovered

        $instructionPct = Get-CoveragePercent $instructionCovered $instructionMissed
        $branchPct = Get-CoveragePercent $branchCovered $branchMissed
        $linePct = Get-CoveragePercent $lineCovered $lineMissed

        Write-Host ("{0,-22} instructions={1,6} branches={2,6} lines={3,6}" -f `
            $moduleName, $instructionPct, $branchPct, $linePct)
    }

    Write-Host "----------------" -ForegroundColor Cyan
    Write-Host ("TOTAL                  instructions={0,6} branches={1,6} lines={2,6}" -f `
        (Get-CoveragePercent $totalInstructionCovered $totalInstructionMissed),
        (Get-CoveragePercent $totalBranchCovered $totalBranchMissed),
        (Get-CoveragePercent $totalLineCovered $totalLineMissed)) -ForegroundColor Green
}

$coverageReports = Get-ChildItem -Path $root -Recurse -Filter "index.html" |
    Where-Object { $_.FullName -like "*\target\site\jacoco\index.html" }

if ($coverageReports) {
    Write-Host ""
    Write-Host "Coverage reports" -ForegroundColor Cyan
    Write-Host "----------------" -ForegroundColor Cyan

    foreach ($report in $coverageReports) {
        $relative = $report.FullName.Substring($root.Path.Length + 1)
        Write-Host $relative
    }

    if ($OpenCoverage) {
        Start-Process $coverageReports[0].FullName
    }
} else {
    Write-Host ""
    Write-Host "No JaCoCo coverage reports found. Run 'mvn verify' to generate them." -ForegroundColor Yellow
}
