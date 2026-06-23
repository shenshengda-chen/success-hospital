Add-Type -AssemblyName UIAutomationClient
Add-Type -AssemblyName UIAutomationTypes

$automation = [System.Windows.Automation.AutomationElement]::RootElement
$chromeProcessIds = @(Get-Process chrome -ErrorAction SilentlyContinue | ForEach-Object { $_.Id })
if ($chromeProcessIds.Count -eq 0) {
    Write-Output "No chrome.exe process detected."
    exit 0
}

function New-Text([int[]]$CodePoints) {
    -join ($CodePoints | ForEach-Object { [char]$_ })
}

$buttonNames = @(
    (New-Text @(0x53D6, 0x6D88)),
    (New-Text @(0x5426)),
    (New-Text @(0x7A0D, 0x540E)),
    (New-Text @(0x4EE5, 0x540E, 0x518D, 0x8BF4)),
    (New-Text @(0x4E0D, 0xFF0C, 0x8C22, 0x8C22)),
    "Cancel", "No", "Not now", "Later", "No thanks", "Dismiss"
)

$warningKeywords = @(
    "automated test software",
    "automation",
    "warning",
    (New-Text @(0x81EA, 0x52A8, 0x6D4B, 0x8BD5)),
    (New-Text @(0x811A, 0x672C)),
    (New-Text @(0x8B66, 0x544A))
)

$dismissed = @()
foreach ($window in $automation.FindAll([System.Windows.Automation.TreeScope]::Children, [System.Windows.Automation.Condition]::TrueCondition)) {
    if ($chromeProcessIds -notcontains $window.Current.ProcessId) {
        continue
    }
    $name = $window.Current.Name
    $text = $name
    $descendants = $window.FindAll([System.Windows.Automation.TreeScope]::Descendants, [System.Windows.Automation.Condition]::TrueCondition)
    foreach ($element in $descendants) {
        if ($element.Current.Name) {
            $text += "`n" + $element.Current.Name
        }
    }
    $hasWarning = $false
    foreach ($keyword in $warningKeywords) {
        if ($text.IndexOf($keyword, [System.StringComparison]::OrdinalIgnoreCase) -ge 0) {
            $hasWarning = $true
            break
        }
    }
    if (-not $hasWarning) {
        continue
    }

    $buttons = $descendants | Where-Object {
        $_.Current.ControlType -eq [System.Windows.Automation.ControlType]::Button
    }
    foreach ($button in $buttons) {
        if ($buttonNames -contains $button.Current.Name) {
            try {
                $pattern = $button.GetCurrentPattern([System.Windows.Automation.InvokePattern]::Pattern)
                $pattern.Invoke()
                $dismissed += "$name -> $($button.Current.Name)"
                Start-Sleep -Milliseconds 500
            } catch {
                # Some Chrome controls expose a button role but are not invokable.
            }
        }
    }
}

if ($dismissed.Count -gt 0) {
    Write-Output ("Dismissed Chrome warning controls: " + ($dismissed -join "; "))
} else {
    Write-Output "No dismissible Chrome warning controls detected."
}
