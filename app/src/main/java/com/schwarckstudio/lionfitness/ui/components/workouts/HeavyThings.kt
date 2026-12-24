package com.schwarckstudio.lionfitness.ui.components.workouts

import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.domain.logic.HeavyThing
import com.schwarckstudio.lionfitness.ui.components.kit.Hairline
import com.schwarckstudio.lionfitness.ui.components.kit.IconCircle
import com.schwarckstudio.lionfitness.ui.components.kit.LionCard
import com.schwarckstudio.lionfitness.ui.theme.LionSpace
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.LionType
import com.schwarckstudio.lionfitness.ui.theme.UiIcons
import com.schwarckstudio.lionfitness.util.localText

/** Esos kilos, comparados con algo que se puede imaginar. Nada si no llegan ni a lo más ligero. */
@Composable
fun HeavyNote(kilos: Double, modifier: Modifier = Modifier) {
    val (thing, count) = HeavyThing.of(kilos) ?: return
    Column(modifier.fillMaxWidth().padding(top = LionSpace.x14), verticalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
        Hairline()
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            IconCircle(thing.icon)
            Column(Modifier.weight(1f)) {
                Text(thing.countText(count), style = LionType.body.copy(fontWeight = FontWeight.SemiBold), color = LionTheme.colors.TextPrimary)
                Text(thing.weightText(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
    }
}

/** Lo mismo en su propia tarjeta. */
@Composable
fun HeavyCard(kilos: Double, modifier: Modifier = Modifier) {
    val (thing, count) = HeavyThing.of(kilos) ?: return
    LionCard(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(LionSpace.x12)) {
            IconCircle(thing.icon, color = LionTheme.colors.InfoText)
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.heavy_lifted, thing.countText(count).replaceFirstChar { it.lowercase() }), style = LionType.title, color = LionTheme.colors.TextPrimary)
                Text(thing.weightText(), style = LionType.secondary, color = LionTheme.colors.TextSecondary)
            }
        }
    }
}

/** «Como 5 autobuses». */
@Composable
fun HeavyThing.countText(count: Int): String = pluralStringResource(this.count, count, count)

/** «Un autobús vacío pesa unos 12.000 kg». */
@Composable
fun HeavyThing.weightText(): String = stringResource(note, kilos.localText(0))

val HeavyThing.icon: ImageVector
    get() = when (this) {
        HeavyThing.Bicycle -> UiIcons.Bicycle
        HeavyThing.Fridge -> UiIcons.Fridge
        HeavyThing.Lion -> UiIcons.Lion
        HeavyThing.Piano -> UiIcons.Piano
        HeavyThing.Car -> UiIcons.Car
        HeavyThing.Helicopter -> UiIcons.Helicopter
        HeavyThing.Elephant -> UiIcons.Elephant
        HeavyThing.Bus -> UiIcons.Bus
        HeavyThing.Whale -> UiIcons.Whale
        HeavyThing.Truck -> UiIcons.Truck
        HeavyThing.Plane -> UiIcons.Plane
        HeavyThing.Tower -> UiIcons.Tower
        // Los demás se dibujan para la app: su ícono es el mismo dibujo
        else -> vehicleIcon
    }

@get:PluralsRes
private val HeavyThing.count: Int
    get() = when (this) {
        HeavyThing.Bicycle -> R.plurals.heavy_bicycles
        HeavyThing.Fridge -> R.plurals.heavy_fridges
        HeavyThing.Lion -> R.plurals.heavy_lions
        HeavyThing.Piano -> R.plurals.heavy_pianos
        HeavyThing.Car -> R.plurals.heavy_cars
        HeavyThing.Helicopter -> R.plurals.heavy_helicopters
        HeavyThing.Elephant -> R.plurals.heavy_elephants
        HeavyThing.Bus -> R.plurals.heavy_buses
        HeavyThing.Whale -> R.plurals.heavy_whales
        HeavyThing.Truck -> R.plurals.heavy_trucks
        HeavyThing.Plane -> R.plurals.heavy_planes
        HeavyThing.Tower -> R.plurals.heavy_towers
        HeavyThing.Motorcycle -> R.plurals.heavy_motorcycles
        HeavyThing.RaceCar -> R.plurals.heavy_race_cars
        HeavyThing.Pickup -> R.plurals.heavy_pickups
        HeavyThing.FireTruck -> R.plurals.heavy_fire_trucks
        HeavyThing.Excavator -> R.plurals.heavy_excavators
        HeavyThing.Airliner -> R.plurals.heavy_airliners
        HeavyThing.Tank -> R.plurals.heavy_tanks
        HeavyThing.Locomotive -> R.plurals.heavy_locomotives
        HeavyThing.Rocket -> R.plurals.heavy_rockets
    }

