#!/bin/sh
#
# Gradle wrapper script for POSIX systems.
#
APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

APP_HOME=`pwd -P`
# Resolve any symlinks
while [ -h "$APP_HOME" ] ; do
    ls=`ls -ld "$APP_HOME"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        APP_HOME="$link"
    else
        APP_HOME=`dirname "$APP_HOME"`"/$link"
    fi
done
APP_HOME=`cd "$APP_HOME" && pwd`

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

exec "$JAVACMD" \
  -classpath "$CLASSPATH" \
  org.gradle.wrapper.GradleWrapperMain \
  "$@"
