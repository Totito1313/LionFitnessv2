package com.schwarckstudio.lionfitness.ui.components.exercises

import androidx.annotation.DrawableRes
import com.schwarckstudio.lionfitness.R
import java.text.Normalizer
import kotlinx.coroutines.flow.firstOrNull

/** Las figuras propias de la app: alguien haciendo el ejercicio, en una sola tinta. */
enum class ExerciseFigure(@DrawableRes val drawable: Int) {
    LegPress(R.drawable.ic_lion_1278), DumbbellLunge(R.drawable.ic_lion_1279), Bridge(R.drawable.ic_lion_1280), StiffDeadlift(R.drawable.ic_lion_1281),
    LegExtension(R.drawable.ic_lion_1282), DumbbellDeadlift(R.drawable.ic_lion_1283), BackExtension(R.drawable.ic_lion_1284), CalfRaise(R.drawable.ic_lion_1286),
    SmithSquat(R.drawable.ic_lion_1287), HipMachine(R.drawable.ic_lion_1288), HackSquat(R.drawable.ic_lion_1291), Deadlift(R.drawable.ic_lion_1294),
    OneLegDeadlift(R.drawable.ic_lion_1295), SmithLunge(R.drawable.ic_lion_1296), SissySquat(R.drawable.ic_lion_1297), BarbellLunge(R.drawable.ic_lion_1298),
    TrapBar(R.drawable.ic_lion_1299), DumbbellRow(R.drawable.ic_lion_1301), MachineRow(R.drawable.ic_lion_1302), PullUp(R.drawable.ic_lion_1303),
    TBarRow(R.drawable.ic_lion_1304), Rower(R.drawable.ic_lion_1305), CableRow(R.drawable.ic_lion_1306), AssistedPullUp(R.drawable.ic_lion_1307),
    BodyRow(R.drawable.ic_lion_1309), PecDeck(R.drawable.ic_lion_1310), FloorPress(R.drawable.ic_lion_1311), Crossover(R.drawable.ic_lion_1313),
    InclineDumbbellPress(R.drawable.ic_lion_1314), BenchPress(R.drawable.ic_lion_1315), ShoulderMachine(R.drawable.ic_lion_1316), InclinePress(R.drawable.ic_lion_1317),
    DumbbellBenchPress(R.drawable.ic_lion_1318), RussianTwist(R.drawable.ic_lion_1319), VUp(R.drawable.ic_lion_1320), PushUp(R.drawable.ic_lion_1321),
    ClapPushUp(R.drawable.ic_lion_1322), Lunge(R.drawable.ic_lion_1326), AbWheel(R.drawable.ic_lion_1328), HangingRaise(R.drawable.ic_lion_1329),
    SidePlank(R.drawable.ic_lion_1332), Crunch(R.drawable.ic_lion_1333), Plank(R.drawable.ic_lion_1335), JumpRope(R.drawable.ic_lion_1336),
    Run(R.drawable.ic_lion_1337), AirSquat(R.drawable.ic_lion_1338), JumpingJack(R.drawable.ic_lion_1339), BoxJump(R.drawable.ic_lion_1341),
    Burpee(R.drawable.ic_lion_1342), PistolSquat(R.drawable.ic_lion_1344), BattleRopes(R.drawable.ic_lion_1345), BallSlam(R.drawable.ic_lion_1346),
    MountainClimber(R.drawable.ic_lion_1347), StepUp(R.drawable.ic_lion_1348), Handstand(R.drawable.ic_lion_1352), TireFlip(R.drawable.ic_lion_1353),
    RopeClimb(R.drawable.ic_lion_1354), LegRaise(R.drawable.ic_lion_1359), ConcentrationCurl(R.drawable.ic_lion_1371), InclineCurl(R.drawable.ic_lion_1372),
    SkullCrusher(R.drawable.ic_lion_1373), Pushdown(R.drawable.ic_lion_1374), LyingExtension(R.drawable.ic_lion_1375), BenchDip(R.drawable.ic_lion_1376),
    WristCurl(R.drawable.ic_lion_1377), DumbbellCurl(R.drawable.ic_lion_1379), FrontRaise(R.drawable.ic_lion_1380), MilitaryPress(R.drawable.ic_lion_1382),
    SeatedPress(R.drawable.ic_lion_1384), LateralRaise(R.drawable.ic_lion_1386), UprightRow(R.drawable.ic_lion_1387), BarbellShrug(R.drawable.ic_lion_1390),
    FacePull(R.drawable.ic_lion_1391), Bike(R.drawable.ic_lion_1392), Elliptical(R.drawable.ic_lion_1393), RecumbentBike(R.drawable.ic_lion_1394),
    ChestMachine(R.drawable.ic_lion_1396), SeatedCalfRaise(R.drawable.ic_lion_1402), DumbbellPress(R.drawable.ic_lion_1403), SumoDeadlift(R.drawable.ic_lion_1404),
    Squat(R.drawable.ic_lion_1405), OverheadSquat(R.drawable.ic_lion_1407), FarmerWalk(R.drawable.ic_lion_1408), PreacherCurl(R.drawable.ic_lion_1409),
    Swing(R.drawable.ic_lion_1412), Superman(R.drawable.ic_lion_1414), PlateRaise(R.drawable.ic_lion_1415), BarbellCurl(R.drawable.ic_lion_1416),
    OverheadExtension(R.drawable.ic_lion_1417), Pulldown(R.drawable.ic_lion_1418), BarbellRow(R.drawable.ic_lion_1422), LyingLegCurl(R.drawable.ic_lion_1425),
    ChinUp(R.drawable.ic_lion_1426), SeatedLegCurl(R.drawable.ic_lion_1429), Stairs(R.drawable.ic_lion_1432), WallSit(R.drawable.ic_lion_1292), CableReverseFly(R.drawable.ic_lion_1312),
    DeclineSitUp(R.drawable.ic_lion_1324), HalfKneeling(R.drawable.ic_lion_1325), DipMachine(R.drawable.ic_lion_1327), SumoSquat(R.drawable.ic_lion_1351), SideLunge(R.drawable.ic_lion_1356),
    BandRaise(R.drawable.ic_lion_1357), SideLegRaise(R.drawable.ic_lion_1360), QuadStretch(R.drawable.ic_lion_1363), OneArmPress(R.drawable.ic_lion_1364), OneLegBridge(R.drawable.ic_lion_1365),
    BirdDog(R.drawable.ic_lion_1366), PreacherMachine(R.drawable.ic_lion_1370), CubanPress(R.drawable.ic_lion_1383), Scaption(R.drawable.ic_lion_1385), SeatedWristCurl(R.drawable.ic_lion_1400),
    NeutralPress(R.drawable.ic_lion_1401), Thruster(R.drawable.ic_lion_1406), ReachUp(R.drawable.ic_lion_1413), Jerk(R.drawable.ic_lion_1420), CalfPress(R.drawable.ic_lion_1421), SeatedReach(R.drawable.ic_lion_1428)
}

