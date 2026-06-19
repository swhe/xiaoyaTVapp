#!/bin/sh
# Gradle wrapper start script
# Open this project in Android Studio to auto-download the wrapper jar.
# Or download it manually: https://services.gradle.org/distributions/

APP_HOME=$(cd "$(dirname "$0")" && pwd)
exec java -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
