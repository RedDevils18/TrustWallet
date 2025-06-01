# Use Maven with Java 17 (Eclipse Temurin)
FROM maven:3.9.6-eclipse-temurin-17

ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=$PATH:$ANDROID_HOME/emulator:$ANDROID_HOME/tools:$ANDROID_HOME/tools/bin:$ANDROID_HOME/platform-tools

RUN apt-get update && \
    apt-get install -y wget unzip curl git && \
    mkdir -p $ANDROID_HOME/cmdline-tools

WORKDIR $ANDROID_HOME/cmdline-tools
RUN wget https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -O tools.zip && \
    unzip tools.zip && \
    rm tools.zip && \
    mv cmdline-tools latest && \
    mkdir -p $ANDROID_HOME/cmdline-tools/latest

ENV PATH=$PATH:$ANDROID_HOME/cmdline-tools/latest/bin

RUN yes | sdkmanager --licenses && \
    sdkmanager "platform-tools" "platforms;android-33" "build-tools;33.0.0"

# Install Appium
RUN curl -fsSL https://deb.nodesource.com/setup_18.x | bash - && \
    apt-get install -y nodejs && \
    npm install -g appium

# Copy your project code
WORKDIR /app
COPY . /app

# Default command: start Appium, wait, then run tests
CMD ["mvn", "clean", "test"]
