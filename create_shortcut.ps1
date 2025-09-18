# 创建MakeChat桌面快捷方式的PowerShell脚本

# 获取桌面路径
$desktopPath = [System.Environment]::GetFolderPath("Desktop")
$shortcutPath = Join-Path $desktopPath "MakeChat.lnk"

# JAR文件路径
$jarPath = "D:\idea_java\makechat\target\makechat-1.0-SNAPSHOT-jar-with-dependencies.jar"

# 创建WScript.Shell对象
$shell = New-Object -ComObject WScript.Shell

# 创建快捷方式
$shortcut = $shell.CreateShortcut($shortcutPath)
$shortcut.TargetPath = "javaw"
$shortcut.Arguments = "-jar `"$jarPath`""
$shortcut.WorkingDirectory = "D:\idea_java\makechat"
$shortcut.IconLocation = "D:\idea_java\makechat\src\main\resources\makechat.ico,0"
$shortcut.Description = "MakeChat即时通讯应用"
$shortcut.Save()

Write-Host "桌面快捷方式已创建: $shortcutPath"