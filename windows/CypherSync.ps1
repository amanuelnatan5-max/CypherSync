# CypherSync Windows controller - OBS WebSocket v5 + Android TCP bridge
# Run with Windows PowerShell 5.1. OBS WebSocket must be enabled on localhost:4455.
$ErrorActionPreference = 'Stop'
$phoneIp = Read-Host 'Phone hotspot IP (check Android Wi-Fi hotspot details)'
$obsPassword = Read-Host 'OBS WebSocket password'
$phonePort = 8765
$obsUrl = 'ws://127.0.0.1:4455'
function Send-JsonLine($writer,$obj) { $writer.WriteLine(($obj | ConvertTo-Json -Compress -Depth 8)); $writer.Flush() }
function Receive-WsMessage($ws,$timeoutMs=120) {
  $cts = [System.Threading.CancellationTokenSource]::new($timeoutMs)
  $buffer = New-Object byte[] 65536
  $ms = New-Object System.IO.MemoryStream
  try {
    do {
      $task = $ws.ReceiveAsync([ArraySegment[byte]]::new($buffer),$cts.Token)
      $res = $task.GetAwaiter().GetResult()
      if ($res.MessageType -eq [System.Net.WebSockets.WebSocketMessageType]::Close) { throw 'OBS WebSocket closed.' }
      $ms.Write($buffer,0,$res.Count)
    } while (-not $res.EndOfMessage)
    return [System.Text.Encoding]::UTF8.GetString($ms.ToArray()) | ConvertFrom-Json
  } catch [System.OperationCanceledException] { return $null }
  finally { $cts.Dispose(); $ms.Dispose() }
}
function Send-Ws($ws,$obj) {
  $bytes=[System.Text.Encoding]::UTF8.GetBytes(($obj | ConvertTo-Json -Compress -Depth 8))
  $ws.SendAsync([ArraySegment[byte]]::new($bytes),[System.Net.WebSockets.WebSocketMessageType]::Text,$true,[System.Threading.CancellationToken]::None).GetAwaiter().GetResult()
}
function Obs-Request($ws,$type,$data=@{}) {
  $id=[guid]::NewGuid().ToString()
  Send-Ws $ws @{op=6;d=@{requestType=$type;requestId=$id;requestData=$data}}
}
Write-Host 'Connecting to Android bridge...'
$tcp=[System.Net.Sockets.TcpClient]::new()
$tcp.Connect($phoneIp,$phonePort)
$stream=$tcp.GetStream()
$reader=[System.IO.StreamReader]::new($stream,[System.Text.Encoding]::UTF8)
$writer=[System.IO.StreamWriter]::new($stream,[System.Text.Encoding]::UTF8);$writer.AutoFlush=$true
Write-Host 'Connecting to OBS WebSocket...'
$ws=[System.Net.WebSockets.ClientWebSocket]::new()
$ws.ConnectAsync([Uri]$obsUrl,[System.Threading.CancellationToken]::None).GetAwaiter().GetResult()
$hello=Receive-WsMessage $ws 5000
if(-not $hello -or $hello.op -ne 0){throw 'OBS did not send WebSocket Hello.'}
$auth=$null
if($hello.d.authentication){
  $salt=$hello.d.authentication.salt;$challenge=$hello.d.authentication.challenge
  $sha=[System.Security.Cryptography.SHA256]::Create()
  $secretBytes=[System.Text.Encoding]::UTF8.GetBytes($obsPassword+$salt)
  $secret=[Convert]::ToBase64String($sha.ComputeHash($secretBytes))
  $auth=[Convert]::ToBase64String($sha.ComputeHash([System.Text.Encoding]::UTF8.GetBytes($secret+$challenge)))
}
Send-Ws $ws @{op=1;d=@{rpcVersion=1;authentication=$auth;eventSubscriptions=32}}
$identified=Receive-WsMessage $ws 5000
if(-not $identified -or $identified.op -ne 2){throw 'OBS WebSocket authentication/identify failed. Check password and WebSocket settings.'}
Write-Host 'Connected. Bidirectional sync loop is active. Close this window to stop.'
$obsRecording=$false;$phoneRecording=$null
Obs-Request $ws 'GetRecordStatus'
try {
 while($true){
  if($stream.DataAvailable){
   $line=$reader.ReadLine()
   if($line){
    try{$msg=$line|ConvertFrom-Json}catch{$msg=$null}
    if($msg -and $msg.type -eq 'camera_state' -and ($msg.state -eq 'recording' -or $msg.state -eq 'idle')){
      $phoneRecording=($msg.state -eq 'recording')
      if($phoneRecording -ne $obsRecording){
       if($phoneRecording){Obs-Request $ws 'StartRecord'}else{Obs-Request $ws 'StopRecord'}
       Write-Host ('Phone -> OBS: '+$msg.state)
      }
    }
   }
  }
  $ev=Receive-WsMessage $ws 120
  if($ev -and $ev.op -eq 5 -and $ev.d.eventType -eq 'RecordStateChanged'){
    $new=[bool]$ev.d.eventData.outputActive
    $obsRecording=$new
    if($null -ne $phoneRecording -and $new -ne $phoneRecording){
      $cmd=if($new){'camera_start'}else{'camera_stop'}
      Send-JsonLine $writer @{command=$cmd;origin='windows';operation_id=[guid]::NewGuid().ToString()}
      Write-Host ('OBS -> Phone: '+$cmd)
    }
  }
  elseif($ev -and $ev.op -eq 7 -and $ev.d.requestType -eq 'GetRecordStatus'){
    $obsRecording=[bool]$ev.d.responseData.outputActive
    if($null -ne $phoneRecording -and $obsRecording -ne $phoneRecording){
      Send-JsonLine $writer @{command=$(if($obsRecording){'camera_start'}else{'camera_stop'});origin='windows';operation_id=[guid]::NewGuid().ToString()}
    }
  }
  Start-Sleep -Milliseconds 40
 }
} finally {
 try{$ws.CloseAsync([System.Net.WebSockets.WebSocketCloseStatus]::NormalClosure,'Controller stopped',[System.Threading.CancellationToken]::None).GetAwaiter().GetResult()}catch{}
 try{$tcp.Close()}catch{}
}
