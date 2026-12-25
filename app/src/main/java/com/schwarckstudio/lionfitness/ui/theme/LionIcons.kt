package com.schwarckstudio.lionfitness.ui.theme

import androidx.annotation.DrawableRes
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseFigure
import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseFigure.*

/** Las figuras que se le pueden poner a una rutina o pegar en una historia. Se guardan por su nombre. */
object LionIcons {
    private const val OLD = "ICON_"

    /** Antes se guardaban por un número: cada una sigue siendo la misma postura. */
    private val before: Map<Int, ExerciseFigure> = mapOf(
        1278 to LegPress, 1279 to SplitDb, 1280 to Bridge, 1281 to DeadliftStiff, 1282 to LegExtension, 1283 to DeadliftDb, 1284 to BackExtension, 1286 to CalfRaise, 1287 to SquatSmith, 1288 to HipAbductionMachine, 1291 to
        SquatHackMachine, 1292 to SquatWall, 1294 to Deadlift, 1295 to DeadliftOneDb, 1296 to SplitSmith, 1297 to SquatSissy, 1298 to SplitBb, 1299 to DeadliftTrap, 1300 to PulldownClose, 1301 to RowOneDb, 1302 to RowMachine, 1303 to
        PullUp, 1304 to RowTBar, 1305 to Rower, 1306 to RowCable, 1307 to PullUpAssisted, 1309 to RowSuspended, 1310 to FlyMachine, 1311 to PressFloorBb, 1312 to ReverseFlyCable, 1313 to CrossoverHigh, 1314 to PressInclineDb, 1315 to
        PressFlatBb, 1316 to PressSitMachine, 1317 to PressInclineBb, 1318 to PressFlatDb, 1319 to RussianTwist, 1320 to Jackknife, 1321 to PushUp, 1322 to PushUpClap, 1323 to Boat, 1324 to SitUpDecline, 1325 to HipFlexorKneel, 1326
        to Lunge, 1327 to DipAssisted, 1328 to AbWheel, 1329 to PullUpKnees, 1330 to SidePlankFly, 1331 to RussianTwistFree, 1332 to SidePlank, 1333 to Crunch, 1334 to PlankTouch, 1335 to Plank, 1336 to JumpRope, 1337 to Run, 1338 to
        SquatAir, 1339 to JumpingJack, 1340 to JumpRope, 1341 to BoxJump, 1342 to BurpeeFloor, 1343 to BearCrawl, 1344 to SquatPistol, 1345 to BattleRopes, 1346 to BallSlam, 1347 to MountainClimber, 1348 to StepUp, 1349 to BallSlam,
        1350 to BallChestPass, 1351 to SquatSumo, 1352 to HandstandWall, 1353 to TireFlip, 1354 to RopeClimb, 1355 to RopeClimb, 1356 to SquatSide, 1357 to LateralBand, 1358 to SkinTheCat, 1359 to LegRaiseBench, 1360 to SideLegRaise,
        1361 to SledPush, 1362 to LegRaiseSit, 1363 to QuadStretch, 1364 to PressStandOneDb, 1365 to BridgeOne, 1366 to BirdDog, 1367 to BallChestPassRun, 1368 to BallChestPassWall, 1369 to SupermanSwim, 1370 to PreacherMachine, 1371
        to CurlConcentration, 1372 to CurlInclineDb, 1373 to SkullBb, 1374 to PushdownBar, 1375 to SkullDb, 1376 to DipBench, 1377 to WristCurlDb, 1378 to DipBench, 1379 to CurlDb, 1380 to FrontBothDb, 1381 to PressStandDb, 1382 to
        PressStandBb, 1383 to CubanPress, 1384 to PressSitBb, 1385 to Scaption, 1386 to LateralDb, 1387 to UprightBb, 1388 to BoxingJab, 1389 to PressStandDb, 1390 to ShrugBb, 1391 to FacePull, 1392 to Bike, 1393 to Elliptical, 1394
        to BikeRecumbent, 1395 to PlatePinch, 1396 to PressMachine, 1397 to LegPressSeated, 1398 to PressMachine, 1399 to BackExtension, 1400 to WristCurlBb, 1401 to PressStandNeutral, 1402 to CalfSeatedMachine, 1403 to PressStandDb,
        1404 to DeadliftSumo, 1405 to SquatBb, 1406 to Thruster, 1407 to SquatOverhead, 1408 to FarmerWalk, 1409 to PreacherBb, 1410 to CalfRaiseStep, 1411 to GluteKick, 1412 to SwingKb, 1413 to StepReach, 1414 to Superman, 1415 to
        FrontPlate, 1416 to CurlBb, 1417 to OverExtSitDb, 1418 to Pulldown, 1419 to SquatAir, 1420 to Jerk, 1421 to CalfPress, 1422 to RowBb, 1423 to Jackknife, 1424 to FlyBand, 1425 to LegCurlLying, 1426 to ChinUp, 1427 to
        LegCurlBall, 1428 to HamstringSit, 1429 to LegCurlSeated, 1430 to PullOverBb, 1431 to Stairs, 1432 to Stairs
    )

    val all: List<ExerciseFigure> = before.values.distinct()

    @DrawableRes
    fun getDrawableResId(key: String): Int? = (if (key.startsWith(OLD)) before[key.removePrefix(OLD).toIntOrNull()] else ExerciseFigure.entries.find { it.name == key })?.drawable
}
