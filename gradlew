#!/bin/sh

# Gradle start up script for POSIX systems (My English Journey).
#
# NOTE: this repository does not include the binary gradle-wrapper.jar.
# Generate it once with any local Gradle installation:
#     gradle wrapper --gradle-version 8.9
# or open the project in Android Studio and let it create the wrapper,
# then commit the generated gradle/wrapper/gradle-wrapper.jar.

APP_BASE_NAME=$(basename "$0")

# Resolve APP_HOME: directory of this script, following symlinks.
app_path=$0
while [ -h "$app_path" ]; do
    link=$(readlink "$app_path")
    case $link in
      /*) app_path=$link ;;
      *) app_path=$(dirname "$app_path")/$link ;;
    esac
done
APP_HOME=$(cd "$(dirname "$app_path")" >/dev/null 2>&1 && pwd -P)

DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

warn () { echo "$*"; } >&2
die () { echo; echo "$*"; echo; exit 1; } >&2

# OS specific support.
cygwin=false
msys=false
darwin=false
nonstop=false
case "$(uname)" in
  CYGWIN* ) cygwin=true ;;
  Darwin* ) darwin=true ;;
  MSYS* | MINGW* ) msys=true ;;
  NONSTOP* ) nonstop=true ;;
esac

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME"
    fi
else
    JAVACMD=java
    command -v java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH."
fi

# Convert paths for Cygwin/MSYS.
if [ "$cygwin" = "true" ] || [ "$msys" = "true" ] ; then
    APP_HOME=$(cygpath --path --mixed "$APP_HOME")
    CLASSPATH=$(cygpath --path --mixed "$CLASSPATH")
fi

if [ ! -e "$CLASSPATH" ] ; then
    die "ERROR: gradle/wrapper/gradle-wrapper.jar not found.

Generate it once with any local Gradle installation:
    gradle wrapper --gradle-version 8.9
or open the project in Android Studio and let it create the wrapper,
then commit the generated gradle/wrapper/gradle-wrapper.jar."
fi

# Increase the maximum file descriptors if necessary.
if [ "$cygwin" = "false" ] && [ "$darwin" = "false" ] && [ "$nonstop" = "false" ] ; then
    MAX_FD_LIMIT=$(ulimit -H -n) || warn "Could not query maximum file descriptor limit"
    case $MAX_FD in
      max*) MAX_FD=$MAX_FD_LIMIT || warn "Could not set maximum file descriptor limit to $MAX_FD_LIMIT" ;;
    esac
fi

# Collect all arguments for the java command.
set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -classpath "$CLASSPATH" \
        org.gradle.wrapper.GradleWrapperMain \
        "$@"

# Use "xargs" to parse quoted args.
if ! command -v xargs >/dev/null 2>&1 ; then
    die "xargs is not available"
fi

eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
)" '"$@"'

exec "$JAVACMD" "$@"
