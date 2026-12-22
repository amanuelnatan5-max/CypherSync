Option Explicit
Dim sh, fso, root, obs, ps
Set sh = CreateObject("WScript.Shell")
Set fso = CreateObject("Scripting.FileSystemObject")
root = fso.GetParentFolderName(WScript.ScriptFullName)
obs = "C:\Program Files\obs-studio\bin\64bit\obs64.exe"
ps = root & "\CypherSync.ps1"
If Not fso.FileExists(obs) Then
  MsgBox "OBS was not found at:" & vbCrLf & obs, vbCritical, "CypherSync"
  WScript.Quit 1
End If
If Not fso.FileExists(ps) Then
  MsgBox "CypherSync.ps1 is missing beside this launcher.", vbCritical, "CypherSync"
  WScript.Quit 1
End If
sh.Run """" & obs & """", 1, False
WScript.Sleep 4000
sh.Run "powershell.exe -NoProfile -ExecutionPolicy Bypass -File """ & ps & """", 1, False
