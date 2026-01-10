package com.schwarckstudio.lionfitness.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.schwarckstudio.lionfitness.navigation.LocalNavController

data class TopBarMenuItem(
    val text: String,
    val onClick: () -> Unit,
    val color: Color = Color.Black
)

@Stable
class TopBarState {
    var variant by mutableStateOf(TopBarVariant.Home)
    var title by mutableStateOf("")
    var subtitle by mutableStateOf<String?>(null)
    var showUserSubtitle by mutableStateOf(false)
    var userName by mutableStateOf("Alan")
    var duration by mutableStateOf("00:00")
    var heartRate by mutableStateOf("0")
    var onBackClick by mutableStateOf<(() -> Unit)?>(null)
    var onMenuClick by mutableStateOf<(() -> Unit)?>(null)
    var onActionClick by mutableStateOf<(() -> Unit)?>(null)
    var onSearchClick by mutableStateOf<(() -> Unit)?>(null) // Added
    var isVisible by mutableStateOf(true)
    var menuItems by mutableStateOf<List<TopBarMenuItem>>(emptyList())
    var rightIcon by mutableStateOf<Int?>(null)
    var rightIconVector by mutableStateOf<androidx.compose.ui.graphics.vector.ImageVector?>(null)
    var profilePicture by mutableStateOf<Any?>(null)

    fun update(
        variant: TopBarVariant,
        title: String = "",
        subtitle: String? = null,
        showUserSubtitle: Boolean = false,
        userName: String = "Alan",
        duration: String = "00:00",
        heartRate: String = "0",
        onBackClick: (() -> Unit)? = null,
        onMenuClick: (() -> Unit)? = null,
        onActionClick: (() -> Unit)? = null,
        onSearchClick: (() -> Unit)? = null,
        isVisible: Boolean = true,
        menuItems: List<TopBarMenuItem> = emptyList(),
        rightIcon: Int? = null,
        rightIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
        profilePicture: Any? = null
    ) {
        this.variant = variant
        this.title = title
        this.subtitle = subtitle
        this.showUserSubtitle = showUserSubtitle
        this.userName = userName
        this.duration = duration
        this.heartRate = heartRate
        this.onBackClick = onBackClick
        this.onMenuClick = onMenuClick
        this.onActionClick = onActionClick
        this.onSearchClick = onSearchClick
        this.isVisible = isVisible
        this.menuItems = menuItems
        this.rightIcon = rightIcon
        this.rightIconVector = rightIconVector
        this.profilePicture = profilePicture
    }

    fun hide() {
        this.isVisible = false
    }
}


val LocalTopBarState = staticCompositionLocalOf<TopBarState> {
    error("No TopBarState provided")
}

@Composable
fun ConfigureTopBar(
    variant: TopBarVariant = TopBarVariant.Standard,
    title: String = "",
    subtitle: String? = null,
    showUserSubtitle: Boolean = false,
    userName: String = "Alan",
    duration: String = "00:00",
    heartRate: String = "0",
    rightIcon: Int? = null,
    rightIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
    profilePicture: Any? = null,
    menuItems: List<TopBarMenuItem> = emptyList(),
    onActionClick: (() -> Unit)? = null,
    onSearchClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    isVisible: Boolean = true
) {
    val topBarState = LocalTopBarState.current
    // Retrieve NavController safely if possible, or assume it exists since provided in App
    val navController = LocalNavController.current
    
    // Auto-resolve back click
    val resolvedOnBackClick = onBackClick ?: { 
        // Only if variant implies back button
        if (variant == TopBarVariant.Detail || variant == TopBarVariant.Edit) {
             navController?.popBackStack()
        }
    }
    
    SafeTopBarUpdate {
        update(
            variant = variant,
            title = title,
            subtitle = subtitle,
            showUserSubtitle = showUserSubtitle,
            userName = userName,
            duration = duration,
            heartRate = heartRate,
            onBackClick = resolvedOnBackClick, 
            onMenuClick = onMenuClick,
            onActionClick = onActionClick,
            onSearchClick = onSearchClick,
            isVisible = isVisible,
            menuItems = menuItems,
            rightIcon = rightIcon,
            rightIconVector = rightIconVector,
            profilePicture = profilePicture
        )
    }
}


@Composable

fun SafeTopBarUpdate(
    updateBlock: TopBarState.() -> Unit
) {
    val topBarState = LocalTopBarState.current
    
    // Modificado a SideEffect para asegurar actualización síncrona con cada recomposición exitosa.
    // Esto evita el retraso de un frame que introduce LaunchedEffect y soluciona el problema de "lentitud" 
    // al navegar rápido. Como TopBarState usa mutableStateOf, las asignaciones redundantes son baratas.
    androidx.compose.runtime.SideEffect {
        topBarState.updateBlock()
    }
    
    // Alternativa: SideEffect para actualización síncrona en cada recomposición si fuera necesario,
    // pero LaunchedEffect(Unit) suele ser suficiente y más eficiente para configuración única por pantalla.
}
