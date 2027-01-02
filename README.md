# Gaadi

Shows what a car uses and what it costs to drive, in Indian units. It is an Android app and a website.

**[Open the website](https://arpan7125.github.io/gaadi/)** · **[Download the app](https://github.com/Arpan7125/gaadi/releases/latest)**

*Gaadi* (गाड़ी) is the Hindi word for a car.

> Rebuilt in January 2027 with AI help (Claude). My coursework app from February 2026 is the first commit here. It showed sample cars with typed-in figures and the same invented five stars each, and its detail page could not be opened. Gaadi is new code for the same idea, with real figures.

![A car with its use, two saved cars, and the two side by side](docs/screenshot.png)

## What it does

- **Find a car** by year, maker, model and version.
- **See what it uses:** km per litre, or kWh per 100 km for an electric car. Also CO₂, engine, range and more.
- **See what a month costs:** enter your distance and what you pay for petrol, diesel or electricity. Plug-in hybrids get no cost, because that depends on how often you charge.
- **Save cars** and compare two side by side. Saved cars also open without internet.

## The website

![Two cars on a 3D road, each stopped where one litre ran out](docs/website.png)

Pick one or two cars and watch how far each gets on one litre, past the kilometre stones of an Indian road. An electric car gets one unit of electricity instead. Below the road are the cost of a month and every figure side by side.

It uses the same rules and test cases as the app. The distances are the real figures. The 3D cars only show the type of car. Without 3D graphics the page still gives every figure.

```
cd site
npm ci
npm test
npm run dev
```

## Where the figures come from

They come live from [fueleconomy.gov](https://www.fueleconomy.gov/feg/ws/), a free service of the US government. Keep in mind:

- The figures come from US tests. Traffic, fuel and models in India differ, and many cars sold in India are not listed.
- Gaadi changes miles per US gallon to km per litre. It doesn't change the test results.
- Cars that run on hydrogen or only natural gas are listed, but without their use.
- There are no prices, photos or reviews, because this source has none.

## Install it

Every release has an `.apk` file for Android 8 or newer. Download it on the phone and open it. Android asks for permission first, because the app is not from the Play Store. Each release is signed with a new test key, so remove the old version before you install a newer one. That also removes your saved cars.

## Build and test it

Open the folder in Android Studio, or with the Android SDK installed:

```
./gradlew testDebugUnitTest assembleRelease
```

The [GitHub checks](.github/workflows/ci.yml) also install the app on Android 8 and Android 15 emulators. There a test finds, saves and compares cars like a person would, with a stand-in for the car service. One more test uses the real service, and is only skipped while that is down. Those tests use a test build. The file for download is only installed and started.

## How it is built

Kotlin, Jetpack Compose and Retrofit. The website is plain JavaScript with three.js. Neither needs an account or key. Saved cars and prices stay on your phone or in your browser. To look up a car, both send the year, maker, model and version to fueleconomy.gov.