private const val DUMBBELL = "mancuerna|dumbbell"
private const val BARBELL = "barra|barbell"
private const val CABLE = "polea|cable|pulley"
private const val MACHINE = "maquina|machine|leverage"
private const val SMITH = "multipower|smith"

/** Qué se busca en el nombre, en español y en inglés, y su figura. Manda la primera que cuadra; con null, ninguna le sirve. */
private val rules: List<Pair<Regex, ExerciseFigure?>> = listOf(
    // Estiramientos que sí tienen quien los enseñe: antes de descartar los demás
    "estiramiento de cuadriceps|quad stretch" to ExerciseFigure.QuadStretch,
    "flexor de la cadera|hip flexor stretch" to ExerciseFigure.HalfKneeling,
    "aductores a un lado|side lunge stretch|zancada lateral|^(side|lateral) lunge" to ExerciseFigure.SideLunge,
    "isquios sentado|seated hamstring stretch" to ExerciseFigure.SeatedReach,
    "estiramiento de costado|overhead side stretch" to ExerciseFigure.ReachUp,
    // Lo que junta dos ejercicios, o se hace en algo que ninguna figura enseña
    "estira|stretch|\\by (press|remo|curl|envion|frontal)|\\bcon (press|remo|curl|giro|patada|extension|salto y)|curl con sentadilla|pelota|fitball|bosu|(exercise|stability|swiss) ball|physioball|anillas|\\brings?\\b|suspension|suspended|esquina|landmine" to null,

    // Aeróbico
    "remo ergometro|rowing (machine|stationary)" to ExerciseFigure.Rower,
    "\\bcorrer|running|(outdoor|treadmill) run|esprint|sprint|rodillas altas|high knees" to ExerciseFigure.Run,
    "saltar la cuerda|rope jumping|jump rope" to ExerciseFigure.JumpRope,
    "saltos de tijera|jumping jack" to ExerciseFigure.JumpingJack,
    "burpee" to ExerciseFigure.Burpee,
    "bicicleta reclinada|recumbent" to ExerciseFigure.RecumbentBike,
    "bicicleta (estatica|de aire)|bicycling|(fan|air|stationary) bike" to ExerciseFigure.Bike,
    "eliptica|elliptical" to ExerciseFigure.Elliptical,
    "escaladora|stairmaster|stair (climb|machine)" to ExerciseFigure.Stairs,
    "cuerdas de batalla|battling|battle rope" to ExerciseFigure.BattleRopes,
    "(subir|trepar) la cuerda|rope climb" to ExerciseFigure.RopeClimb,
    "voltear la rueda|tire flip" to ExerciseFigure.TireFlip,
    "golpe.*(suelo|balon)|ball slam" to ExerciseFigure.BallSlam,
    "escaladores|mountain climber" to ExerciseFigure.MountainClimber,
    "salto al cajon|box jump" to ExerciseFigure.BoxJump,

    // Abdomen
    "rueda abdominal|ab (roll|wheel)" to ExerciseFigure.AbWheel,
    "plancha lateral|side (bridge|plank)" to ExerciseFigure.SidePlank,
    "plancha (dorsal|boca arriba)|reverse plank" to null,
    "plancha|\\bplank" to ExerciseFigure.Plank,
    "giros? rusos?.*($CABLE)|($CABLE).*russian" to null,
    "giros? rusos?|russian twist" to ExerciseFigure.RussianTwist,
    "elevacion de (piernas|rodillas).*(colgado|paralelas|a la barra)|hanging (leg|knee|pike)|parallel bars|captain" to ExerciseFigure.HangingRaise,
    "(banco|crunch) declinado|decline (crunch|sit)" to ExerciseFigure.DeclineSitUp,
    "(crunch|abdominales).*($CABLE|$MACHINE|de pie|declinado|bicicleta|cruzado|oblicuo)|(cable|machine|decline|cross|oblique|standing|bicycle).*crunch|crunch machine" to null,
    "elevacion de pierna de lado|side lying leg" to ExerciseFigure.SideLegRaise,
    "elevacion de piernas|leg raise|(abdominales inversos|crunch inverso)|reverse crunch" to ExerciseFigure.LegRaise,
    "navaja|jackknife|v up" to ExerciseFigure.VUp,
    "crunch|abdominales|sit up" to ExerciseFigure.Crunch,
    "superman" to ExerciseFigure.Superman,

    // Pierna
    "sentadilla en la pared|wall sit" to ExerciseFigure.WallSit,
    "sentadilla profunda|deep squat" to ExerciseFigure.SumoSquat,
    "sentadilla sissy|sissy squat" to ExerciseFigure.SissySquat,
    "sentadilla hack con barra|barbell hack" to null,
    "sentadilla hack|hack squat" to ExerciseFigure.HackSquat,
    "zancada cruzada|barbell (jump|side lunge)|sentadilla lateral con barra" to null,
    "(zancada|bulgara|split squat|dividida|lunge).*($SMITH)|($SMITH).*(lunge|split)" to ExerciseFigure.SmithLunge,
    "zancada.*($BARBELL)|($BARBELL).*lunge" to ExerciseFigure.BarbellLunge,
    "zancada.*($DUMBBELL)|($DUMBBELL).*lunge|bulgar|split squat.*dumbbell" to ExerciseFigure.DumbbellLunge,
    "zancada|lunge" to ExerciseFigure.Lunge,
    "subidas? al cajon|step ups?" to ExerciseFigure.StepUp,
    "sentadilla.*($SMITH)|($SMITH).*squat" to ExerciseFigure.SmithSquat,
    "sobre la cabeza.*sentadilla|sentadilla.*sobre la cabeza|overhead squat" to ExerciseFigure.OverheadSquat,
    "sentadilla a una pierna|pistol" to ExerciseFigure.PistolSquat,
    "(sentadilla|squat).*(salto y barra|$DUMBBELL|goblet|kettlebell|zercher|sumo|lateral|jefferson|rodillas|banda|disco|dividida|split)|($DUMBBELL|goblet|kettlebell|zercher|plie|side|split).*squat" to null,
    "sentadilla (sin peso|con salto$|al aire|libre)|(bodyweight|freehand|air).*squat|^jump squat" to ExerciseFigure.AirSquat,
    "sentadilla|squat" to ExerciseFigure.Squat,
    "(talones|gemelos?|calf).*(prensa|press)|leg press calf" to ExerciseFigure.CalfPress,
    "(talones|gemelos?|calf).*(sentad|seated)|seated.*calf" to ExerciseFigure.SeatedCalfRaise,
    "elevacion de (talon|talones|gemelos)\\b|gemelos? (de pie|en|con)|calf raise" to ExerciseFigure.CalfRaise,
    "prensa|leg press" to ExerciseFigure.LegPress,
    "extension de cuadriceps|leg extension" to ExerciseFigure.LegExtension,
    "curl femoral.*(acostado|boca abajo)|lying leg curl" to ExerciseFigure.LyingLegCurl,
    "curl femoral.*banda|band.*hamstring" to null,
    "curl femoral.*sentado|seated leg curl" to ExerciseFigure.SeatedLegCurl,
    "curl (femoral|nordico)|leg curl|ham raise" to null,
    "(abduccion|aduccion).*maquina|thigh (ab|ad)ductor|hip (ab|ad)duction machine" to ExerciseFigure.HipMachine,
    "puente de gluteos a una|(one|single) leg.*bridge" to ExerciseFigure.OneLegBridge,
    "puente de gluteos|glute bridge|lift bridge" to ExerciseFigure.Bridge,
    "peso muerto.*hexagonal|trap bar" to ExerciseFigure.TrapBar,
    "peso muerto.*una pierna|(one|single) leg.*deadlift" to ExerciseFigure.OneLegDeadlift,
    "(peso muerto|deadlift).*($DUMBBELL)|($DUMBBELL).*deadlift" to ExerciseFigure.DumbbellDeadlift,
    "(peso muerto|deadlift).*($SMITH|$MACHINE|kettlebell|$CABLE)|($SMITH|kettlebell|cable).*deadlift" to null,
    "peso muerto (rumano|con piernas)|romanian|stiff leg.*deadlift" to ExerciseFigure.StiffDeadlift,
    "peso muerto sumo|sumo deadlift" to ExerciseFigure.SumoDeadlift,
    "peso muerto|deadlift|rack pull" to ExerciseFigure.Deadlift,

    // Espalda
    "extensiones? de espalda|back extension|hyperextensions" to ExerciseFigure.BackExtension,
    "brazos rectos|pulldown con cuerda|straight arm pulldown" to ExerciseFigure.Pushdown,
    "jalon a una|one arm lat" to null,
    "jalon|pulldown" to ExerciseFigure.Pulldown,
    "perro de muestra|bird dog" to ExerciseFigure.BirdDog,
    "dominadas?.*(asistid|con ayuda|maquina)|assisted pull" to ExerciseFigure.AssistedPullUp,
    "dominadas? supina|chin ups?$" to ExerciseFigure.ChinUp,
    "dominada|pull ?ups?|\\bchins?\\b" to ExerciseFigure.PullUp,
    "remo invertido|inverted row" to ExerciseFigure.BodyRow,
    "remo en t\\b|t bar row" to ExerciseFigure.TBarRow,
    "(remo al menton|upright).*($BARBELL)|($BARBELL).*upright" to ExerciseFigure.UprightRow,
    "pajaros en polea|cable rear delt fly" to ExerciseFigure.CableReverseFly,
    "remo al menton|upright|renegad|deltoides|rear delt|remo a la cara" to null,
    "remo (de rodillas|alto)|high (pulley )?row|kneeling|remo.*de pie|remo.*supported|supported.*row|remo inclinado con apoyo" to null,
    "remo.*sentado.*($CABLE)|remo en polea|seated.*cable.*row|cable rows?" to ExerciseFigure.CableRow,
    "remo.*maquina|leverage.*row$|^machine row" to ExerciseFigure.MachineRow,
    "smith machine.*row|remo.*(apoy|banco|$SMITH|pesa rusa|kettlebell)|(incline|bench|$SMITH|kettlebell).*(row|pull)" to null,
    "remo.*mancuerna|dumbbell.*row" to ExerciseFigure.DumbbellRow,
    "remo.*barra|barbell.*row|bent over rows" to ExerciseFigure.BarbellRow,
    "encogimientos.*con barra|barbell shrug" to ExerciseFigure.BarbellShrug,
    "encogimiento|shrug" to null,

    // Pecho
    "cruce de poleas|crossover" to ExerciseFigure.Crossover,
    "reverse (pec|machine)" to null,
    "fondos en maquina|dip machine|machine dips?" to ExerciseFigure.DipMachine,
    "aperturas en maquina|butterfly|pec deck" to ExerciseFigure.PecDeck,
    "apertura|fly" to null,
    "flexion(es)? (en pino|haciendo el pino)|handstand" to ExerciseFigure.Handstand,
    "flexiones explosivas|plyo|clap" to ExerciseFigure.ClapPushUp,
    "flexiones contra la|wall push" to null,
    "flexiones|push ?ups?" to ExerciseFigure.PushUp,
    "press en el suelo|floor press" to ExerciseFigure.FloorPress,
    "declinad|decline" to null,
    "press inclinado.*($CABLE|$MACHINE|$SMITH)|($CABLE|$MACHINE|$SMITH).*incline|incline.*($CABLE|$MACHINE)" to null,
    "press inclinado.*($DUMBBELL)|incline dumbbell press|incline.*dumbbell.*bench" to ExerciseFigure.InclineDumbbellPress,
    "press inclinado|incline.*press" to ExerciseFigure.InclinePress,
    "press de pecho.*maquina|(leverage|machine).*chest press" to ExerciseFigure.ChestMachine,
    "press (de banca|cerrado|con mancuernas).*(mancuerna|una mano)|press con mancuernas|($DUMBBELL).*bench press|dumbbell press.*close|close grip dumbbell" to ExerciseFigure.DumbbellBenchPress,
    "press de banca.*polea" to null,
    "press de banca|press cerrado|bench press" to ExerciseFigure.BenchPress,

    // Hombro
    "face pull" to ExerciseFigure.FacePull,
    "press cubano|cuban press" to ExerciseFigure.CubanPress,
    "press de hombros a una mano|one arm.*shoulder press" to ExerciseFigure.OneArmPress,
    "agarre neutro.*hombro|hombros? agarre neutro|palms in dumbbell press|neutral grip.*shoulder" to ExerciseFigure.NeutralPress,
    "thruster" to ExerciseFigure.Thruster,
    "dos tiempos|clean and jerk" to ExerciseFigure.Jerk,
    "escapula|scaption" to ExerciseFigure.Scaption,
    "tras nuca|behind (the )?neck|una mano.*press|press.*una mano|one arm.*press|kettlebell.*press|press.*(kettlebell|banda)|band.*press" to null,
    "press (de hombros|militar).*($MACHINE|$SMITH)|($MACHINE|$SMITH).*(shoulder|military).*press" to ExerciseFigure.ShoulderMachine,
    "press.*($CABLE)|cable.*press" to null,
    "press de hombros sentado con barra|seated barbell (shoulder|military)" to ExerciseFigure.SeatedPress,
    "press arnold|arnold|press de hombros|shoulder press|standing.*dumbbell press" to ExerciseFigure.DumbbellPress,
    "press militar sentado" to ExerciseFigure.SeatedPress,
    "press militar|military press|^overhead press|push press|press con impulso" to ExerciseFigure.MilitaryPress,
    "elevacion(es)? lateral(es)? con banda|lateral raise.*bands?|bands? lateral raise" to ExerciseFigure.BandRaise,
    "elevacion(es)? (lateral|frontal).*($CABLE|banda|una mano|acostado|banco)|(cable|bands?|one arm|pulley).*(lateral|front|deltoid)" to null,
    "elevacion(es)? lateral.*cadera" to null,
    "elevacion(es)? lateral|lateral raise" to ExerciseFigure.LateralRaise,
    "elevacion frontal con disco|front plate raise" to ExerciseFigure.PlateRaise,
    "elevacion(es)? frontal|front dumbbell raise" to ExerciseFigure.FrontRaise,

    // Brazo
    "muneca con barra|palms up barbell wrist|^barbell wrist curl" to ExerciseFigure.SeatedWristCurl,
    "muneca|wrist" to ExerciseFigure.WristCurl,
    "predicador en maquina|machine preacher" to ExerciseFigure.PreacherMachine,
    "predicador|preacher" to ExerciseFigure.PreacherCurl,
    "concentrado|concentration" to ExerciseFigure.ConcentrationCurl,
    "arana|spider|arrastrado|drag|cruzado|cross body|curl.*(acostado|boca abajo)|curl.*($CABLE|$MACHINE|cruz)|($CABLE|$MACHINE).*curls?" to null,
    "curl.*inclinado|incline.*curl" to ExerciseFigure.InclineCurl,
    "curl.*($BARBELL|barra z)|(barbell|ez bar).*curl" to ExerciseFigure.BarbellCurl,
    "curl.*($DUMBBELL|martillo|alterno|zottman)|($DUMBBELL|hammer|zottman).*curls?" to ExerciseFigure.DumbbellCurl,
    "fondos en banco|bench dips?" to ExerciseFigure.BenchDip,
    "patada|kickback|acostado en polea|cable lying|press (jm|tate)|jm press|tate press" to null,
    "extension de triceps acostado|lying dumbbell tricep" to ExerciseFigure.LyingExtension,
    "press frances de pie|frances sentado|standing overhead barbell|pullover" to null,
    "press frances|skullcrusher|rompecraneos" to ExerciseFigure.SkullCrusher,
    "extension de triceps.*(sobre la cabeza|a una mano).*polea|(cable|rope).*overhead|triceps.*maquina|machine triceps" to null,
    "(one arm|single arm) cable triceps" to ExerciseFigure.Pushdown,
    "extension de triceps.*(mancuerna|sobre la cabeza)|(standing|one arm).*(dumbbell|triceps?).*extension|dumbbell.*triceps extension" to ExerciseFigure.OverheadExtension,
    "extension de triceps|pushdown" to ExerciseFigure.Pushdown,

    // De una pieza
    "granjero|farmer" to ExerciseFigure.FarmerWalk,
    "(?<!leg )swing|balanceo con" to ExerciseFigure.Swing
).map { (words, figure) -> Regex(words) to figure }

private val accents = Regex("\\p{M}+")
private val breaks = Regex("[^a-z0-9]+")
private val known = java.util.concurrent.ConcurrentHashMap<String, Pair<ExerciseFigure?, Unit>>()

/**
 * La figura de un ejercicio por su nombre, o null si ninguna lo enseña bien: entonces se dibuja lo que trabaja, que nunca engaña.
 * Vale también para los que crea la persona.
 */
fun exerciseFigure(name: String): ExerciseFigure? = known.getOrPut(name) {
    val plain = Normalizer.normalize(name.lowercase(), Normalizer.Form.NFD).replace(accents, "").replace(breaks, " ").trim()
    rules.firstOrNull { (words) -> words.containsMatchIn(plain) }?.second to Unit
}.first
