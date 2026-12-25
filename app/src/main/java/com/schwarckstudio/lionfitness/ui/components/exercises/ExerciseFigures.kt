package com.schwarckstudio.lionfitness.ui.components.exercises

import com.schwarckstudio.lionfitness.ui.components.exercises.ExerciseFigure.*
import java.io.DataInputStream
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/** Con qué se hace. El orden importa: «en polea con barra en V» es polea. */
private enum class Gear(words: String) {
    Smith("multipower|smith"), Cable("poleas?|cables?|pulley|crossover|cross over"), Band("bandas?|bands?"), Kettlebell("kettlebells?|pesas? rusas?"), Dumbbell("mancuernas?|dumbbells?|farmer"), Machine("maquina|machine|lever(?! row)|leverage|sled"),
    Landmine("landmine|en esquina"), Barbell("barra(?! (vertical|fija|recta))|barbell|ez bar|olympic|bar curl"), Med("balon|medicine ball|medicinal"), Plate("lastre|con (mucho )?peso|discos?|weighted|plates?"), None("(?!)");

    val regex = Regex("\\b($words)\\b")
}

/** Un nombre, leído: con qué, cómo está puesto y con cuántas manos. En español y en inglés. */
private class Said(val text: String) {
    fun has(words: String) = Regex(words).containsMatchIn(text)
    val gear: Gear = Gear.entries.firstOrNull { it.regex.containsMatchIn(text) } ?: Gear.None
    val isOne = has("\\ba una mano|\\bun brazo|one arm|single arm|one hand|one arm")
    val isOneLeg = has("a una pierna|one leg|single leg|one legged|una pierna")
    val isSeated = has("sentad|seated")
    val isLying = has("acostad|tumbad|lying|supine|boca (arriba|abajo)|\\bprone")
    val isKneeling = has("de rodillas|arrodillad|kneeling|on knees|\\(knees\\)")
    val isStanding = has("de pie|standing")
    val isFloor = has("suelo|floor")
    val onBall = has("pelota|fitball|(exercise|stability|swiss|gym) ball|physioball")
    val onBosu = has("bosu")
    val onInclineBench = has("(banco|bench) inclinad|incline|inclinad|apoyad[oa] en banco|supported")
    val isDecline = has("declin")
    val isHanging = has("suspension|suspended|correas|anillas|\\brings?\\b|straps|trx")

    /** La que toca según el material, y [other] con cualquier otro. */
    fun by(
        other: ExerciseFigure, bb: ExerciseFigure = other, db: ExerciseFigure = other, kb: ExerciseFigure = db, cable: ExerciseFigure = other, band: ExerciseFigure = cable, smith: ExerciseFigure = bb, machine: ExerciseFigure = other, plate: ExerciseFigure = other,
        none: ExerciseFigure = other
    ) = when (gear) {
        Gear.Barbell -> bb
        Gear.Dumbbell -> db
        Gear.Kettlebell -> kb
        Gear.Cable -> cable
        Gear.Band -> band
        Gear.Smith -> smith
        Gear.Machine -> machine
        Gear.Plate, Gear.Med -> plate
        Gear.Landmine -> other
        Gear.None -> none
    }
}

private class Move(words: String, val figure: Said.() -> ExerciseFigure?) { val regex = Regex(words) }
private fun move(words: String, figure: Said.() -> ExerciseFigure?) = Move(words, figure)
private fun move(words: String, figure: ExerciseFigure) = Move(words) { figure }

