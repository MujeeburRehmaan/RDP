$ErrorActionPreference="Stop"
Set-Location (Join-Path $PSScriptRoot '..')
$secret=Read-Host 'Paste your Google AI Studio Gemini API key (hidden), then press Enter' -AsSecureString
$plain=[System.Net.NetworkCredential]::new('', $secret).Password.Trim()
if(!$plain){throw 'No key entered.'}
try{
 $models=Invoke-RestMethod 'https://generativelanguage.googleapis.com/v1beta/models?pageSize=1000' -Headers @{'x-goog-api-key'=$plain} -TimeoutSec 30
}catch{throw 'Google did not confirm the key. Check the key, Gemini API access and internet connection. No change made.'}
$available=@($models.models | Where-Object { $_.supportedGenerationMethods -contains 'generateContent' } | ForEach-Object {$_.name -replace '^models/',''})
$model=@('gemini-3.5-flash-lite','gemini-3.1-flash-lite','gemini-2.5-flash-lite','gemini-2.5-flash') | Where-Object { $available -contains $_ } | Select-Object -First 1
if(!$model){$model=$available | Where-Object {$_ -match '^gemini-[0-9.]+-flash(-lite)?$'} | Select-Object -First 1}
if(!$model){throw 'No compatible Gemini Flash model available for this account.'}
$plain | ConvertTo-SecureString -AsPlainText -Force | ConvertFrom-SecureString | Set-Content gemini.key
$model | Set-Content gemini.model
Write-Host "Saved $model for your Windows account. Restart the backend to apply."
