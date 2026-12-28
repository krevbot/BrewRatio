# Brew Ratio

An offline coffee brew-ratio calculator designed for the Mudita Kompakt.

## Version 1
- Chemex (8-cup) starting profile
- Coffee dose to water calculation
- 1:12, 1:14, 1:16 presets and custom ratios
- Estimated beverage output in US fluid ounces
- Adjustable grounds water-retention estimate
- Reverse calculation from desired beverage volume
- 16 oz travel-mug target
- High-contrast, e-ink-friendly interface

## Brewing math
For coffee dose C, ratio R, and retention estimate K grams water per gram coffee:
- Water input (g) = C × R
- Estimated retained water (g) = C × K
- Estimated beverage (g) = max(0, water input − retained water)
- Estimated US fl oz = beverage grams ÷ 29.5735

The default retention is now 1.6 g/g, based on an initial measured Chemex brew (52 g coffee, 729 g water poured, 648 g beverage measured). This is a personal starting estimate, not a universal Chemex constant. Actual output depends on coffee, grind, filter, pouring, and brewer. Continue calibrating it against measured results.

## Build
Open in Android Studio or run:
```bash
gradle testDebugUnitTest assembleDebug
```
Application ID: `com.krevbot.brewratio`
