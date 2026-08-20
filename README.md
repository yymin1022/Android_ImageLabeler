# Image Labeling

Simple image labeler using Google's [ML Kit Image Label](https://developers.google.com/ml-kit/vision/image-labeling/android).

List each labels from selected image, with confidence value.

## Project Overview

> This diagram is generated with Claude

![project_overview](images/project_overview.png)

## Get Started

1. Clone this repository on your local environment
   ```bash
   yong@ubuntu-server ~/ :$ git clone https://github.com/yymin1022/Android_ImageLabeler.git
   ```
2. Build APK with gradle, and install to your own device
   ```bash
   yong@ubuntu-server ~/ :$ cd Android_ImageLabeler
   yong@ubuntu-server ~/Android_ImageLabeler/ :$ ./gradlew assembleDebug
   yong@ubuntu-server ~/Android_ImageLabeler/ :$ adb install app/build/outputs/apk/app-debug.apk
   ```

## Screenshots

<p align="left">
  <img src="images/readme_screenshot_1.jpg" width="30%">
  <img src="images/readme_screenshot_2.jpg" width="30%">
</p>

## Useful links

- [Official sample project](https://github.com/googlesamples/mlkit/tree/master/android/vision-quickstart)
- [Official guide](https://developers.google.com/ml-kit/vision/image-labeling/android)
