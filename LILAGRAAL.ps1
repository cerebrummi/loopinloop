$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$graal = 'C:\Program Files\Java\graalvm-jdk-25.0.5.1+4.1'
if (-not $env:JAVA_HOME) { throw 'JAVA_HOME is not set' }
$jdk = $env:JAVA_HOME
$root = Join-Path $PSScriptRoot ('messungen\LilaGraalLabor-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $root -Force | Out-Null
Set-Content (Join-Path $root 'Status.txt') 'RUNNING'
function Invoke-Java($exe, [string[]]$arguments, $log) {
    $old = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & $exe @arguments 2>&1 | ForEach-Object { "$_" } | Tee-Object -FilePath $log
        $rc = $LASTEXITCODE
    } finally { $ErrorActionPreference = $old }
    if ($rc -ne 0) { throw "Java failed: $rc ($log)" }
}
try {
    $build = Join-Path $root 'classes'
    New-Item -ItemType Directory -Path $build | Out-Null
    $compiler = Join-Path $graal 'bin\javac.exe'
    Invoke-Java $compiler @('--release','25','-d',$build,'src\LilaDecimal.java','src\LilaLazy.java','src\LilaNumberLabor.java','src\LilaLayoutLabor.java') (Join-Path $root 'compile.log')
    $variants = @(
        @{ Name='HotSpot26'; Java=(Join-Path $jdk 'bin\java.exe'); Flags=@('-XX:-UseJVMCICompiler') },
        @{ Name='Graal25'; Java=(Join-Path $graal 'bin\java.exe'); Flags=@('-XX:+UseJVMCICompiler') },
        @{ Name='C2-25'; Java=(Join-Path $graal 'bin\java.exe'); Flags=@('-XX:-UseJVMCICompiler') }
    )
    foreach ($v in $variants) {
        # The stock JDK may not expose JVMCI; leave its default compiler unchanged.
        if ($v.Name -eq 'HotSpot26') { $v.Flags=@() }
        $log=Join-Path $root ($v.Name+'-flags.log')
        Invoke-Java $v.Java ($v.Flags+@('-XX:+PrintFlagsFinal','-version')) $log
        if ($v.Name -ne 'HotSpot26') {
            $expected=if($v.Name -eq 'Graal25'){'true'}else{'false'}
            if (-not (Select-String -Path $log -Pattern ("UseJVMCICompiler\s*=\s*"+$expected+"\b"))) { throw "Compiler flag mismatch: $($v.Name)" }
        }
    }
    foreach ($lab in @('LilaNumberLabor','LilaLayoutLabor')) {
        for ($fork=1;$fork -le 3;$fork++) {
            for ($k=0;$k -lt 3;$k++) {
                $v=$variants[($k+$fork-1)%3]
                $dest=Join-Path $root ("$lab-$($v.Name)-$fork")
                New-Item -ItemType Directory -Path $dest | Out-Null
                Push-Location $dest
                try {
                    Invoke-Java $v.Java ($v.Flags+@('-Xmx2g','-cp',$build,$lab,"$fork")) (Join-Path $dest 'console.log')
                    $runs=@(Get-ChildItem -Path 'messungen' -Directory)
                    if ($runs.Count -ne 1) { throw 'Expected exactly one result directory' }
                    if ((Get-Content (Join-Path $runs[0].FullName 'Status.txt') -Raw).Trim() -ne 'PASS') { throw 'Laboratory did not pass' }
                    Move-Item (Join-Path $runs[0].FullName '*') $dest
                    Remove-Item 'messungen' -Recurse
                } finally { Pop-Location }
            }
        }
    }
    Set-Content (Join-Path $root 'Status.txt') 'PASS'
    Write-Host "PASS all 18 JVM runs: $root"
} catch {
    Set-Content (Join-Path $root 'Status.txt') "FAIL: $_"
    throw
} finally {
    if (Test-Path (Join-Path $root 'classes')) { Remove-Item (Join-Path $root 'classes') -Recurse -Force }
}
