param(
    [Parameter(Mandatory = $true)][string]$token,
    [Parameter(Mandatory = $true)][string]$version,   # e.g. 0.0.1-dev6
    [string]$repo = 'JonnyVR1/morph-patches'
)
$ErrorActionPreference = 'Stop'
$headers = @{ Authorization = "token $token"; Accept = 'application/vnd.github+json' }
$tag = "v$version"
$mpp = "patches/build/libs/patches-$version.mpp"
if (-not (Test-Path $mpp)) { throw "missing $mpp - run :patches:repackMppWithPatchList first" }

$release = Invoke-RestMethod -Uri "https://api.github.com/repos/$repo/releases/tags/$tag" -Headers $headers
$apiBase = "https://api.github.com/repos/$repo/releases/$($release.id)"
$uploadBase = "https://uploads.github.com/repos/$repo/releases/$($release.id)/assets"
$targets = @("patches-$version.mpp", 'patches-list.json', 'patches-bundle.json')

$assets = Invoke-RestMethod -Uri "$apiBase/assets?per_page=100" -Headers $headers
foreach ($a in $assets) {
    if ($targets -contains $a.name) {
        Invoke-RestMethod -Method Delete -Uri "https://api.github.com/repos/$repo/releases/assets/$($a.id)" -Headers $headers | Out-Null
        Write-Output ("DELETED " + $a.name + " (id=" + $a.id + ", oldsize=" + $a.size + ")")
    }
}

function Upload-Asset($file, $name, $ctype) {
    $uri = $uploadBase + '?name=' + [uri]::EscapeDataString($name)
    $resp = Invoke-RestMethod -Method Post -Uri $uri -Headers $headers -ContentType $ctype -InFile $file
    Write-Output ("UPLOADED " + $resp.name + " size=" + $resp.size + " state=" + $resp.state)
}

Upload-Asset $mpp "patches-$version.mpp" 'application/octet-stream'
Upload-Asset 'patches-list.json' 'patches-list.json' 'application/json'
Upload-Asset 'patches-bundle.json' 'patches-bundle.json' 'application/json'

Write-Output '--- VERIFY ---'
$verify = Invoke-RestMethod -Uri "$apiBase/assets?per_page=100" -Headers $headers
foreach ($a in $verify) { Write-Output ("ASSET " + $a.name + " size=" + $a.size + " state=" + $a.state) }
Write-Output 'RELEASE_DONE'
