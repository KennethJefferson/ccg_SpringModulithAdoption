#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper startup script
# ----------------------------------------------------------------------------

set -e

# Resolve links - $0 may be a link
PRG="$0"
while [ -h "$PRG" ]; do
    ls=$(ls -ld "$PRG")
    link=$(expr "$ls" : '.*-> \(.*\)$')
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=$(dirname "$PRG")/"$link"
    fi
done
PRGDIR=$(dirname "$PRG")
BASEDIR=$(cd "$PRGDIR" && pwd)

MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-$BASEDIR}"

MAVEN_OPTS="${MAVEN_OPTS:-}"
MAVEN_DEBUG_OPTS=""

if [ -n "$MVNW_VERBOSE" ]; then
    echo "MAVEN_PROJECTBASEDIR=$MAVEN_PROJECTBASEDIR"
fi

# Download maven-wrapper.jar if not present
wrapperJarPath="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"
wrapperUrl="https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar"

if [ ! -f "$wrapperJarPath" ]; then
    mkdir -p "$(dirname "$wrapperJarPath")"
    if command -v wget > /dev/null; then
        wget -O "$wrapperJarPath" "$wrapperUrl"
    elif command -v curl > /dev/null; then
        curl -o "$wrapperJarPath" "$wrapperUrl"
    else
        echo "Error: Neither wget nor curl found. Cannot download maven-wrapper.jar"
        exit 1
    fi
fi

# Use maven-wrapper.jar to download and run Maven
exec java \
    $MAVEN_OPTS \
    $MAVEN_DEBUG_OPTS \
    -jar "$wrapperJarPath" \
    "$@"