/** Qué se busca en el nombre y qué figura lo enseña. Manda el primero que encaja: lo raro va antes que lo corriente. */
private val moves: List<Move> = listOf(
    // ── Lo que junta dos ejercicios o tiene nombre propio
    move("sprint lunge", SplitSmith), move("(zancada|lunge).*curl|curl.*(lunge|zancada)", LungeCurlDb), move("lunge pass through", LungeKb), move("rocking leg calf|gemelos con balanceo", CalfRaiseBb), move("cable squatting curl", CurlCableSquat), move("half knee bend", SquatBb),
    move("air bike|bicicleta de aire", Bike), move("wind sprints|rodillas alternas|band bicycle", Bicycle), move("reverse dip|fondos inversos", DipBench), move("jack burpee|burpees?", BurpeeFloor), move("wall sit|march sit", SquatWall), move("arms overhead full sit", SitUpArms), move("alternate leg raise.*|sitted", LegRaiseSit),
    move("planche push|plancha completa con piernas|flexiones en plancha completa|straddle planche|lean planche|plancha inclinada al frente", Planche), move("frog planche|plancha de rana", PlankFrog), move("^flag$|bandera", SidePlank), move("shoulder tap$", PlankTouch), move("power point", PlankTouch), move("butt ups?", PlankPike),
    move("landmine lateral", LateralDb), move("pull ?down.*(brazos rectos|cuerda)|straight arm pull ?down|pushdown straight arm|incline pushdown", ({ if (onInclineBench) PulldownStraightIncline else PulldownStraight })), move("cross over lateral pulldown", Pulldown), move("rocky pull", PullUp), move("standing pulldown with rope", CurlCablePulldown),
    move("pendlay", RowBbHang), move("cable rope crossover seated|remo sentado cruzado", RowCable), move("cara del pecho|rope elevated seated|high cable row", RowCableHigh), move("standing twist row|barra en v con giro", RowCableStand), move("high pulley row|polea alta$", ({ if (has("remo|row")) RowCableKneel else null })),
    move("upright.*row", ({ by(UprightBb, db = if (isOne) UprightOneDb else UprightDb, cable = UprightCable, smith = UprightSmith) })), move("towel row", RowTowel), move("reverse (dumbbell )?(fl(y|yes|ies|yes))|reverse pec|pull apart|^aperturas con banda", ({ if (has("pec")) ReverseFlyMachine else if (has("apart|con banda")) ReverseFlyBand else if (has("reverse dumbbell")) ReverseFlyDb else null })),
    move("waiter biceps|camarero", CurlBothDb), move("predicador|preacher|\\bscott\\b", ({ if (has("press")) null else if (onBall) PreacherBall else by(PreacherBb, db = PreacherDb, cable = PreacherCable, machine = PreacherMachine, none = if (isOne) PreacherDb else PreacherBb) })), move("over (an )?incline bench|sobre banco inclinado", ({ if (has("curl")) CurlSpiderDb else null })),
    move("bicep curl.*exercise ball|curl.*en pelota con una pierna", CurlBallDb), move("glute kickback|patada de gluteo", ({ if (gear == Gear.Cable) GluteKickCable else GluteKick })), move("chest supported|con apoyo$", ({ if (!has("remo|row")) null else if (has("en t\\b|t bar")) RowTBar else if (gear == Gear.Barbell) RowInclineBb else RowInclineDb })),
    move("prone hamstring", LegCurlLying), move("lying femoral", LegCurlLyingDb), move("leg wide press", LegPress), move("jack jump|scissor jump", JumpingJack), move("sledge", BallSlam), move("cross trainer", Elliptical), move("rollerout|body saw", ({ if (isHanging) FalloutSuspended else if (isStanding) AbWheelStand else if (gear == Gear.Barbell) RolloutBb else AbWheel })),
    move("cocoons|otis", ({ if (has("otis")) SitUpWeight else Crunch })), move("gironda|side to side chin", PullUp), move("gorilla", PullUpKnees), move("rear drive", PushdownBack), move("one arm cable lateral", LateralCable), move("inner chest press", FlyMachine), move("copenhag|plancha de aductores", SidePlankLeg),
    move("jerk", ({ if (has("squat")) PressPushBb else null })), move("seated rope rear|cara sentado", FacePull), move("floor stretch", SideStretchFloor), move("jump step rear lunge", SquatJumpBb), move("scapula push", PushUp), move("lower arms", PushUpElbows), move("toe tap|toques?.*talon|heel touch|oblicuo alternando", HeelTouch),
    move("turc[oa]|turkish|get ups?\\b", TurkishGetUp), move("molino|windmill", WindmillKb), move("bent press", BentPressKb),
    move("levantamiento de muerto y press|clean and jerk|clean and press|cargada y (envion|press)|dos tiempos") { if (gear == Gear.Kettlebell) JerkKb else Jerk },
    move("thruster") { by(Thruster, kb = ThrusterKb, db = ThrusterKb) },
    move("tiron alto|high pull\\b") { by(HangClean, kb = HighPullKb, db = HighPullKb) }, move("tiron de arrancada|snatch pull", HangClean),
    move("arrancada|arranque|\\bsnatch") { by(Snatch, db = SnatchOneDb, kb = SnatchKb) },
    move("cargada colgante|hang clean") { by(HangClean, kb = CleanOneKb, db = CleanDb) },
    move("(?<!agarre de )cargad[ao]s?\\b|\\bcleans?\\b(?! grip)") { by(CleanBb, db = CleanDb, kb = if (isOne || has("alternando|alternating|boca abajo|bottoms")) CleanOneKb else CleanKb, smith = SquatSmith) },
    move("envion|\\bjerk") { by(Jerk, kb = JerkKb, db = JerkKb) },
    move("balanceo de lado|pirate|step with swing", SwingSide), move("balanceo de pierna|leg swing", LegSwing), move("^balanceo$|swing 360", MuscleUpSide), move("(?<!leg |kipping )\\bswings?\\b|balanceo", SwingKb),
    move("curl con sentadilla o zancada|step up.*(bicep )?curl", CurlOneLegDb), move("(zancada|lunge).*curl|curl.*(lunge|zancada)", LungeCurlDb), move("(zancada|lunge).*tricep", LungeTricepsDb), move("sentadilla con curl|curl squat|squat.*curl(?!ing)", SquatCurlDb),
    move("(sentadilla|squat|squatting).*(remo|row)\\b") { by(SquatRowTowel, cable = SquatRowCable, band = SquatRowBand) },
    move("curl y press|curl (and|to).*press", CurlPressDb), move("abdominales con press|press sit ?up", SitUpPressBb), move("pullover con press|pullover to press", PullOverBb),
    move("frontal con pullover|front raise and pullover", PullOverBb), move("flexion y carrera|push to run", BurpeeFloor), move("flexion y remo|push and pull", PushUp),

    // ── Movilidad
    move("(?<!al )cuello|neck.*stretch|neck side") { if (has("empuj|push")) NeckPush else NeckSide }, 
    move("front of shoulder stretch|pecho y hombro$", ({ if (has("rodillo")) null else ChestOpen })), move("hombro cruzado|estiramiento de deltoides|cross.?body shoulder|shoulder stretch|rear deltoid stretch|across the chest", ShoulderCross), move("circulos con los brazos|arm circles", ArmCircles), move("giro de antebrazo$|wrist circles", WristCircles),
    move("paso de banda|pass through|pass over|dislocat", PassOver), move("(estira|stretch).*(antebrazo|muneca)|(wrist|forearm).*stretch", WristStretch), move("circulos de tobillo|ankle circles|tibial|peroneo|peroneal", AnkleCircles), move("circulos de rodilla|circles knee", KneeCircles),
    move("estiramiento de triceps|triceps stretch") { if (onBall) TricepsStretchBall else TricepsStretch },
    move("espalda y pecho|back pec", ChestBack), move("(estira|stretch).*pecho|(chest|pec|pectoralis).*stretch") { if (has("con ayuda|assisted")) ChestBallAssist else if (onBall) ChestBall else if (has("puerta|doorway|door")) ChestDoor else if (has("tras la cabeza|behind head")) ChestHands else ChestOpen },
    move("roller.*lat", RollerLat), move("(estira|stretch).*dorsal|\\blat stretch|one arm against wall") { if (has("de lado|lying side|side lying")) LatBallSide else if (onBall) LatBall else if (has("pared|wall")) LatWall else LatKneel },
    move("rodillo.*(dorsal(es)?$)|roller side lat", RollerLat), move("rodillo.*cadera|roller hip", RollerHip), move("rodillo.*(pecho|hombro)|roller.*shoulder", RollerShoulder), move("rodillo en la espalda|roller back|foam roll", RollerBack),
    move("espalda baja en pelota|lower back stretch \\(?pyramid|lower back stretch pyramid|ball lower back", LatBall), move("espalda alta|upper back stretch", BackRound), move("espalda baja sentado|seated lower back", BackRoundSit), move("estiramiento de columna|spine stretch", SpineStretchSit),
    move("postura del nino|child", ChildPose), move("gato|cat (cow|stretch)", CatCow), move("abdomen boca abajo|cobra|perro boca arriba|upward facing dog|abdominal stretch", Cobra), move("perro boca abajo|downward", DownDog), move("esfinge|sphinx", Sphinx),
    move("espalda a cuatro patas|thread the needle|quadruped.*rotation", ThreadNeedle), move("giro de (espalda tumbado|cadera acostado|columna$)|spine twist|lying twist|lying spinal", SpineTwistLying), move("giro de cadera sentado|seated (spinal|hip|glute) twist|90 90", SpineTwistSit),
    move("mariposa|butterfly", Butterfly), move("piernas abiertas sentado|wide angle", WideAngle), move("rana balance|rocking frog|frog stretch", Frog), move("aductores con ayuda|assisted.*adductor", AdductorAssist), move("aductores a un lado|side lunge stretch|adductor stretch|patinador estir", SquatSide),
    move("all fours", QuadKneel), move("world s greatest lunge|zancada con giro", LungeTwist), move("mejor estiramiento|greatest stretch", ({ if (has("world s")) LungeTwist else WorldGreatest })), move("corredor|runners? stretch", RunnersStretch), move("(estira|stretch).*(piriforme|gluteo)|(piriformis|glutes?|gluteus).*stretch|figure four|figure 4") { if (has("ayuda|assisted")) GluteAssist else if (isSeated) GluteSit else GluteFigure },
    move("flexor.*cadera|hip flexor") { if (onBall) HipFlexorBall else HipFlexorKneel }, move("recto femoral|rectus femoris", QuadProne), move("(estira|stretch).*cuadriceps|quads?(riceps)?( hip)? stretch") { if (has("cuatro patas")) QuadKneel else if (has("de lado|lying|side")) QuadSide else if (has("ayuda|assisted")) QuadProne else QuadStretch },
    move("(estira|stretch).*(isquios|corva)|hamstring.*stretch|big toe pose") { if (has("cuerda|rope|big toe")) HamstringStrap else if (has("correa|strap")) HamstringStandStrap else if (has("pierna arriba|leg up")) HamstringUp else if (onBall) HamstringSitBall else if (has("ayuda|assisted")) HamstringAssist else HamstringSit },
    move("(estira|stretch).*gemelo|cal(f|ves).*stretch") { if (has("pared|wall")) CalfWall else if (has("cuerda|rope|strap") || isSeated) CalfStrapSit else if (has("ayuda|assisted")) HamstringAssist else CalfStepStretch },
    move("\\bcostado en el suelo|seated side stretch|side stretch.*floor", SideStretchFloor), move("lateral de pie|standing lateral stretch|estiramiento de costado|overhead side stretch|side stretch", SideStretch), move("estiramiento en cruz|iron cross stretch", CrossLying), move("pierna en silla|chair leg", ChairStretch),
    move("puntas de lado a lado|side to side toe", ToeTouchSide), move("(tocar|toe touch).*circul|circular toe", ToeTouchCircle), move("cangrejo|crab", CrabToe), move("tocar las (dos )?puntas|(basic|two) toe touch|toe touch$", ToeTouch), move("arquero de pie|standing archer", SideArcher),
    move("bascula de cadera de pie|standing pelvic", PelvicTiltStand), move("bascula de cadera a puente|pelvic tilt into", Bridge), move("bascula|pelvic tilt", PelvicTilt), move("^rodillas al pecho$|lower back curl|curl de espalda baja|hug knees|knees? to chest stretch|knee hug", KneesChest),

    // ── Aeróbico y saltos
    move("bicicleta de brazos|hands? bike|arm ergometer", BikeHand), move("bicicleta reclinada|recumbent", BikeRecumbent), move("bicicleta.*ritmo|stationary bike run|stationary bike sprint", BikeFast), move("bicicleta (estatica|de aire|fija)|bicycling|(fan|stationary|assault|spin) bike|^cycling|spinning", Bike),
    move("eliptica|elliptical", Elliptical), move("escaladora|stairmaster|stair (climb|machine|mill)|stepmill", Stairs), move("remo de esqui|ski erg", SkiErg), move("remo ergometro|rowing (machine|stationary)|^rowing|ergometro", Rower), move("paso de esqui|ski step|esqui de fondo", SkiStep),
    move("cinta inclinada|incline treadmill", WalkIncline), move("(caminar|camina|walk).*(cinta|treadmill)|treadmill walk", WalkTreadmill), move("(correr|run).*(cinta|treadmill|equipment)|treadmill run|^treadmill", RunTreadmill), move("manos en ruedas|wheel run", MountainClimber),
    move("rodillas arriba contra|high knee.*wall", HighKneesWall), move("rodillas altas|high knees|skipping", HighKnees), move("esprint|sprint", Sprint), move("caminata del oso|bear crawl", BearCrawl), move("caminata lateral|paso lateral con banda|monster walk|lateral band walk", MonsterWalk),
    move("peso arriba|overhead (carry|walk)|waiter", OverheadCarry), move("granjero|farmer") { if (gear == Gear.Kettlebell) FarmerWalkKb else FarmerWalk }, move("paseo con una|suitcase", SuitcaseCarry), move("pinza con discos|plate pinch", PlatePinch),
    move("patinador|skater|patinaje|skating", SkaterHop), move("\\bcorrer\\b|\\brunning|(?<!push up )\\brun$|carrera de paso|short stride|^jogging|trote", Run), move("pies rapidos|quick feet", QuickFeet), move("^caminata$|^walking$|^walk$|outdoor walk|^caminar", Walk),
    move("saltar la cuerda|jump rope|rope jump|skipping rope|jumping rope", JumpRope), move("saltos? (en|de) estrella|star jump", StarJump), move("abriendo y cerrando|astride", JumpAstride), move("de tijera$|jumping jacks?$", JumpingJack), move("burpee|burpees", BurpeeFloor),
    move("salto al cajon|box jumps?$|cajon con salto", BoxJump), move("saltos? a una pierna|one leg stabil|single leg hop", HopOne), move("salto adelante|forward jump|long jump|broad jump", JumpForward), move("salto atras|backward jump", JumpBack),
    move("cuerdas de batalla|battl", BattleRopes), move("subir la cuerda|trepar|rope climb", RopeClimb), move("rueda$|tire flip", TireFlip), move("trineo|sled (push|drag)|prowler", SledPush), move("golpe al suelo|golpe.*balon|ball slam|overhead slam|\\bslam", BallSlam),
    move("lanzamiento|overhead throw|throw$", ({ if (has("pecho acostado|supine chest")) BallChestPassLying else BallThrowUp })), move("pase de pecho|pases de pecho|chest (pass|push)") { if (isLying) BallChestPassLying else if (has("carrera|run")) BallChestPassRun else if (has("apoyos|3 point")) BallChestPassDown else if (has("seguidos|multiple")) BallChestPassWall else BallChestPass },
    move("abrazo a la pelota|ball hug", BallHug), move("gancho|\\bhook", BoxingHook), move("boxeo|shadow box|boxing", BoxingJab), move("patada al frente|kick out sit", KickOut), move("equilibrio|balance board", BalanceBoard), move("adelante y atras|back and forth", StepBackForth), move("paso atras con brazos|posterior step", StepReach),

    // ── Habilidades
    move("front lever", FrontLever), move("plancha dorsal|back lever", BackLever), move("vuelta en anillas|skin the cat", SkinTheCat), move("ascensor|elevator|muscle ?ups?") { if (has("vertical|impulso|kipping|ascensor|elevator")) MuscleUpSide else MuscleUp }, move("\\bl sit|escuadra", LSit), move("v sit en|v sit on floor", VSitFloor),
    move("stalder|haciendo el pino|flexiones en pino|handstand push", HandstandPush), move("\\bpino\\b|handstand", HandstandWall), move("maltesa|maltese|planche|planc?ha completa en el aire|limpiaparabrisas en flexion|isometric wipers", Planche), move("colgarse|dead hang|hang from", DeadHang),

    // ── Abdomen
    move("rueda abdominal|abdominal rollout|ab roll|ab wheel|wheel rollo|roll ?outs?\\b|fallout|caida al frente") { if (isHanging) FalloutSuspended else if (isStanding) AbWheelStand else if (gear == Gear.Barbell) RolloutBb else if (onBall) RolloutBall else AbWheel },
    move("pike.*ball|pica en pelota|ball pike", PikeBall), move("(rodillas al pecho|piernas) en pelota|(pull in|knee tuck|tuck|knee to chest).*ball|ball.*(pull in|knee tuck)|jackknife.*ball", KneeTuckBall), move("rodillas al pecho en banco|leg pull in|(flat bench|seated).*(leg pull|knee)", KneeTuckBench),
    move("gusano|inchworm", InchwormWalk), move("bicho muerto|dead ?bug", DeadBug), move("aleteo|flutter", FlutterKick), move("nadador|swimmer", SupermanSwim), move("^barca|\\bboat\\b|hollow", Boat),
    move("elevacion de brazos y piernas|bird ?dog|perro de muestra", BirdDog), move("superman", Superman), move("alterna de brazos sobre pelota|alternating arm ups", BackExtensionBallArms),
    move("lateral de cadera en paralelas|side hip \\(?on parallel|side hip on parallel", CaptainRaise), move("(paralelas|captain|parallel bars?).*(raise|elevac)|elevacion.*(paralelas|silla romana)|captain|vertical.*(leg|knee) raise") { if (has("recta|straight")) CaptainLeg else CaptainRaise },
    move("(elevacion|rectas).* a la barra|toes to bar|hanging pike|straight leg hip raise$|cadera con piernas rectas colgado", ToesToBar), move("colgado.*giro|hanging.*(oblique|twist)", HangingTwist),
    move("hanging.*(knee|bent)|rodillas (colgado|en correas)|colgado con ayuda|assisted hanging|cadera colgado|^hanging leg hip|slingers.*bent", PullUpKnees), move("colgado|hanging|slingers|piernas rectas en correas", PullUpL),
    move("bicicleta|bicycle|air bike", Bicycle), move("escaladores|mountain climb", MountainClimber), move("leg raise crunch|elevacion de piernas en maquina", CrunchMachine),
    move("(crunch|abdominales).*(polea|cable)|(cable|pulley).*crunch") { if (has("inverso|reverse")) ReverseCrunchCable else if (has("bosu|oblicuo|side")) CrunchSideCable else if (isStanding) CrunchCableStand else if (isSeated) CrunchCableSit else CrunchCableKneel },
    move("(crunch|abdominales).*maquina|(machine|lever).*crunch|crunch machine", CrunchMachine), move("toques? de talon|heel touch", HeelTouch), move("giro de torso de (pie|rodillas) con banda|band (standing|kneeling) twisting", TwistBand), move("crunch.*de pie|standing crunch", CrunchBandStand),
    move("crunch inverso|abdominales inversos|reverse crunch") { if (isHanging) KneeTuckSuspended else ReverseCrunch }, move("bottoms up$|cadera con piernas arriba|cadera con rodillas|hip raise|elevacion de cadera") { if (gear == Gear.Smith) LegPressSmith else if (has("incline")) LegRaiseIncline else if (has("leg hip")) LegRaiseLying else HipRaise },
    move("(crunch|sit ?up|abdominales).*(pelota|ball)|(ball|bosu).*crunch") { if (gear == Gear.Plate) CrunchBallWeight else if (has("brazos estirados|arms straight")) CrunchBallArms else CrunchBall }, move("(crunch|sit ?up|abdominales|giro).*(declin)|decline.*(crunch|sit)|incline twisting|giro de torso en banco inclinado", SitUpDecline),
    move("crunch.*(cruzado|oblicuo)|(cross|oblique|side).*crunch|elbow to knee|codo a la rodilla|crunches floor") { if (has("cruzado|cross|codo|elbow|acostado|lying")) CrunchCross else CrunchSideFloor },
    move("navaja|jackknife|jack ?knife|v ups?\\b|en v con banda|v sit$") { if (gear == Gear.Band) SitUpBand else Jackknife },
    move("medios abdominales|half sit|crunch|curl ups?\\b|a un cuarto|quarter sit") { if (gear == Gear.Plate) CrunchWeight else if (has("pies juntos|frog|rana|groin|piernas|legs|rodillas al pecho|tuck")) CrunchLegsUp else if (has("brazos arriba|tocando|touch|hands over|overhead")) CrunchArms else Crunch },
    move("abdominales empujando|abdominales.*banda|band.*sit ?up", SitUpBand), move("abdominales cortos", Crunch), move("abdominales|sit ?ups?\\b|janda") { if (gear == Gear.Plate) SitUpWeight else if (has("brazos|arms|ayuda|assisted")) SitUpArms else if (has("piernas|legs?")) CrunchLegsUp else SitUp },
    move("elevacion.*pierna.*de lado|side lying leg|side leg raise|lying side leg", SideLegRaise), move("piernas con giro|twisted leg", LegRaiseTwist), move("limpiaparabrisas|windshield|wipers", Windshield),
    move("(leg raise|elevacion de piernas).*|piernas y cadera|leg hip raise|lying leg") { if (gear == Gear.Band) LegRaiseBand else if (gear == Gear.Smith) LegPressSmith else if (isSeated) LegRaiseSit else if (onInclineBench) LegRaiseIncline else if (has("banco|bench")) LegRaiseBench else if (has("(curl|gemel)")) null else LegRaiseLying },
    move("press pallof|pallof") { if (has("vertical")) PressStandBand else Pallof }, move("lenador|wood ?chop|up down") { if (has("bajo|down up|low to high")) WoodchopLow else Woodchop }, move("toque cruzado de pie|standing lift", WoodchopLow),
    move("plank with twist", PlankTwist), move("(lunge|squat).*twist", ({ if (has("squat")) SquatReach else LungeTwist })), move("giros? rusos?|russian twist|balon medicinal con ayuda") { if (onBall) RussianTwistBall else if (gear == Gear.Cable) TwistCableSit else if (gear == Gear.None && !has("con ayuda|assisted")) RussianTwistFree else RussianTwist }, move("esquina|landmine", ({ if (has("giro|twist|180|rotation")) TwistLandmine else if (has("remo|row")) RowLandmine else PressLandmine })),
    move("giro de torso boca abajo|prone twist|lower body rotation|giro de cadera boca abajo", LatBallSide), move("figure 8|en ocho|spell caster|torso con (kettlebell|mancuernas)", TwistKb),
    move("giros? de torso|giros? con barra|\\btwists?$|(standing|seated|kneeling|cable) twist|judo flip|barbell twist|torso rotation|tiron en polea con giro|twisting pull") {
        when { onBall && gear == Gear.Cable -> RussianTwistBall; onBall -> TwistBallWeight; gear == Gear.Machine -> if (isKneeling) TwistMachineKneel else TwistMachine; gear == Gear.Cable -> if (isSeated) TwistCableSit else TwistCable; gear == Gear.Band -> if (isSeated) TwistBandSit else TwistBand; gear == Gear.Barbell -> if (isSeated) TwistBbSit else TwistBb; else -> RussianTwistFree }
    },
    move("flexion lateral|side ben[dt]|(bosu|cable) side|inclinacion lateral") { if (onBall) SideBendBall else by(SideBend, db = SideBendDb, bb = SideBendBb, cable = SideBendCable, plate = SideBendDb) },
    move("plancha lateral|side (bridge|plank)") { if (has("pajaro|fly|raise")) SidePlankFly else if (has("abduc|aduc|adduc")) SidePlankLeg else SidePlank },
    move("plancha inversa|boca arriba$|reverse plank") { if (has("pierna|leg")) PlankReverseLeg else PlankReverse },
    move("plancha|\\bplank") { if (gear == Gear.Plate) PlankWeight else if (has("completa|full|hombros|shoulder tap|pointing|senalando|jack")) (if (has("tocando|tap|senalando|pointing")) PlankTouch else PushUp) else if (has("rana|frog")) PlankFrog else if (isKneeling || has("rodillas")) PlankKnees else if (has("giro|twist")) PlankTwist else if (has("gluteos en|pike|glute")) PlankPike else Plank },

    // ── Flexiones y fondos (antes que el pecho: también son «press»)
    move("flexiones|\\bpush ?ups?\\b|press ?ups?$|flexion a plancha|flexion inversa|reverse push") {
        when {
            has("inversa|elbow lift|reverse push up$") -> DipElbows; has("plancha lateral|side plank") -> SidePlank; has("superman") -> Superman; has("escalones") -> PushUpHandsUp; has("hindu|dive|dand") -> PushUpPike; has("cobra") -> Cobra
            has("pica en pelota") -> PikeBall; isHanging -> PushUpSuspended; onBosu -> PushUpBosu; onBall -> if (has("pies|\\bfeet|on stability ball|on exercise ball") && !has("cerradas|narrow|close")) PushUpBallFeet else PushUpBallHands
            has("pared|\\bwall") -> PushUpWall; has("\\bpica|pike") -> PushUpPike; has("explosiv|palmada|clap|plyo|salto|jump|caida|drop") -> PushUpClap; has("medicinal|medicine") -> PushUpMed; gear == Gear.Dumbbell || gear == Gear.Kettlebell -> PushUpDb
            has("antebrazo|sphinx|forearm|sphynx") -> PushUpElbows; has("de rodillas|kneeling|knees\\b") && !has("rodilla arriba") -> PushUpKnees; has("patada|leg kick|pierna|leg raise|spider|arana") -> PushUpKick; has("pies elevados|decline|feet elevated|deep|profund") -> PushUpFeetUp
            has("manos elevadas|manos en|incline|inclinad|elevated|on (box|bench)|hands on") -> PushUpHandsUp; has("levantando un brazo|raise single arm|chest tap|tocando|reloj|clock|raised arm|shoulder tap|arm raise|archer|arquero") -> PushUpHand; has("a una mano|one arm|single arm") -> PushUpOneArm; else -> PushUp
        }
    },
    move("fondos en el suelo con antebrazos|body ?up$", BodyUp), move("escapular(es)?$|scapular dip", ({ if (has("dominada|pull")) DeadHang else if (has("fondos|dip")) DipBars else PushUp })),
    move("fondos|\\bdips?\\b(?! cage)") {
        when {
            has("codos|elbow") -> DipElbows; isHanging -> DipRings; has("tres bancos|three bench") -> if (gear == Gear.Plate) DipTwoBenchWeight else DipTwoBench; has("dos bancos|between benches") -> DipTwoBench; onBall -> DipBall
            has("con ayuda|assisted|asistid") -> DipAssisted; gear == Gear.Machine -> DipMachine; isFloor -> DipFloor; has("banco|bench") -> if (gear == Gear.Plate) DipTwoBenchWeight else DipBench; gear == Gear.Plate -> DipWeighted; has("pecho|chest|korean|straight bar|imposible|impossible") -> DipSide; else -> DipBars
        }
    },

    // ── Pecho
    move("svend|chest squeeze|hand squeeze|apreton de mano de pie", SvendPress), move("pullover|pull over") { if (gear == Gear.Machine) PullOverMachine else if (gear == Gear.Cable) PullOverCable else if (onBall) PullOverBallDb else if (isDecline) PullOverDeclineBb else by(PullOverDb, bb = PullOverBb, smith = PullOverBb) },
    move("cruces? (de|en) polea|(crossover|cross over)s?(?!.*(reverse|row))|cable cross(?!.*(reverse|row))|cruce a una|cruce de poleas|cable (standing|middle|low|high)( cable)? (fly|chest)|lateral bent over") { if (isOne || has("bent over")) CrossoverOne else if (has("abajo|superior|low|upper chest")) CrossoverLow else if (has("media altura|recto|middle|straight")) CrossoverMid else CrossoverHigh },
    move("aperturas|\\bfl(y|yes|ye)s?\\b(?!.*(rever|rear|delt))|breeding|pec dec|butterfly machine") {
        when {
            has("rever|rear|inver") -> null; gear == Gear.Machine || has("pec dec|contractora") -> FlyMachine; gear == Gear.Barbell -> FlyFloorBb; onBall && gear == Gear.Cable -> FlyBallCable; onBall -> if (onInclineBench) FlyInclineBallDb else FlyBallDb
            gear == Gear.Band -> FlyBand; gear == Gear.Cable -> if (isDecline) FlyDeclineCable else if (onInclineBench) FlyInclineCable else FlyFlatCable; isDecline -> FlyDeclineDb; onInclineBench -> FlyInclineDb; isOne -> FlyFlatOneDb; else -> FlyFlatDb
        }
    },

    // ── Hombro: lo que no es empujar
    move("a la cara|face pull", FacePull), move("cubano|cuban", CubanPress), move("cruz de hierro|iron cross", LateralFrontDb),
    move("rotacion interna de cadera|hip internal|internal hip", HipInternalBand), move("rotacion interna|internal (shoulder )?rotation", RotateInCable), move("rotacion externa|external (shoulder )?rotation|antebrazo hacia") { if (has("antebrazo")) null else if (gear == Gear.Cable) RotateOutCable else if (gear == Gear.Band) RotateOutBand else if (isLying) RotateOutDb else RotateUpDb },
    move("antebrazo|pronation|supination|arm rotate", WristTurnDb),
    move("pajaros|rever(se|sa) fl(y|yes)|rear (delt|deltoid|fly|lateral|shoulder)|deltoides posterior|deltoid rear|bent over (lateral|raise)") {
        val rows = has("remo|\\brow")
        when {
            gear == Gear.Machine -> ReverseFlyMachine; gear == Gear.Band -> ReverseFlyBand; gear == Gear.Cable -> if (rows || isSeated && !has("lateral|pajaros")) RearRowCable else ReverseFlyCable; gear == Gear.Barbell || gear == Gear.Smith || rows && gear == Gear.None && !isLying -> RearRowBb; rows -> RearRowDb
            isFloor -> ReverseFlyFloor; onInclineBench || has("head|cabeza apoyada") -> ReverseFlyInclineDb; isLying || has("banco|bench") -> ReverseFlyLyingDb; isSeated -> ReverseFlySitDb; else -> ReverseFlyDb
        }
    },
    move("en y\\b|\\by raise") { if (gear == Gear.Band) YRaiseBand else YRaiseIncline }, move("en t en banco|en t\\b.*inclinad|\\bt raise", TRaiseIncline), move("escapulares|scapular pull", ({ if (has("dominada|pull")) DeadHang else null })), move("(?<!con )escapulas?|scaption|full can|incline shoulder raise") { if (onInclineBench) ScaptionIncline else Scaption },
    move("lateral y frontal|around (the )?world|round arm|lateral to front|front (and |to )?lateral|side to front", LateralFrontDb),
    move("elevacion(es)? lateral|lateral raise|side lateral|side raise|(one hand|incline) raise|power partial|(?<!front )dumbbell (standing alternate )?raise$") {
        when { has("cadera") -> null; gear == Gear.Machine -> LateralMachine; gear == Gear.Band -> LateralBand; gear == Gear.Cable -> if (isOne) LateralOneCable else LateralCable; isLying -> LateralLying; has("apoyo|support") -> LateralLeanDb; onInclineBench -> ScaptionIncline; isSeated -> LateralSitDb; isOne -> LateralOneDb; else -> LateralDb }
    },
    move("elevacion(es)? frontal|front (\\w+ )?(raise|shoulder)|forward raise|skier") { if (gear == Gear.Cable) FrontCable else if (gear == Gear.Band) FrontBand else if (gear == Gear.Barbell) FrontBb else if (gear == Gear.Plate) FrontPlate else if (isSeated) FrontSitDb else if (onInclineBench) FrontInclineDb else if (has("alterna")) FrontDb else FrontBothDb },
    move("remo al menton|upright row") { by(UprightBb, db = if (isOne) UprightOneDb else UprightDb, cable = UprightCable, smith = UprightSmith, none = UprightBb) },
    move("encogimiento|\\bshrugs?\\b") { if (has("tras la espalda|behind|back shrug")) ShrugBackBb else if (onInclineBench || isDecline) ShrugInclineDb else by(ShrugBb, db = ShrugDb, cable = ShrugCable, band = ShrugBand, smith = ShrugSmith, machine = ShrugMachine) },

    // ── Brazo
    move("munecas?|\\bwrist") { if (has("rodillo|roller")) WristRoller else if (has("palms up.*over|agarre supino con barra")) WristCurlBench else if (has("tras la espalda|behind")) WristCurlBack else if (has("de pie|standing") && gear != Gear.Cable) WristCurlStand else if (has("banco|bench|over") && !has("neutral")) WristCurlBench else by(WristCurlDb, bb = WristCurlBb, cable = WristCurlCable, band = WristCurlBand, smith = WristCurlSmith) },
    move("curl de dedos|finger curl", FingerCurl), move("apreton|gripper|hand grip", HandGrip), move("jm\\b", JmPress), move("tate", TatePress), move("elbow press|press de codos", TatePress),
    move("patada de triceps|kickbacks?(?!.*(glute|hip|donkey))|bent over.*(triceps extension|kickback)") { if (gear == Gear.Cable) KickbackCable else if (onBall) KickbackBallDb else if (isSeated) KickbackSitDb else if (isOne) KickbackOneDb else KickbackDb },
    move("press frances|french press|skull|rompecraneos|decline close grip face|(lying|incline).*(alternate|single|two arm|across)? ?extension(?!.*(hip|back|pullover|shoulder))|(lying|incline|decline).*tricep|triceps? (extension )?(lying|acostado)|triceps acostado|bench extension|supine triceps") {
        val overhead = has("sobre la cabeza|french press") && !has("press frances") || has("sentado|seated|de pie|standing|frances de pie|bench extension")
        when {
            overhead && gear == Gear.Cable -> OverExtCable; overhead && onBall -> OverExtBallDb; overhead && isSeated -> if (gear == Gear.Dumbbell) OverExtSitDb else OverExtSitBb; overhead -> if (gear == Gear.Dumbbell) OverExtDb else OverExtBb
            gear == Gear.Cable -> if (onInclineBench) SkullInclineCable else SkullCable; gear == Gear.Smith -> SkullSmith; onBall -> SkullBallDb; isDecline -> if (gear == Gear.Dumbbell) SkullDeclineDb else SkullDeclineBb; onInclineBench -> if (gear == Gear.Dumbbell) SkullInclineDb else SkullInclineBb; isFloor -> SkullFloorBb; gear == Gear.Dumbbell -> SkullDb; else -> SkullBb
        }
    },
    move("one arm extension|concentration extension", ({ if (gear == Gear.Cable) PushdownKneel else OverExtOneDb })), move("triceps|\\btricep\\b|pushdown|press ?down") {
        val overhead = has("sobre la cabeza|overhead|high pulley|behind|standing one arm triceps|kneeling triceps") && !has("polea alta a|polea alta (con|agarre|hacia|alternando|$)|pushdown")
        when {
            (has("con el propio peso|body ?weight(?!.*overhead)") || has("^triceps press")) && !overhead -> TricepsBodyweight; gear == Gear.Machine -> TricepsMachine
            overhead || has("(standing|one arm|seated|mancuerna|dumbbell).*extension|extension.*(mancuerna|toalla)") && gear != Gear.Cable && gear != Gear.Band -> when {
                gear == Gear.Cable -> if (isKneeling) OverExtCableKneel else if (isOne) OverExtCableBack else OverExtCable; gear == Gear.Band || has("toalla|towel") -> OverExtBand; onBall -> OverExtBallDb; gear == Gear.Barbell -> if (isSeated) OverExtSitBb else OverExtBb; isOne -> OverExtOneDb; isSeated -> OverExtSitDb; gear == Gear.None && isKneeling -> TricepsBodyweight; else -> OverExtDb
            }
            gear == Gear.Band -> PushdownBand; isKneeling || has("concentrad") -> PushdownKneel; isOne -> PushdownOne; has("hacia atras|behind|back") -> PushdownBack; has("cuerda|rope") -> PushdownRope; else -> PushdownBar
        }
    },
    move("curl (femoral|nordico|de espalda|femoral)|leg curl|hamstring curl|nordic|ham raise|gluteo e isquios|lower back curl|single leg platform|curl nordico") {
        when {
            has("espalda baja|lower back") -> KneesChest; onBall -> LegCurlBall; has("nordic|invertido|inverse") -> if (has("banco$|bench$")) GluteHam else NordicCurl; has("ham raise|gluteo e isquios") -> GluteHam; has("platform") || has("a una pierna$") && gear == Gear.None && !isStanding -> BridgeOne; gear == Gear.Band -> LegCurlBand; gear == Gear.Cable -> LegCurlCable
            gear == Gear.Dumbbell -> LegCurlLyingDb; isSeated -> LegCurlSeated; isStanding || isKneeling -> if (gear == Gear.Machine || has("maquina|machine|lever")) LegCurlStanding else LegCurlStandingFree; else -> LegCurlLying
        }
    },
    move("arana|spider|prone.*curl|curl.*(boca abajo|sobre banco inclinado)|incline.*prone") { if (gear == Gear.Barbell) CurlSpiderBb else CurlSpiderDb }, move("arrastrado|drag curl") { if (gear == Gear.Cable) CurlCable else CurlDrag },
    move("concentra(?!.*reverse grip)") { if (gear == Gear.Cable) CurlConcentrationCable else if (isStanding) CurlConcentrationStand else CurlConcentration },
    move("curl|biceps") {
        when {
            has("dominada|pull ?up|\\bchin") -> ChinUp
            gear == Gear.Machine -> CurlMachine; gear == Gear.Smith -> CurlSmith
            gear == Gear.Cable -> when { has("cruz|brazos arriba|overhead") -> CurlCableHigh; has("polea alta|pulldown") -> CurlCablePulldown; has("cuclillas|squatting") -> CurlCableSquat; isLying -> CurlCableLying; onInclineBench -> CurlCableIncline; isSeated -> CurlCableSit; isOne -> CurlCableOne; else -> CurlCable }
            gear == Gear.Band -> if (has("overhead|arriba")) CurlCableHigh else if (isSeated) CurlBandSit else CurlBand
            gear == Gear.Barbell -> if (isSeated) CurlBbSit else CurlBb; onBall && isKneeling -> CurlKneelDb; onBall || onBosu -> CurlBallDb; isKneeling -> CurlKneelDb; gear == Gear.Plate -> CurlPlate; isLying -> if (gear == Gear.None) CurlTowel else CurlLyingDb; onInclineBench -> CurlInclineDb; has("sobre un pie|one leg|stork") -> CurlOneLegDb
            isSeated -> CurlSitDb; has("martillo|hammer|zottman|cross body") -> CurlHammer; isOne -> CurlOneDb; has("altern(a|o)") -> CurlDb; else -> CurlBothDb
        }
    },

    // ── Espalda
    move("jalon con brazos rectos|straight arm|brazos rectos con") { if (onInclineBench) PulldownStraightIncline else if (gear == Gear.Dumbbell) PullOverDb else PulldownStraight },
    move("jalon|pull ?downs?\\b|lat pull") { if (gear == Gear.Machine) PulldownMachine else if (isKneeling || gear == Gear.Band) PulldownKneel else if (isOne) PulldownOne else if (has("cerrado|neutro|neutral|supino|en v|cuerda|close|parallel|underhand|reverse|v bar|rope")) PulldownClose else Pulldown },
    move("dominadas?|pull ?ups?\\b|chin ?ups?\\b|\\bchins\\b") { if (has("banda|band")) PullUpBand else if (has("ayuda|assisted|asistid|maquina|machine")) PullUpAssisted else if (gear == Gear.Plate) PullUpWeight else if (has("en l\\b|l pull")) PullUpL else if (has("rodillas al pecho|knees?\\b|gorilla")) PullUpKnees else if (has("supin|reverse grip|chin|agarre cerrado|close grip|biceps|neutro|neutral|parallel|mixto|mixed")) ChinUp else PullUp },
    move("remo invertido|inverted row|body row|australian") { if (isHanging) RowSuspended else RowInverted }, move("renegad", RowRenegade), move("kayak", RowKayak), move("en suspension|suspended row|trx row", ({ if (has("remo|row")) RowSuspended else null })),
    move("(remo|row).*(toalla|towel)|bodyweight.*row|london bridge|^remo( agarre cerrado)?( a una mano)?( inclinado)? de pie$|^remo$|remo inclinado( agarre cerrado)? a una mano de pie$|remo agarre cerrado de pie", RowTowel),
    move("en (barra )?t\\b|t bar", RowTBar),
    move("remo|\\brows?\\b|\\browing") {
        when {
            gear == Gear.Landmine -> RowLandmine; isDecline -> RowCable
            gear == Gear.Machine -> if (has("alto|high")) RowMachineHigh else RowMachine
            gear == Gear.Smith -> RowSmith; gear == Gear.Band -> if (isSeated) RowBandSit else RowBandStand
            gear == Gear.Cable -> when { has("en banco|incline") -> RowInclineCable; has("alto|high|alta") && isKneeling || isKneeling -> RowCableKneel; has("alto|high|alta|upper") -> RowCableHigh; isSeated && isFloor -> RowCableFloor; isOne && has("inclinado|bent") -> RowCableOneBent; isStanding -> RowCableStand; else -> RowCable }
            has("apoyad|en banco|incline|acostado|lying|cambered") -> if (gear == Gear.Barbell) (if (has("acostado|lying")) RowProneBb else RowInclineBb) else if (has("inclinado con apoyo|acostado")) RowProneDb else RowInclineDb
            gear == Gear.Kettlebell -> if (isOne || has("remo con pesa rusa$")) RowOneKb else RowKb; gear == Gear.Barbell -> if (has("pendlay")) RowBbHang else RowBb; isOne || has("one arm") -> RowOneDb; else -> RowDb
        }
    },
    move("hiperextension inversa|reverse hyper") { if (onBall) ReverseHyperBall else if (gear == Gear.Machine) ReverseHyperMachine else ReverseHyperBench },
    move("extension(es)? de espalda|back extension|hyperextension|hiperextension") { if (onBall) (if (has("brazos estirados|arms extended")) BackExtensionBallArms else BackExtensionBall) else if (has("banco|bench")) BackExtensionBench else if (gear == Gear.Machine) BackExtensionMachine else BackExtension },
    move("prone leg raise|una pierna boca abajo en pelota", ReverseHyperBall),
    move("buenos dias|good morning") { if (gear == Gear.Machine) GoodMorningMachine else if (gear == Gear.Smith) GoodMorningSmith else if (gear == Gear.Band) GoodMorningBand else if (isSeated) GoodMorningSitBb else GoodMorningBb },
    move("entre las piernas|pull ?through") { by(PullThrough, db = PullThroughDb, band = PullThroughBand) },

    // ── Pierna
    move("(peso muerto|deadlift).*(una pierna|(one|single) leg)|(one|single) leg.*deadlift") { if (gear == Gear.Barbell) DeadliftOneBb else DeadliftOneDb }, move("hexagonal|trap bar", DeadliftTrap),
    move("peso muerto|dead ?lift|rack pull") {
        when { has("sumo") -> DeadliftSumo; gear == Gear.Smith -> DeadliftSmith; gear == Gear.Machine -> DeadliftMachine; gear == Gear.Cable -> DeadliftCable; gear == Gear.Band -> DeadliftBand; gear == Gear.Kettlebell -> DeadliftKb; gear == Gear.Dumbbell -> DeadliftDb; has("rumano|rigidas|piernas (rectas|rigidas|con)|romanian|stiff|straight leg|con piernas") -> DeadliftStiff; has("a una mano|parcial|rack|one arm") -> DeadliftSide; else -> Deadlift }
    },
    move("(gemelos?|talones|pantorrilla|calf|calves).*(estira|stretch)", CalfWall),
    move("elevacion de puntas|reverse calf|toe raise|tibialis raise") { if (gear == Gear.Smith) ToeRaiseSmith else ToeRaise },
    move("gemelos?|\\bcal(f|ves)\\b|\\btalon(es)?\\b|heel raise") {
        when {
            has("burro|donkey") -> CalfRaiseDonkey; has("prensa|press|forward angled") -> CalfPress; onBall -> CalfRaiseWall
            isSeated -> by(CalfSeatedMachine, bb = CalfSeatedBb, db = CalfSeatedDb, smith = CalfSeatedSmith, machine = CalfSeatedMachine)
            gear == Gear.Machine || has("hack") -> CalfRaiseMachine; gear == Gear.Cable || gear == Gear.Band -> CalfRaiseBand; isOneLeg -> CalfRaiseOne; gear == Gear.Smith -> CalfRaiseSmith; gear == Gear.Barbell -> CalfRaiseBb; gear == Gear.Dumbbell -> CalfRaiseDb; has("escalon|stair|step") -> CalfRaiseStep; else -> CalfRaise
        }
    },
    move("empuje de cadera de rodillas|hip thrusts? on knees", HipThrustKneelBand), move("hip thrust|empuje de cadera|lifting \\(?on hip|puente de gluteos en banco|(glute )?bridge.*bench|bench.*bridge") { if (has("dos bancos|on bench \\(") && gear == Gear.None) HipThrust else if (gear == Gear.Barbell) HipThrustBb else HipThrust },
    move("puente|bridge|hip lift|bridging") { if (onBall) BridgeBall else if (isOneLeg || has("marcha|march|outstretched")) BridgeOne else if (gear == Gear.Barbell) BridgeBb else if (gear == Gear.Band) BridgeBand else if (isDecline || has("pies elevados|elevated")) BridgeFeetUp else Bridge },
    move("almeja|clam", Clamshell), move("patada de gluteo|donkey kick|glute kick|kick ?back") { if (gear == Gear.Cable) GluteKickCable else GluteKick },
    move("aduccion|adduct") { if (gear == Gear.Machine || isSeated) HipAdductionMachine else if (gear == Gear.Cable) HipAdductionCable else HipAdductionLying },
    move("abduccion|abduct|thigh abductor") { if (isSeated && gear == Gear.Band) HipAbductionBand else if (gear == Gear.Machine || isSeated) HipAbductionMachine else if (gear == Gear.Cable || gear == Gear.Band) HipAbductionCable else if (isLying || has("straight leg|side hip")) (if (has("side hip")) HipAbductionStand else HipAbductionLying) else HipAbductionStand },
    move("extension de cadera|hip extension") { if (gear == Gear.Machine) HipExtensionMachine else if (gear == Gear.Band) HipExtensionBand else if (gear == Gear.Cable) HipExtensionCable else HipExtensionBench },
    move("extension de cuadriceps|extension de pierna|leg extension|knee extension") { if (gear == Gear.Band) LegExtensionBand else LegExtension },
    move("prensa|leg press") { if (gear == Gear.Smith) LegPressSmith else if (has("inclinada|45|sled|vertical") || gear == Gear.None) LegPress else LegPressSeated },
    move("subidas? al cajon|step ?ups?") { by(StepUp, db = StepUpDb, bb = StepUpBb, band = StepUpBand) },
    move("cruzada|curts") { LungeCurtsy }, move("sentadilla lateral|side (split )?squat|cossack|lateral lunge|side lunge|zancada lateral|side split") { if (gear == Gear.Barbell) SquatSideBb else SquatSide },
    move("bulgar") { if (gear == Gear.Smith) SplitSmith else if (isHanging) SplitSuspended else by(SplitBulgarian, db = SplitBulgarianDb, bb = SplitBulgarianBb) },
    move("dividida|split squat") {
        when { isHanging -> SplitSuspended; gear == Gear.Smith -> SplitSmith; gear == Gear.Band -> SplitBand; isOneLeg -> by(SplitBulgarian, db = SplitBulgarianDb, bb = SplitBulgarianBb); else -> by(Split, db = SplitDb, bb = SplitBb) }
    },
    move("zancadas?|\\blunges?\\b") { if (has("giro|twist")) LungeTwist else if (has("salto|jump|plyo")) LungeJump else if (has("estiramiento|stretch")) SplitDb else by(Lunge, bb = SplitBb, db = SplitDb, kb = LungeKb, smith = SplitSmith, plate = SplitDb) },
    move("sentadilla|\\bsquats?\\b") {
        when {
            has("pistola|pistol|a una pierna|(one|single) leg") -> by(SquatPistol, bb = SquatPistolBb, db = SquatPistolDb); has("pared|wall") -> SquatWall; has("sissy") -> SquatSissy; has("jefferson") -> SquatJefferson; has("zercher") -> SquatZercher; has("overhead|barra arriba|sobre la cabeza") && gear != Gear.None -> SquatOverhead
            has("hack") -> if (gear == Gear.Barbell) SquatHackBb else if (gear == Gear.Smith) SquatSmith else SquatHackMachine; has("acostado|lying") -> SquatHackMachine; has("overhead squat") -> SquatOverhead; has("con giro|twist|brazos arriba|overhead") -> SquatReach
            has("de rodillas|kneeling|on knees") -> SquatKneelBb; has("salto|jump|plyo|caida|drop|hop") -> by(SquatJump, bb = SquatJumpBb, db = SquatJumpDb); has("goblet") -> if (gear == Gear.Kettlebell) SquatGobletKb else SquatGobletDb; has("profunda|deep squat|potty|sumo squat|plie") && gear == Gear.None -> SquatSumo; has("sumo|plie") && gear != Gear.Smith -> SquatSumoDb
            onBosu -> SquatBosu; gear == Gear.Kettlebell -> SquatKbFront; gear == Gear.Smith -> SquatSmith; gear == Gear.Machine -> SquatHackMachine; gear == Gear.Band -> SquatBand; has("frontal|front|frankenstein|cargada") -> if (has("banco|bench")) SquatBox else SquatFrontBb; has("banco|bench|\\bbox\\b|cajon") -> if (gear == Gear.Dumbbell) SquatBoxDb else SquatBox
            gear == Gear.Dumbbell || gear == Gear.Plate -> SquatDb; gear == Gear.Barbell || has("barra (alta|baja)|high bar|low bar|quarter|rapida|^sentadilla$|^squats?$|full squat|media|medias|half") -> SquatBb; else -> SquatAir
        }
    },

    // ── Empujar (lo último: «press» está en muchos nombres)
    move("press.*prensa", LegPress),
    move("tras nuca|behind (the )?(neck|head)|bradford") { if (gear == Gear.Smith) PressNeckSmith else if (isSeated) PressNeckSitBb else PressNeckBb },
    move("en w\\b|\\bw press|scott press|press scott|dumbbell scott", PressW), move("press con impulso|push press") { by(PressPushBb, db = PressPushBb, kb = if (isOne) PressStandOneKb else PressStandKb) },
    move("press (de hombros?|militar|arnold|en balancin)|(shoulder|military|overhead|arnold|seesaw|viking) press|kettlebell (seated )?press|(standing|seated|alternate).*(dumbbell|palms).*press|dumbbell (standing|seated|bench seated|alternate side|standing one arm palm).*press|seated alternate shoulder|kettlebell.*(alternating|seated|two arm).*press(?!.*floor)|twisting overhead") {
        when {
            gear == Gear.Machine -> PressSitMachine; gear == Gear.Smith -> if (isStanding) PressStandSmith else PressSitSmith; gear == Gear.Cable -> PressStandCable; gear == Gear.Band -> if (isSeated) PressSitBand else PressStandBand
            gear == Gear.Kettlebell -> if (isSeated) PressSitKb else if (isOne) PressStandOneKb else PressStandKb
            gear == Gear.Dumbbell || has("arnold|palms") || gear == Gear.None && !has("militar|military|overhead") -> when { has("neutro|neutral|parallel|palms? in|hammer") -> if (isSeated) PressSitNeutral else PressStandNeutral; isOne -> if (isSeated) PressSitOneDb else PressStandOneDb; isSeated -> PressSitDb; else -> PressStandDb }
            else -> if (isSeated) PressSitBb else PressStandBb
        }
    },
    move("press en el suelo|floor press|(press|extended range).*(floor|suelo)|one arm floor") { if (gear == Gear.Kettlebell) PressFloorKb else PressFloorBb },
    move("\\bpress(es)?\\b|\\bchest press") {
        when {
            onBall -> if (gear == Gear.Cable) (if (onInclineBench) PressInclineBallCable else PressBallCable) else if (onInclineBench) PressInclineBallDb else PressBallDb
            isDecline -> by(PressDeclineBb, db = PressDeclineDb, cable = PressDeclineCable, smith = PressDeclineSmith, machine = PressDeclineMachine)
            onInclineBench || has("anti gravity|boca abajo") -> by(PressInclineBb, db = PressInclineDb, cable = PressInclineCable, smith = PressInclineSmith, machine = PressInclineMachine, none = PressInclineBb)
            gear == Gear.Band && isSeated -> PressSeatedBand; gear == Gear.Cable && isSeated -> PressSeatedCable; gear == Gear.Band && !has("banca|bench") -> PressBandStand
            gear == Gear.Machine -> PressMachine; else -> by(PressFlatBb, db = PressFlatDb, kb = PressFlatKb, cable = PressFlatCable, band = PressFlatBand, smith = PressFlatSmith, none = if (isOne) PressFlatDb else if (has("banca|bench")) PressFlatBb else PressStandDb)
        }
    }
)

