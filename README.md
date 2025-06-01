# Project Setup and Test Execution Guide

## This guide explains how to set up your local environment and Docker container to run Appium tests for the Android app using Maven.

### Prerequisites
* Java 17+ installed on your machine
* Maven installed locally (for building/testing locally)
* Android SDK with emulator. Device name = emulator-5554
* Appium running
* Allure is installed for report generation


### Local Setup
* Clone or pull the project repo.
* Place the apk file into app folder with name 'latest.apk'.
* Execute command - **mvn clean test** (Build and run tests locally)

### Docker Setup (I have created a repo on Docker cloud which has appium-java-test image.)
* Install Docker and start the Docker server on local machine
* Execute command: docker pull chetandocker18/appium-java-test:latest
* Execute command: docker run --privileged -v "$(pwd):/app" -v "$HOME/.m2:/root/.m2" -w /app -e platform=docker -it appium-java-test mvn clean test

### Important Docker commands
* docker tag appium-java-test chetandocker18/appium-java-test:latest 
* docker push chetandocker18/appium-java-test:latest 
* docker build -t appium-java-test .


# Assignment

## Part 1: Manual Testing
* Manual Test Cases sheet is present at "Manual Test Cases-> Create Wallet_Test Cases.xlsx"

## Part 2: Automation Testing
* Java + Maven 
* Appium for mobile test automation 
* Allure for reporting 
* Listeners and TestNG for test execution management
* app folder has the APK.
* src/resources has Suites and Test Data files.
* src/resources/Suites/RegressionSuite.xml should be used for executing the test cases.

