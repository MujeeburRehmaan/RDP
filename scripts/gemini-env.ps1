if(Test-Path "$root\gemini.key"){
 $env:GEMINI_API_KEY=[System.Net.NetworkCredential]::new('',(Get-Content "$root\gemini.key" | ConvertTo-SecureString)).Password
 $env:GEMINI_MODEL=(Get-Content "$root\gemini.model" -First 1).Trim()
}
