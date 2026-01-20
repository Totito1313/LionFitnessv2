---
name: WearOS & Biodata
description: Handling health data, sensors, and WearOS integration.
---

# WearOS & Biodata Skill

This skill governs the integration of wearable devices (WearOS) and the management of biological data (Heart Rate, Calories, Biometrics).

## 1. Health Services & Sensors
- **Integration**: Use Android Health Connect or Health Services API for standard data access when possible.
- **Permissions**: Ensure strict permission handling (Runtime permissions) for Body Sensors.

## 2. Data Types
- **BPM (Heart Rate)**:
  - Store as `Int` (Average) or `List<Point>` (Graphing).
  - Context: associate BPM with specific `Routine` or `Exercise` execution.
- **Calories**:
  - Distinguish between *Active Calories* (Burned during workout) and *Resting/Total Calories*.
  - Use METs (Metabolic Equivalent of Task) formulas if hardware data is unavailable.
- **Biometrics**:
  - Weight, Height, Body Fat % live in `UserEntity` or a dedicated `BodyMeasurementEntity`.

## 3. Connection & Sync
- **Phone <-> Watch**:
  - Use the Data Layer API for syncing workout state between Phone and Watch.
  - Ensure "Standalone" capability: The watch app should work if the phone is disconnected, syncing later.

## 4. UI for Wearables
- **Simplicity**: UI elements on WearOS must be large, high contrast, and glanceable.
- **Black Background**: Always use pure black (#000000) background for battery saving on OLED screens.
