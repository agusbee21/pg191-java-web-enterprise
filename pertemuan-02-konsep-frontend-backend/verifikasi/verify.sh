#!/usr/bin/env bash
set -u

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LOG="$DIR"
ROOT="$(cd "$DIR/.." && pwd)"

mkdir -p "$LOG"

{
  echo "\$ java -version"
  java -version 2>&1
  echo
  echo "\$ javac -version"
  javac -version 2>&1
  echo
  echo "\$ echo \$JAVA_HOME"
  echo "${JAVA_HOME:-}"
} > "$LOG/01-jdk.txt"

{
  echo "\$ mvn -v"
  mvn -v 2>&1
} > "$LOG/02-maven.txt"

{
  echo "\$ mysql --version"
  mysql --version 2>&1
  echo
  echo "\$ brew services list | grep -i mysql"
  brew services list 2>/dev/null | grep -i mysql
} > "$LOG/03-mysql.txt"

{
  echo "Aplikasi terpasang:"
  ls -d "/Applications/DBeaver.app" 2>/dev/null
  echo
  echo "Versi:"
  /usr/libexec/PlistBuddy -c "Print CFBundleShortVersionString" \
    "/Applications/DBeaver.app/Contents/Info.plist" 2>/dev/null
  echo
  echo "\$ which dbeaver"
  which dbeaver
} > "$LOG/04-dbeaver.txt"

{
  echo "IDE terpasang:"
  ls -d "/Applications/IntelliJ IDEA CE.app" 2>/dev/null
  echo
  echo "Versi:"
  /usr/libexec/PlistBuddy -c "Print CFBundleShortVersionString" \
    "/Applications/IntelliJ IDEA CE.app/Contents/Info.plist" 2>/dev/null
} > "$LOG/05-ide.txt"

{
  echo "Aplikasi terpasang:"
  ls -d "/Applications/Postman.app" 2>/dev/null
  echo
  echo "Versi:"
  /usr/libexec/PlistBuddy -c "Print CFBundleShortVersionString" \
    "/Applications/Postman.app/Contents/Info.plist" 2>/dev/null
} > "$LOG/06-postman.txt"

{
  echo "\$ git --version"
  git --version 2>&1
} > "$LOG/07-git.txt"

{
  echo "Database SQLite: db/sample.db"
  echo "\$ sqlite3 db/sample.db 'SELECT * FROM produk;'"
  echo
  sqlite3 -header -column "$ROOT/db/sample.db" "SELECT * FROM produk;" 2>&1
} > "$LOG/08-database.txt"

echo "Log verifikasi tersimpan di: $LOG"
