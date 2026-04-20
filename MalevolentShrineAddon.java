name: Build Mod JAR

on:
  push:
    branches: [ "main", "master" ]
  pull_request:
    branches: [ "main", "master" ]
  workflow_dispatch: # Allows manual trigger from GitHub UI

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Set up Java 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.8'

      - name: Grant execute permission to gradlew
        run: chmod +x gradlew
        continue-on-error: true  # gradlew may not exist yet; Gradle wrapper will be generated

      - name: Generate Gradle wrapper (if missing)
        run: |
          if [ ! -f gradlew ]; then
            gradle wrapper --gradle-version 8.8
          fi

      - name: Build with Gradle
        run: ./gradlew build --no-daemon
        env:
          GRADLE_OPTS: "-Xmx3g -Xms512m"

      - name: Upload JAR artifact
        uses: actions/upload-artifact@v4
        with:
          name: malevolent-shrine-addon-jar
          path: build/libs/*.jar
          if-no-files-found: error
          retention-days: 30

      - name: Show build output
        run: ls -lh build/libs/
