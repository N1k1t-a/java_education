#!/bin/sh
set -e

tomcat_dir="${1:-${CATALINA_HOME:-}}"
if [ -z "$tomcat_dir" ]; then
    echo "Укажите путь к Tomcat: ./run.sh /path/to/apache-tomcat" >&2
    exit 1
fi
tomcat_dir="$(cd "$tomcat_dir" && pwd)"
cd "$(dirname "$0")"
tomcat_base="$tomcat_dir/lab16-base"
app_dir="$tomcat_base/webapps/lab16"

mkdir -p "$tomcat_base/conf" "$tomcat_base/logs" "$tomcat_base/temp" "$tomcat_base/work" \
    "$app_dir/WEB-INF/classes"
cp -R "$tomcat_dir/conf/." "$tomcat_base/conf/"
sed 's/<Server port="[^"]*"/<Server port="-1"/' \
    "$tomcat_dir/conf/server.xml" > "$tomcat_base/conf/server.xml"

javac -encoding UTF-8 -cp "$tomcat_dir/lib/servlet-api.jar" \
    -d "$app_dir/WEB-INF/classes" src/*.java
cp WEB-INF/list.txt "$app_dir/WEB-INF/"
cp list.js "$app_dir/"

CATALINA_HOME="$tomcat_dir" CATALINA_BASE="$tomcat_base" exec "$tomcat_dir/bin/catalina.sh" run
