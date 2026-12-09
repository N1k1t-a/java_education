#!/bin/sh
set -e

tomcat_dir="${1:-${CATALINA_HOME:-}}"
if [ -z "$tomcat_dir" ]; then
    echo "Укажите путь к Tomcat: ./run.sh /path/to/apache-tomcat" >&2
    exit 1
fi
tomcat_dir="$(cd "$tomcat_dir" && pwd)"
cd "$(dirname "$0")"
app_dir="$tomcat_dir/webapps/lab15"

mkdir -p "$app_dir/WEB-INF/classes"

javac -encoding UTF-8 -cp "$tomcat_dir/lib/servlet-api.jar" \
    -d "$app_dir/WEB-INF/classes" src/*.java
cp WEB-INF/*.html "$app_dir/WEB-INF/"
if [ -f WEB-INF/users.txt ]; then
    cp WEB-INF/users.txt "$app_dir/WEB-INF/users.txt"
elif [ ! -f "$app_dir/WEB-INF/users.txt" ]; then
    : > "$app_dir/WEB-INF/users.txt"
fi
if [ ! -s "$app_dir/WEB-INF/users.txt" ]; then
    echo "Для входа добавьте в WEB-INF/users.txt строку вида «логин пароль» и перезапустите приложение."
fi
cp style.css style-alt.css "$app_dir/"

CATALINA_HOME="$tomcat_dir" CATALINA_BASE="$tomcat_dir" exec "$tomcat_dir/bin/catalina.sh" run
