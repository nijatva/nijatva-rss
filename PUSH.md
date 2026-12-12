# nijatva-rss

Generated from the template, then filled in: reads an RSS or Atom feed when you press Load, and lists the items.

## The decision that shaped it
The network is used only when the user presses Load — never on a timer, never in the background.
That is what on-demand means in this suite's policy, and it is why this app declares INTERNET.

## Policy
Checked against the suite policy before packaging: `--class media-online`, **0 problems**.
Static checks: every `R.string` reference defined, braces balanced, manifest valid.

## Push
```powershell
$ErrorActionPreference = "Continue"
$zip = "$HOME\Downloads\nijatva-rss.zip"
if (Test-Path "$HOME\Downloads\rss") { Remove-Item "$HOME\Downloads\rss" -Recurse -Force }
Expand-Archive $zip "$HOME\Downloads\rss" -Force
if (-not (Test-Path "$HOME\nrss\.git")) { cd $HOME; git clone https://github.com/nijatva/nijatva-rss.git nrss }
cd $HOME\nrss; git pull --rebase 2>&1 | Out-Null
Copy-Item "$HOME\Downloads\rss\rss\*" "$HOME\nrss\" -Recurse -Force
git status --short
git add -A; git commit -m "rss: reads an RSS or Atom feed when you press Load"; git push
Write-Host "rss pushed" -ForegroundColor Green
```

## Not built, and why
See the notes at the end of the app's own README. The short version: each of these is a working
first version of one screen, not a finished app.