@get:StringRes
private val HeavyThing.note: Int
    get() = when (this) {
        HeavyThing.Bicycle -> R.string.heavy_bicycle_note
        HeavyThing.Fridge -> R.string.heavy_fridge_note
        HeavyThing.Lion -> R.string.heavy_lion_note
        HeavyThing.Piano -> R.string.heavy_piano_note
        HeavyThing.Car -> R.string.heavy_car_note
        HeavyThing.Helicopter -> R.string.heavy_helicopter_note
        HeavyThing.Elephant -> R.string.heavy_elephant_note
        HeavyThing.Bus -> R.string.heavy_bus_note
        HeavyThing.Whale -> R.string.heavy_whale_note
        HeavyThing.Truck -> R.string.heavy_truck_note
        HeavyThing.Plane -> R.string.heavy_plane_note
        HeavyThing.Tower -> R.string.heavy_tower_note
        HeavyThing.Motorcycle -> R.string.heavy_motorcycle_note
        HeavyThing.RaceCar -> R.string.heavy_race_car_note
        HeavyThing.Pickup -> R.string.heavy_pickup_note
        HeavyThing.FireTruck -> R.string.heavy_fire_truck_note
        HeavyThing.Excavator -> R.string.heavy_excavator_note
        HeavyThing.Airliner -> R.string.heavy_airliner_note
        HeavyThing.Tank -> R.string.heavy_tank_note
        HeavyThing.Locomotive -> R.string.heavy_locomotive_note
        HeavyThing.Rocket -> R.string.heavy_rocket_note
    }

/** Su nombre con el artículo: «un tanque». */
@get:StringRes
private val HeavyThing.one: Int
    get() = when (this) {
        HeavyThing.Bicycle -> R.string.heavy_one_bicycle
        HeavyThing.Fridge -> R.string.heavy_one_fridge
        HeavyThing.Lion -> R.string.heavy_one_lion
        HeavyThing.Motorcycle -> R.string.heavy_one_motorcycle
        HeavyThing.Piano -> R.string.heavy_one_piano
        HeavyThing.RaceCar -> R.string.heavy_one_race_car
        HeavyThing.Car -> R.string.heavy_one_car
        HeavyThing.Pickup -> R.string.heavy_one_pickup
        HeavyThing.Helicopter -> R.string.heavy_one_helicopter
        HeavyThing.Elephant -> R.string.heavy_one_elephant
        HeavyThing.Bus -> R.string.heavy_one_bus
        HeavyThing.FireTruck -> R.string.heavy_one_fire_truck
        HeavyThing.Excavator -> R.string.heavy_one_excavator
        HeavyThing.Whale -> R.string.heavy_one_whale
        HeavyThing.Truck -> R.string.heavy_one_truck
        HeavyThing.Airliner -> R.string.heavy_one_airliner
        HeavyThing.Tank -> R.string.heavy_one_tank
        HeavyThing.Locomotive -> R.string.heavy_one_locomotive
        HeavyThing.Plane -> R.string.heavy_one_plane
        HeavyThing.Rocket -> R.string.heavy_one_rocket
        HeavyThing.Tower -> R.string.heavy_one_tower
    }

/** «Más que un tanque», con lo más pesado que [kilos] ya superan; null si no llegan a nada. */
@Composable
fun moreThan(kilos: Double): Pair<HeavyThing, String>? = HeavyThing.past(kilos)?.let { it to stringResource(R.string.heavy_more, stringResource(it.one)) }
