#!/bin/sh
set -e

tomcat_dir="${1:-${CATALINA_HOME:-}}"
if [ -z "$tomcat_dir" ]; then
    echo "Укажите путь к Tomcat: ./run.sh /path/to/apache-tomcat" >&2
    exit 1
fi
tomcat_dir="$(cd "$tomcat_dir" && pwd)"
cd "$(dirname "$0")"
app_dir="$tomcat_dir/webapps/lab13"

mkdir -p "$app_dir/WEB-INF/classes"

javac -encoding UTF-8 -cp "$tomcat_dir/lib/servlet-api.jar" \
    -d "$app_dir/WEB-INF/classes" src/*.java
cp ./*.html "$app_dir/"
rsync --ignore-existing WEB-INF/phones.txt "$app_dir/WEB-INF/"

CATALINA_HOME="$tomcat_dir" CATALINA_BASE="$tomcat_dir" exec "$tomcat_dir/bin/catalina.sh" run
