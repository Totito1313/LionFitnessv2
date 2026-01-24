package com.schwarckstudio.lionfitness.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.schwarckstudio.lionfitness.R

/**
 * LionIcons - Icons for routine/program customization
 * Loaded from Android Vector Drawable resources (24x24dp normalized)
 * Total icons: 150
 */
object LionIcons {

    /**
     * Map of icon keys to drawable resource IDs
     */
    private val iconDrawableMap: Map<String, Int> = mapOf(
        "ICON_1278" to R.drawable.ic_lion_1278,
        "ICON_1279" to R.drawable.ic_lion_1279,
        "ICON_1280" to R.drawable.ic_lion_1280,
        "ICON_1281" to R.drawable.ic_lion_1281,
        "ICON_1282" to R.drawable.ic_lion_1282,
        "ICON_1283" to R.drawable.ic_lion_1283,
        "ICON_1284" to R.drawable.ic_lion_1284,
        "ICON_1286" to R.drawable.ic_lion_1286,
        "ICON_1287" to R.drawable.ic_lion_1287,
        "ICON_1288" to R.drawable.ic_lion_1288,
        "ICON_1291" to R.drawable.ic_lion_1291,
        "ICON_1292" to R.drawable.ic_lion_1292,
        "ICON_1294" to R.drawable.ic_lion_1294,
        "ICON_1295" to R.drawable.ic_lion_1295,
        "ICON_1296" to R.drawable.ic_lion_1296,
        "ICON_1297" to R.drawable.ic_lion_1297,
        "ICON_1298" to R.drawable.ic_lion_1298,
        "ICON_1299" to R.drawable.ic_lion_1299,
        "ICON_1300" to R.drawable.ic_lion_1300,
        "ICON_1301" to R.drawable.ic_lion_1301,
        "ICON_1302" to R.drawable.ic_lion_1302,
        "ICON_1303" to R.drawable.ic_lion_1303,
        "ICON_1304" to R.drawable.ic_lion_1304,
        "ICON_1305" to R.drawable.ic_lion_1305,
        "ICON_1306" to R.drawable.ic_lion_1306,
        "ICON_1307" to R.drawable.ic_lion_1307,
        "ICON_1309" to R.drawable.ic_lion_1309,
        "ICON_1310" to R.drawable.ic_lion_1310,
        "ICON_1311" to R.drawable.ic_lion_1311,
        "ICON_1312" to R.drawable.ic_lion_1312,
        "ICON_1313" to R.drawable.ic_lion_1313,
        "ICON_1314" to R.drawable.ic_lion_1314,
        "ICON_1315" to R.drawable.ic_lion_1315,
        "ICON_1316" to R.drawable.ic_lion_1316,
        "ICON_1317" to R.drawable.ic_lion_1317,
        "ICON_1318" to R.drawable.ic_lion_1318,
        "ICON_1319" to R.drawable.ic_lion_1319,
        "ICON_1320" to R.drawable.ic_lion_1320,
        "ICON_1321" to R.drawable.ic_lion_1321,
        "ICON_1322" to R.drawable.ic_lion_1322,
        "ICON_1323" to R.drawable.ic_lion_1323,
        "ICON_1324" to R.drawable.ic_lion_1324,
        "ICON_1325" to R.drawable.ic_lion_1325,
        "ICON_1326" to R.drawable.ic_lion_1326,
        "ICON_1327" to R.drawable.ic_lion_1327,
        "ICON_1328" to R.drawable.ic_lion_1328,
        "ICON_1329" to R.drawable.ic_lion_1329,
        "ICON_1330" to R.drawable.ic_lion_1330,
        "ICON_1331" to R.drawable.ic_lion_1331,
        "ICON_1332" to R.drawable.ic_lion_1332,
        "ICON_1333" to R.drawable.ic_lion_1333,
        "ICON_1334" to R.drawable.ic_lion_1334,
        "ICON_1335" to R.drawable.ic_lion_1335,
        "ICON_1336" to R.drawable.ic_lion_1336,
        "ICON_1337" to R.drawable.ic_lion_1337,
        "ICON_1338" to R.drawable.ic_lion_1338,
        "ICON_1339" to R.drawable.ic_lion_1339,
        "ICON_1340" to R.drawable.ic_lion_1340,
        "ICON_1341" to R.drawable.ic_lion_1341,
        "ICON_1342" to R.drawable.ic_lion_1342,
        "ICON_1343" to R.drawable.ic_lion_1343,
        "ICON_1344" to R.drawable.ic_lion_1344,
        "ICON_1345" to R.drawable.ic_lion_1345,
        "ICON_1346" to R.drawable.ic_lion_1346,
        "ICON_1347" to R.drawable.ic_lion_1347,
        "ICON_1348" to R.drawable.ic_lion_1348,
        "ICON_1349" to R.drawable.ic_lion_1349,
        "ICON_1350" to R.drawable.ic_lion_1350,
        "ICON_1351" to R.drawable.ic_lion_1351,
        "ICON_1352" to R.drawable.ic_lion_1352,
        "ICON_1353" to R.drawable.ic_lion_1353,
        "ICON_1354" to R.drawable.ic_lion_1354,
        "ICON_1355" to R.drawable.ic_lion_1355,
        "ICON_1356" to R.drawable.ic_lion_1356,
        "ICON_1357" to R.drawable.ic_lion_1357,
        "ICON_1358" to R.drawable.ic_lion_1358,
        "ICON_1359" to R.drawable.ic_lion_1359,
        "ICON_1360" to R.drawable.ic_lion_1360,
        "ICON_1361" to R.drawable.ic_lion_1361,
        "ICON_1362" to R.drawable.ic_lion_1362,
        "ICON_1363" to R.drawable.ic_lion_1363,
        "ICON_1364" to R.drawable.ic_lion_1364,
        "ICON_1365" to R.drawable.ic_lion_1365,
        "ICON_1366" to R.drawable.ic_lion_1366,
        "ICON_1367" to R.drawable.ic_lion_1367,
        "ICON_1368" to R.drawable.ic_lion_1368,
        "ICON_1369" to R.drawable.ic_lion_1369,
        "ICON_1370" to R.drawable.ic_lion_1370,
        "ICON_1371" to R.drawable.ic_lion_1371,
        "ICON_1372" to R.drawable.ic_lion_1372,
        "ICON_1373" to R.drawable.ic_lion_1373,
        "ICON_1374" to R.drawable.ic_lion_1374,
        "ICON_1375" to R.drawable.ic_lion_1375,
        "ICON_1376" to R.drawable.ic_lion_1376,
        "ICON_1377" to R.drawable.ic_lion_1377,
        "ICON_1378" to R.drawable.ic_lion_1378,
        "ICON_1379" to R.drawable.ic_lion_1379,
        "ICON_1380" to R.drawable.ic_lion_1380,
        "ICON_1381" to R.drawable.ic_lion_1381,
        "ICON_1382" to R.drawable.ic_lion_1382,
        "ICON_1383" to R.drawable.ic_lion_1383,
        "ICON_1384" to R.drawable.ic_lion_1384,
        "ICON_1385" to R.drawable.ic_lion_1385,
        "ICON_1386" to R.drawable.ic_lion_1386,
        "ICON_1387" to R.drawable.ic_lion_1387,
        "ICON_1388" to R.drawable.ic_lion_1388,
        "ICON_1389" to R.drawable.ic_lion_1389,
        "ICON_1390" to R.drawable.ic_lion_1390,
        "ICON_1391" to R.drawable.ic_lion_1391,
        "ICON_1392" to R.drawable.ic_lion_1392,
        "ICON_1393" to R.drawable.ic_lion_1393,
        "ICON_1394" to R.drawable.ic_lion_1394,
        "ICON_1395" to R.drawable.ic_lion_1395,
        "ICON_1396" to R.drawable.ic_lion_1396,
        "ICON_1397" to R.drawable.ic_lion_1397,
        "ICON_1398" to R.drawable.ic_lion_1398,
        "ICON_1399" to R.drawable.ic_lion_1399,
        "ICON_1400" to R.drawable.ic_lion_1400,
        "ICON_1401" to R.drawable.ic_lion_1401,
        "ICON_1402" to R.drawable.ic_lion_1402,
        "ICON_1403" to R.drawable.ic_lion_1403,
        "ICON_1404" to R.drawable.ic_lion_1404,
        "ICON_1405" to R.drawable.ic_lion_1405,
        "ICON_1406" to R.drawable.ic_lion_1406,
        "ICON_1407" to R.drawable.ic_lion_1407,
        "ICON_1408" to R.drawable.ic_lion_1408,
        "ICON_1409" to R.drawable.ic_lion_1409,
        "ICON_1410" to R.drawable.ic_lion_1410,
        "ICON_1411" to R.drawable.ic_lion_1411,
        "ICON_1412" to R.drawable.ic_lion_1412,
        "ICON_1413" to R.drawable.ic_lion_1413,
        "ICON_1414" to R.drawable.ic_lion_1414,
        "ICON_1415" to R.drawable.ic_lion_1415,
        "ICON_1416" to R.drawable.ic_lion_1416,
        "ICON_1417" to R.drawable.ic_lion_1417,
        "ICON_1418" to R.drawable.ic_lion_1418,
        "ICON_1419" to R.drawable.ic_lion_1419,
        "ICON_1420" to R.drawable.ic_lion_1420,
        "ICON_1421" to R.drawable.ic_lion_1421,
        "ICON_1422" to R.drawable.ic_lion_1422,
        "ICON_1423" to R.drawable.ic_lion_1423,
        "ICON_1424" to R.drawable.ic_lion_1424,
        "ICON_1425" to R.drawable.ic_lion_1425,
        "ICON_1426" to R.drawable.ic_lion_1426,
        "ICON_1427" to R.drawable.ic_lion_1427,
        "ICON_1428" to R.drawable.ic_lion_1428,
        "ICON_1429" to R.drawable.ic_lion_1429,
        "ICON_1430" to R.drawable.ic_lion_1430,
        "ICON_1431" to R.drawable.ic_lion_1431,
        "ICON_1432" to R.drawable.ic_lion_1432
    )

    /**
     * Get a drawable resource ID by its key
     */
    fun getDrawableResId(key: String): Int? = iconDrawableMap[key]

    /**
     * Get an ImageVector by its key (must be called from @Composable context)
     */
    @Composable
    fun getIcon(key: String): ImageVector? {
        val resId = iconDrawableMap[key] ?: return null
        return ImageVector.vectorResource(id = resId)
    }

    /**
     * Get all available icon keys
     */
    fun getAllKeys(): List<String> = iconDrawableMap.keys.toList()

    /**
     * Get all icons as key-resId pairs for the picker
     */
    fun getAllIconResIds(): List<Pair<String, Int>> = iconDrawableMap.entries.map { it.key to it.value }
}