private val accents = Regex("\\p{M}+")
private val breaks = Regex("[^a-z0-9]+")
private val known = ConcurrentHashMap<String, Pair<ExerciseFigure?, Unit>>()

/** Lo que cuesta leer un nombre se nota al desplazar una lista: los de los catálogos vienen ya resueltos, en los dos idiomas. */
private object Index {
    private val names: IntArray
    private val figures: Array<ExerciseFigure>

    init {
        var hashes = IntArray(0)
        var found = emptyArray<ExerciseFigure>()
        ExerciseFigure::class.java.getResourceAsStream(FILE)?.use { raw ->
            val input = DataInputStream(raw.buffered())
            val kinds = List(input.readShort().toInt()) { ExerciseFigure.valueOf(input.readUTF()) }
            hashes = IntArray(input.readInt()) { input.readInt() }
            found = Array(hashes.size) { kinds[input.readShort().toInt()] }
        }
        names = hashes
        figures = found
    }

    operator fun get(name: String): ExerciseFigure? = names.binarySearch(key(name)).let { if (it >= 0) figures[it] else null }
}

private const val FILE = "/figures.bin"

/** Con qué se busca un nombre en el índice. */
internal fun key(name: String): Int = name.lowercase(Locale.ROOT).hashCode()

/** Leyendo el nombre. Null si no dice qué es. */
internal fun figureByRules(name: String): ExerciseFigure? {
    val plain = Normalizer.normalize(name.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(accents, "").replace(breaks, " ").trim()
    val said = Said(plain)
    return moves.firstNotNullOfOrNull { if (it.regex.containsMatchIn(plain)) it.figure(said) else null }
}

/**
 * La figura de un ejercicio por su nombre, en español o en inglés. Los dos catálogos la tienen entera; de los que crea la persona, los que se dejan reconocer.
 * Null si el nombre no dice qué es: entonces se dibuja lo que trabaja, que nunca engaña.
 */
fun exerciseFigure(name: String): ExerciseFigure? = Index[name] ?: known.getOrPut(name) { figureByRules(name) to Unit }.first
