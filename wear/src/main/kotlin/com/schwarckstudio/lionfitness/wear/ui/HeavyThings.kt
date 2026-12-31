package com.schwarckstudio.lionfitness.wear.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.wear.R

/** «Como 3 neveras», con las mismas palabras que en el teléfono: se copian de allí al compilar. */
@Composable
internal fun HeavyThing.said(count: Int): String = pluralStringResource(
    when (this) {
        HeavyThing.Bicycle -> R.plurals.heavy_bicycles
        HeavyThing.Fridge -> R.plurals.heavy_fridges
        HeavyThing.Lion -> R.plurals.heavy_lions
        HeavyThing.Motorcycle -> R.plurals.heavy_motorcycles
        HeavyThing.Piano -> R.plurals.heavy_pianos
        HeavyThing.RaceCar -> R.plurals.heavy_race_cars
        HeavyThing.Car -> R.plurals.heavy_cars
        HeavyThing.Pickup -> R.plurals.heavy_pickups
        HeavyThing.Helicopter -> R.plurals.heavy_helicopters
        HeavyThing.Elephant -> R.plurals.heavy_elephants
        HeavyThing.Bus -> R.plurals.heavy_buses
        HeavyThing.FireTruck -> R.plurals.heavy_fire_trucks
        HeavyThing.Excavator -> R.plurals.heavy_excavators
        HeavyThing.Whale -> R.plurals.heavy_whales
        HeavyThing.Truck -> R.plurals.heavy_trucks
        HeavyThing.Airliner -> R.plurals.heavy_airliners
        HeavyThing.Tank -> R.plurals.heavy_tanks
        HeavyThing.Locomotive -> R.plurals.heavy_locomotives
        HeavyThing.Plane -> R.plurals.heavy_planes
        HeavyThing.Rocket -> R.plurals.heavy_rockets
        HeavyThing.Tower -> R.plurals.heavy_towers
    }, count, count
)

internal val HeavyThing.glyph: ImageVector
    get() = when (this) {
        HeavyThing.Bicycle -> UiIcons.Bicycle
        HeavyThing.Fridge -> UiIcons.Fridge
        HeavyThing.Lion -> UiIcons.Paw
        HeavyThing.Motorcycle -> UiIcons.Bicycle
        HeavyThing.Piano -> UiIcons.Piano
        HeavyThing.RaceCar -> UiIcons.Car
        HeavyThing.Car -> UiIcons.Car
        HeavyThing.Pickup -> UiIcons.Car
        HeavyThing.Helicopter -> UiIcons.Helicopter
        HeavyThing.Elephant -> UiIcons.Elephant
        HeavyThing.Bus -> UiIcons.Bus
        HeavyThing.FireTruck -> UiIcons.Truck
        HeavyThing.Whale -> UiIcons.Whale
        HeavyThing.Truck -> UiIcons.Truck
        HeavyThing.Airliner -> UiIcons.Plane
        HeavyThing.Plane -> UiIcons.Plane
        HeavyThing.Tower -> UiIcons.Tower
        else -> UiIcons.Weight
    }
