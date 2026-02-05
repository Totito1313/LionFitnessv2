package com.schwarckstudio.lionfitness.ui.components.navigation

import androidx.compose.material3.ripple
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeChild
import dev.chrisbanes.haze.HazeTint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalDensity

import com.schwarckstudio.lionfitness.R
import com.schwarckstudio.lionfitness.ui.theme.LionTheme
import com.schwarckstudio.lionfitness.ui.theme.SamsungIcons
import com.schwarckstudio.lionfitness.ui.components.common.LionDropdownMenuItem
import com.schwarckstudio.lionfitness.ui.components.common.DeviceChip
import com.schwarckstudio.lionfitness.ui.components.common.MetricChip
import com.schwarckstudio.lionfitness.ui.components.common.TrainingStatusChip

/**
 * ============================================================================================
 * TopBar.kt
 * ============================================================================================
 * Este archivo contiene la implementación de la barra superior (TopBar) de la aplicación.
 * Maneja diferentes variantes (Home, Standard, Detail, Edit, ActiveTraining) y sus transiciones.
 * Utiliza efectos de desenfoque (Glassmorphism) y animaciones fluidas estilo iOS/OneUI.
 *
 * Colores Principales usados:
 * - LionTheme.colors.Background: Para el degradado de fondo que se mezcla.
 * - LionTheme.colors.GlassBackground: Para los efectos de cristal esmerilado.
 * - LionTheme.colors.TextPrimary: Para iconos y textos principales.
 * - LionTheme.colors.ShadowColor: Para las sombras suaves.
 * ============================================================================================
 */

// Define las variantes posibles de la barra superior
enum class TopBarVariant {
    None,            // Barra oculta
    Home,            // Variante principal con saludo (Home Screen)
    Standard,        // Título + (Menu y/o Acciones/Búsqueda) - Usado en secciones generales
    Detail,          // Botón Atrás + Título + (Menu y/o Acciones) - Usado en detalles de rutina
    Edit,            // Botón Atrás + Título + Guardar/Acción - Usado en edición
    ActiveTraining,   // Variante especial duraante el entrenamiento (chips, tiempo, ppm)
    CreateRoutine    // Variante para crear rutina (Titulo + Boton Guardar + Close)
}

// Clase de datos privada para mapear el estado externo a un estado UI interno más simple
private data class TopBarUiState(
    val variant: TopBarVariant,
    val title: String,
    val subtitle: String?,
    val userName: String?,
    val profilePicture: Any?,
    val rightIcon: Int?,
    val rightIconVector: androidx.compose.ui.graphics.vector.ImageVector?,
    val hasMenu: Boolean,
    val hasSearch: Boolean,
    val duration: String,
    val heartRate: String,
    val onBackClick: (() -> Unit)?,
    val onMenuClick: (() -> Unit)?,
    val onActionClick: (() -> Unit)?,
    val onSearchClick: (() -> Unit)?,
    val onFilterClick: (() -> Unit)?,
    val scrollOffset: Float
)

/**
 * Componente Principal TopBar
 * Decide qué mostrar basándose en el [state] proporcionado.
 * 
 * @param state Estado mutable que controla la variante, título y acciones.
 * @param modifier Modificador para el contenedor raíz.
 * @param hazeState Estado para el efecto de desenfoque (blur) compartido con el contenido scrolleable.
 */
@Composable
fun TopBar(
    state: TopBarState,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null
) {
    // Si no es visible o la variante es None, no renderizamos nada.
    if (!state.isVisible || state.variant == TopBarVariant.None) return

    // Estado local para mostrar/ocultar el menú desplegable (dropdown)
    var showMenu by remember { mutableStateOf(false) }

    // Transformamos el estado externo a nuestro estado UI inmutable
    val uiState = TopBarUiState(
        variant = state.variant,
        title = state.title,
        subtitle = state.subtitle,
        userName = state.userName,
        profilePicture = state.profilePicture,
        rightIcon = state.rightIcon,
        rightIconVector = state.rightIconVector,
        hasMenu = state.menuItems.isNotEmpty() || state.onMenuClick != null,
        hasSearch = state.onSearchClick != null,
        duration = state.duration,
        heartRate = state.heartRate,
        onBackClick = state.onBackClick,
        onMenuClick = state.onMenuClick,
        onActionClick = state.onActionClick,
        onSearchClick = state.onSearchClick,
        onFilterClick = state.onFilterClick,
        scrollOffset = state.scrollOffset
    )

    // =====================================================================
    // LÓGICA DE ACCIONES IZQUIERDA (Left Actions)
    // =====================================================================
    // Determinamos qué botón mostrar a la izquierda (Atrás, Menú o Nada) según la variante.
    val leftActionState: LeftActionState = when (uiState.variant) {
        TopBarVariant.Detail, TopBarVariant.Edit, TopBarVariant.ActiveTraining -> {
            // En estas pantallas, mostramos Back si hay acción de atrás definida
            if (uiState.onBackClick != null) LeftActionState.Back(uiState.onBackClick)
            else LeftActionState.None
        }
        TopBarVariant.CreateRoutine -> {
            // En CreateRoutine, el botón izquierdo es usualmente CERRAR (X)
            if (uiState.onBackClick != null) LeftActionState.Close(uiState.onBackClick)
            else LeftActionState.None
        }
        TopBarVariant.Home, TopBarVariant.Standard -> {
             // En Home/Standard, mostramos Menú si hay items de menú
             // FIX: Only show Left Menu Trigger if onMenuClick is explicitly provided.
             // Presence of menuItems alone should NOT trigger the left button (it triggers the Right Overflow).
             if (uiState.onMenuClick != null) {
                 val onMenuAction = {
                     if (state.menuItems.isNotEmpty()) showMenu = true // Abre dropdown local
                     else uiState.onMenuClick?.invoke() // O ejecuta acción externa
                     Unit
                 }
                 LeftActionState.Menu(onMenuAction)
             }
             else LeftActionState.None
        }
        else -> LeftActionState.None
    }

    // Animación del padding izquierdo para el título.
    // Si aparece un botón a la izquierda (ej. Atrás), el título se empuja a la derecha (60.dp).
    val paddingStart by animateDpAsState(
        targetValue = if (leftActionState is LeftActionState.None) 0.dp else 60.dp, 
        label = "StartPadding",
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
    )

    // =====================================================================
    // LÓGICA DE ACCIONES DERECHA (Right Actions)
    // =====================================================================
    // Determinamos qué botones mostrar a la derecha (Buscar, Acción, Grupo) según la variante.
    val rightActionState: RightActionState = when (uiState.variant) {
        TopBarVariant.Home -> {
            // En Home, solemos mostrar la foto de perfil o un botón de opción
            if (uiState.onActionClick != null) {
                RightActionState.Multiple(
                    listOf(
                        RightActionItem(
                            type = ActionType.Other,
                            onClick = uiState.onActionClick,
                            icon = {
                                 if (uiState.profilePicture != null) {
                                     Icon(painter = painterResource(id = R.drawable.ic_samsung_more), contentDescription = null, tint = LionTheme.colors.TextPrimary)
                                 } else if (uiState.rightIcon != null) {
                                     Icon(painter = painterResource(id = uiState.rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                                 } else {
                                     Icon(imageVector = SamsungIcons.More, contentDescription = null, tint = LionTheme.colors.TextPrimary)
                                 }
                            },
                            iconKey = uiState.profilePicture ?: uiState.rightIcon ?: "home_more"
                        )
                    )
                )
            } else RightActionState.None
        }
        TopBarVariant.Standard -> {
            val actions = mutableListOf<RightActionItem>()
            
            // 1. Search (Leftmost)
            if (uiState.hasSearch) {
                actions.add(
                    RightActionItem(
                        type = ActionType.Search,
                        onClick = uiState.onSearchClick!!,
                        icon = { Icon(painter = painterResource(id = R.drawable.ic_samsung_search), contentDescription = stringResource(R.string.content_desc_search), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary) },
                        iconKey = "search"
                    )
                )
            }
            
            // 2. Filter (Middle)
            if (uiState.onFilterClick != null) {
                 actions.add(
                    RightActionItem(
                        type = ActionType.Filter,
                        onClick = uiState.onFilterClick,
                        icon = { Icon(painter = painterResource(id = R.drawable.ic_samsung_filter), contentDescription = stringResource(R.string.content_desc_filter), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary) },
                        iconKey = "filter"
                    )
                )
            }
            
            // 3. Action (Rightmost)
            if (uiState.onActionClick != null) {
                actions.add(
                    RightActionItem(
                        type = ActionType.Other,
                        onClick = uiState.onActionClick!!,
                        icon = {
                             if (uiState.rightIcon != null) {
                                  Icon(painter = painterResource(id = uiState.rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                             } else if (uiState.rightIconVector != null) {
                                  Icon(imageVector = uiState.rightIconVector, contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                             } else {
                                  Icon(imageVector = SamsungIcons.More, contentDescription = stringResource(R.string.content_desc_more), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                             }
                        },
                        iconKey = uiState.rightIcon ?: uiState.rightIconVector ?: "standard_more"
                    )
                )
            }

            // 4. Overflow Menu (Rightmost)
            // Ensure we add a 'More' button if there are menu items to show
            if (state.menuItems.isNotEmpty()) {
                actions.add(
                    RightActionItem(
                        type = ActionType.Other,
                        onClick = { showMenu = true },
                        icon = { 
                            Icon(
                                imageVector = SamsungIcons.More, 
                                contentDescription = stringResource(R.string.content_desc_more), 
                                modifier = Modifier.size(24.dp), 
                                tint = LionTheme.colors.TextPrimary
                            ) 
                        },
                        iconKey = "standard_more"
                    )
                )
            }

            if (actions.isNotEmpty()) RightActionState.Multiple(actions) else RightActionState.None
        }
        TopBarVariant.Detail -> {
             // Similar logic for Detail
             val actions = mutableListOf<RightActionItem>()
             
             // Secondary menu action (usually "More")
             // Secondary menu action (usually "More")
             // Secondary menu action (usually "More") 
             // Note: We always add this for Detail variant to ensure the button is visible.
             // Access control to the menu is handled by the onClick logic (showing menu only if items exist).
             
             if (uiState.onActionClick != null) {
                  actions.add(
                      RightActionItem(
                          type = ActionType.Other,
                          onClick = uiState.onActionClick,
                          icon = { 
                              if (uiState.rightIcon != null) Icon(painter = painterResource(id = uiState.rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                              else Icon(painter = painterResource(id = R.drawable.ic_samsung_check), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                          },
                          iconKey = uiState.rightIcon ?: "detail_check"
                      )
                  )
             }
             
             actions.add(
                 RightActionItem(
                    type = ActionType.Other,
                    onClick = {
                        if (state.menuItems.isNotEmpty()) showMenu = true
                        else uiState.onMenuClick?.invoke()
                    },
                    icon = { Icon(imageVector = SamsungIcons.More, contentDescription = stringResource(R.string.content_desc_more), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary) },
                    iconKey = "detail_more"
                 )
             )
             
             if (actions.isNotEmpty()) RightActionState.Multiple(actions) else RightActionState.None
        }
        TopBarVariant.Edit, TopBarVariant.ActiveTraining, TopBarVariant.CreateRoutine -> {
            if (uiState.onActionClick != null) {
                 RightActionState.Multiple(
                    listOf(
                        RightActionItem(
                            type = ActionType.Other,
                            onClick = uiState.onActionClick,
                            icon = {
                                if (uiState.rightIcon != null) {
                                     Icon(painter = painterResource(id = uiState.rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                                } else if (uiState.rightIconVector != null) {
                                     Icon(imageVector = uiState.rightIconVector, contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                                } else {
                                     if (uiState.variant == TopBarVariant.CreateRoutine) {
                                          Icon(imageVector = androidx.compose.material.icons.Icons.Filled.Save, contentDescription = stringResource(R.string.content_desc_save), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                                     } else {
                                          Icon(painter = painterResource(id = R.drawable.ic_samsung_check), contentDescription = null, modifier = Modifier.size(24.dp), tint = Color.Unspecified)
                                     }
                                }
                            },
                            iconKey = uiState.rightIcon ?: uiState.rightIconVector ?: if (uiState.variant == TopBarVariant.CreateRoutine) "save_floppy" else "edit_check" 
                        )
                    )
                )
            } else RightActionState.None
        }
        else -> RightActionState.None
    }

    // =====================================================================
    // RENDERIZADO DEL CONTENEDOR PRINCIPAL
    // =====================================================================
    Box(modifier = modifier.fillMaxWidth().graphicsLayer(clip = false)) {
        
        // 1. ANIMATED CONTENT (HEADERS)
        // Este bloque anima el cambio entre diferentes títulos y fondos.
        AnimatedContent(
            targetState = uiState,
            contentKey = { it.variant },
            modifier = Modifier
                .graphicsLayer(clip = false), // Evita recortar sombras
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "TopBarTransition"
        ) { targetState ->
            // Renderiza el Header correspondiente según la variante
            when (targetState.variant) {
                TopBarVariant.None -> {} 
                
                TopBarVariant.Home -> GradientHeader(
                    title = stringResource(R.string.nav_home),
                    userName = targetState.userName,
                    showUserSubtitle = true,
                    profilePicture = null,
                    onMenuClick = null, // Manejado por el overlay LeftActions
                    onActionClick = null, // Manejado por el overlay RightActions

                    startPadding = paddingStart,
                    hazeState = hazeState,
                    scrollOffset = targetState.scrollOffset
                )

                TopBarVariant.Standard -> StandardHeader(
                    title = targetState.title,
                    subtitle = targetState.subtitle,
                    hasSearch = false, // Manejado por overlay
                    onSearchClick = null,
                    hasMenu = false, // Manejado por overlay
                    onMenuClick = null, 
                    onActionClick = null, // Manejado por overlay
                    rightIcon = null,
                    rightIconVector = null,
                    profilePicture = null,
                    startPadding = paddingStart,

                    hazeState = hazeState,
                    scrollOffset = targetState.scrollOffset
                )

                TopBarVariant.Detail -> DetailHeader(
                    title = targetState.title,
                    subtitle = targetState.subtitle,
                    onBackClick = null, // Manejado por overlay
                    onMenuClick = null, // Manejado por overlay
                    onActionClick = null, // Manejado por overlay
                    rightIcon = null,
                    rightIconVector = null,
                    startPadding = paddingStart
                )

                TopBarVariant.Edit -> EditHeader(
                    title = targetState.title,
                    onBackClick = null, // Manejado por overlay
                    onActionClick = null, // Manejado por overlay
                    startPadding = paddingStart,
                    hazeState = hazeState
                )

                TopBarVariant.ActiveTraining -> ActiveTrainingHeader(
                    title = targetState.title,
                    duration = targetState.duration,
                    heartRate = targetState.heartRate,
                    onBackClick = null, // Manejado por overlay
                    onActionClick = null, // Manejado por overlay
                    startPadding = paddingStart,
                    hazeState = hazeState,
                    scrollOffset = targetState.scrollOffset // Forgot this in previous add, check signature
                )

                TopBarVariant.CreateRoutine -> EditHeader( // Podemos reusar EditHeader o crear uno simple
                    title = targetState.title,
                    onBackClick = null,
                    onActionClick = null,
                    startPadding = paddingStart, // Padding is 60.dp if Left Action is present
                    hazeState = hazeState
                )
            }
        }
        
        // 2. OVERLAY LEFT ACTIONS (Botones flotantes izquierda)
        // Se dibuja ENCIMA del header (zIndex 1f) para animar independientemente.
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .zIndex(1f)
                .padding(start = 16.dp)
                .graphicsLayer(clip = false)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 7.dp)
        ) {
            AnimatedLeftActions(state = leftActionState, hazeState = hazeState, scrollOffset = uiState.scrollOffset)
        }

        // 3. OVERLAY RIGHT ACTIONS
        // Manejamos 'CreateRoutine' de forma especial para el botón "Guardar" (Pill Shape con Texto)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 18.dp)
                .graphicsLayer(clip = false)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 7.dp) 
        ) {
            AnimatedRightActions(state = rightActionState, hazeState = hazeState, scrollOffset = uiState.scrollOffset)
        }

        // 4. CUSTOM DROPDOWN MENU
        // Posicionado manualmente para cubrir el botón More
        if (state.menuItems.isNotEmpty()) {
            
            // Backdrop
            AnimatedVisibility(
                visible = showMenu,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.zIndex(100f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { showMenu = false }
                )
            }
            
            // Menu
            AnimatedVisibility(
                visible = showMenu,
                enter = fadeIn(animationSpec = tween(durationMillis = 150)) + 
                        scaleIn(
                            initialScale = 0.5f,
                            transformOrigin = TransformOrigin(1f, 0f),
                            animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
                        ),
                exit = fadeOut(animationSpec = tween(durationMillis = 100)) + 
                       scaleOut(
                           targetScale = 0.5f,
                           transformOrigin = TransformOrigin(1f, 0f),
                           animationSpec = tween(durationMillis = 100)
                       ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .zIndex(101f)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(end = 16.dp)
                    .offset(y = (6).dp)
            ) {
                androidx.compose.material3.Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = LionTheme.colors.SurfaceVariant,
                    shadowElevation = 8.dp,
                    modifier = Modifier.width(160.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        val defaultIconColor = LionTheme.colors.TextSecondary
                        state.menuItems.forEach { item ->
                            LionDropdownMenuItem(
                                text = item.text,
                                icon = item.icon,
                                textColor = item.color,
                                iconColor = if (item.color != androidx.compose.ui.graphics.Color.Unspecified) item.color else defaultIconColor,
                                onClick = {
                                    showMenu = false
                                    item.onClick()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// DEFINICIÓN DE TIPOS Y ESTADOS PARA ACCIONES
// =====================================================================
private enum class ActionType { Search, Filter, Other }

private sealed interface LeftActionState {
    data object None : LeftActionState
    data class Back(val onClick: () -> Unit) : LeftActionState
    data class Menu(val onClick: () -> Unit) : LeftActionState
    data class Close(val onClick: () -> Unit) : LeftActionState
}

// Componente que anima la aparición/desaparición de los botones izquierdos
@Composable
private fun AnimatedLeftActions(
    state: LeftActionState,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    val isVisible = state !is LeftActionState.None
    
    // Translation from Scroll (Parallax + Move Up)
    val scrollTranslationY = remember(scrollOffset) { 
        -(scrollOffset * 0.5f).coerceIn(0f, 200f) 
    }
    
    // Fade out from Scroll
    val scrollAlpha = remember(scrollOffset) {
         (1f - (scrollOffset / 300f)).coerceIn(0f, 1f)
    }

    // Animación de desplazamiento lateral (entra desde -20dp)
    val offsetX by animateDpAsState(
        targetValue = if (isVisible) 0.dp else (-20).dp,
        label = "LeftActionOffset",
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
    )

    // Animación de opacidad (Combine structural alpha with scroll alpha)
    val structuralAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        label = "LeftActionAlpha",
        animationSpec = tween(200)
    )
    
    val finalAlpha = structuralAlpha * scrollAlpha
    
    if (!isVisible && structuralAlpha == 0f) return

    val shadowPadding = 40.dp 
    
    Box(
        modifier = modifier
            .offset(x = offsetX - shadowPadding, y = -shadowPadding) // Static Offset
            .graphicsLayer {
                translationY = scrollTranslationY // Pixel Translation
                alpha = finalAlpha
                clip = false
            } 
            .layout { measurable, constraints ->
                // Infleta el tamaño para que la sombra no se corte
                val paddingPx = shadowPadding.roundToPx()
                val placeable = measurable.measure(constraints)
                layout(placeable.width + paddingPx * 2, placeable.height + paddingPx * 2) {
                    placeable.place(paddingPx, paddingPx)
                }
            }
    ) {
         // Renderiza el botón GlassButton correspondiente (Atrás o Menú)
         when (state) {
             is LeftActionState.Back -> {
                 GlassButton(onClick = state.onClick, hazeState = hazeState) {
                    Icon(painter = painterResource(id = R.drawable.ic_samsung_back), contentDescription = stringResource(R.string.content_desc_back), tint = LionTheme.colors.TextPrimary)
                 }
             }
              is LeftActionState.Menu -> {
                  GlassButton(onClick = state.onClick, hazeState = hazeState) {
                      Icon(painter = painterResource(id = R.drawable.ic_samsung_menu), contentDescription = stringResource(R.string.content_desc_menu), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                  }
              }
              is LeftActionState.Close -> {
                  GlassButton(onClick = state.onClick, hazeState = hazeState) {
                      Icon(imageVector = Icons.Default.Close, contentDescription = stringResource(R.string.content_desc_close), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                  }
              }
              is LeftActionState.None -> {}
         }
    }
}

private data class RightActionItem(
    val type: ActionType,
    val onClick: () -> Unit,
    val icon: @Composable () -> Unit,
    val iconKey: Any? = null
)

private sealed interface RightActionState {
    data object None : RightActionState
    data class Multiple(val actions: List<RightActionItem>) : RightActionState
}

// Componente que anima y gestiona el contenedor de botones derechos (puede expandirse para mostrar N botones)
@Composable
private fun AnimatedRightActions(
    state: RightActionState,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f,
    modifier: Modifier = Modifier
) {
    val items = if (state is RightActionState.Multiple) state.actions else emptyList()
    val count = items.size
    
    // Translation from Scroll
    val scrollTranslationY = remember(scrollOffset) { 
        -(scrollOffset * 0.5f).coerceIn(0f, 200f) 
    }
    
    // Fade out from Scroll
    val scrollAlpha = remember(scrollOffset) {
         (1f - (scrollOffset / 300f)).coerceIn(0f, 1f)
    }

    // Anima el ancho total
    val totalWidth by animateDpAsState(
        targetValue = if (count > 0) (count * 50).dp else 0.dp,
        label = "TotalWidth",
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
    )

    if (totalWidth < 1.dp) return

    val shadowPadding = 40.dp
    
    // Apply scroll effects
    Box(
        modifier = modifier
             .offset(x = shadowPadding, y = -shadowPadding) // Compensate for layout inflation (TopEnd alignment requires +x, -y)
             .graphicsLayer {
                 translationY = scrollTranslationY
                 alpha = scrollAlpha
                 clip = false
             }
             .layout { measurable, constraints ->
                val paddingPx = shadowPadding.roundToPx()
                val placeable = measurable.measure(constraints)
                layout(placeable.width + paddingPx * 2, placeable.height + paddingPx * 2) {
                    placeable.place(paddingPx, paddingPx)
                }
             }
             // Move shadow here (Outer Box, unclipped)
             .advancedShadow(
                color = LionTheme.colors.ShadowColor, 
                alpha = 0.25f,
                cornersRadius = 25.dp,
                shadowBlurRadius = 25.dp
             )
    ) {
        val isBlurEnabled = LionTheme.blurEnabled
        val bgAlpha = if (isBlurEnabled) 0.5f else 1f
    
        // Contenedor 'Isla' que agrupa los botones
        Box(
            modifier = Modifier
                .size(width = totalWidth, height = 50.dp)
                // Shadow removed from here
                .clip(RoundedCornerShape(25.dp))
                .then(
                    if (hazeState != null && isBlurEnabled) {
                        Modifier.hazeChild(
                            state = hazeState, 
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.fondoMenus,
                                blurRadius = 50.dp,
                                tint = null
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), RoundedCornerShape(25.dp))
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                items.forEachIndexed { index, item ->
                     Box(
                         modifier = Modifier
                            .width(50.dp)
                            .fillMaxHeight()
                            .clip(RectangleShape)
                     ) {
                         Box(
                             modifier = Modifier
                                 .fillMaxSize()
                                 .padding(4.dp)
                                 .clip(CircleShape)
                                 .bounceClick(onClick = item.onClick),
                             contentAlignment = Alignment.Center
                         ) {
                               // Simple Icon Render without complex transition
                               item.icon()
                         }
                     }
                }
            }
        }
    }
}




/**
 * Botón Glassmórfico (GlassButton)
 * Un botón circular con efecto de cristal desenfocado y sombra suave.
 * 
 * Colores:
 * - Sombra: LionTheme.colors.ShadowColor
 * - Fondo: LionTheme.colors.GlassBackground con alpha 0.7
 */
@Composable
fun GlassButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    hazeState: HazeState? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "scale")

    // Caja externa: Maneja el tamaño, escalado y la SOMBRA (sin clipping)
    Box(
        modifier = modifier
            .scale(scale)
            .size(50.dp)
            .advancedShadow(
                color = LionTheme.colors.ShadowColor,
                alpha = 0.25f,
                cornersRadius = 25.dp,
                shadowBlurRadius = 25.dp
            )
    ) {
        // Caja interna: Maneja el fondo, recorte circular y clics
        val isBlurEnabled = LionTheme.blurEnabled
        val bgAlpha = if (isBlurEnabled) 0.5f else 1f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .then(
                    if (hazeState != null && isBlurEnabled) {
                        Modifier.hazeChild(
                            state = hazeState, 
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.fondoMenus,
                                blurRadius = 50.dp,
                                tint = null
                            )
                        )
                    } else Modifier
                )
                .background(LionTheme.colors.fondoMenus.copy(alpha = bgAlpha))
                .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), CircleShape)
                .clip(CircleShape) // 1. Clip FIRST
                .bounceClick(onClick = onClick), // 2. Click SECOND (will respect clip)
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

/**
 * Contenedor de Título animado.
 * Muestra el título y opcionalmente un subtítulo con animación de fade.
 * Colores: TextPrimary (Título), TextSecondary (Subtítulo).
 */
@Composable
fun TitleContainer(title: String, subtitle: String? = null, scrollOffset: Float = 0f) {
    // Apple-style animation: Move up and fade out based on scrollOffset
    // We start moving up immediately but clamp it so it doesn't fly off screen too far if not desired
    // Or just let it go. Factor 0.5f means it moves at half speed of scroll (parallax).
    // Fade out starts at 0 and ends at 150dp approx.
    
    val density = LocalDensity.current.density
    val translationY = remember(scrollOffset) { 
        // Move up (negative Y) as scrollOffset increases (positive)
        // Limit to -100dp
        -(scrollOffset * 0.5f).coerceIn(0f, 200f) 
    }
    val alpha = remember(scrollOffset) {
        // Fade out from 0 to 150dp
        (1f - (scrollOffset / 300f)).coerceIn(0f, 1f)
    }

    Column(
        modifier = Modifier
            .padding(start = 8.dp)
            .graphicsLayer {
                this.translationY = translationY
                this.alpha = alpha
            },
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedContent(
            targetState = title,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "TitleAnimation"
        ) { targetTitle ->
            Text(
                text = targetTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = LionTheme.colors.TextPrimary
            )
        }
        val truncatedSubtitle = subtitle?.let { if (it.length > 30) it.take(30) + "..." else it }
        AnimatedVisibility(
            visible = !truncatedSubtitle.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (truncatedSubtitle != null) {
                Text(
                    text = truncatedSubtitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = LionTheme.colors.TextSecondary,
                    lineHeight = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Modificador personalizado para sombras avanzadas (blur real de sombra).
 * Dibuja una sombra desenfocada detrás del contenido usando Paint nativo.
 */
fun Modifier.advancedShadow(
    color: Color = Color.Black,
    alpha: Float = 0.2f,
    cornersRadius: Dp = 0.dp,
    shadowBlurRadius: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp
): Modifier {
    return this.drawBehind {
        val shadowColor = color.copy(alpha = alpha).toArgb()
        val transparentColor = color.copy(alpha = 0f).toArgb()

        drawIntoCanvas {
            val paint = androidx.compose.ui.graphics.Paint()
            val frameworkPaint = paint.asFrameworkPaint()
            frameworkPaint.color = transparentColor
            frameworkPaint.setShadowLayer(
                shadowBlurRadius.toPx(),
                offsetX.toPx(),
                offsetY.toPx(),
                shadowColor
            )
            it.drawRoundRect(
                0f,
                0f,
                this.size.width,
                this.size.height,
                cornersRadius.toPx(),
                cornersRadius.toPx(),
                paint
            )
        }
    }
}

/**
 * Grupo de Acciones Glass (Píldora doble)
 * Contenedor para dos acciones juntas con estilo glass.
 * Usado cuando hay búsqueda y acción al mismo tiempo en variantes legacy.
 */
@Composable
fun GlassActionGroup(
    onFirstClick: () -> Unit,
    firstIcon: @Composable () -> Unit,
    onSecondClick: () -> Unit,
    secondIcon: @Composable () -> Unit,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(25.dp)
    Box(
        modifier = modifier
            .size(width = 100.dp, height = 50.dp)
            .advancedShadow(
                color = LionTheme.colors.ShadowColor,
                alpha = 0.25f,
                cornersRadius = 25.dp,
                shadowBlurRadius = 25.dp
            )
            .clip(shape)
            .then(
                if (hazeState != null) {
                    Modifier.hazeChild(
                        state = hazeState, 
                        style = dev.chrisbanes.haze.HazeStyle(
                            backgroundColor = LionTheme.colors.fondoMenus,
                            blurRadius = 50.dp,
                            tint = null
                        )
                    )
                } else Modifier
            )
            .background(LionTheme.colors.fondoMenus.copy(alpha = 0.5f))
            .border(1.dp, LionTheme.colors.CardBorder.copy(alpha = 0.1f), shape)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .bounceClick(onClick = onFirstClick),
                contentAlignment = Alignment.Center
            ) {
                firstIcon()
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .bounceClick(onClick = onSecondClick),
                contentAlignment = Alignment.Center
            ) {
                secondIcon()
            }
        }
    }
}

// =====================================================================
// SUB-COMPONENTES (Headers específicos)
// =====================================================================

// Contenedor base para headers tipo Standard, Detail, Edit.
// Aplica el efecto de degradado y glass al fondo.
@Composable
fun StandardHeaderContainer(
    startPadding: Dp = 0.dp,
    hazeState: HazeState? = null,
    content: @Composable RowScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        val gradientColor = LionTheme.colors.Background
        
        // Elemento de Fondo (Background + Glass)
        Box(
             modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .graphicsLayer { alpha = 0.99f }
                .drawWithContent {
                    drawContent()
                    // Degradado de opacidad para que se funda hacia abajo
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to gradientColor,
                            0.5f to gradientColor,
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
                .then(
                    if (hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState, 
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.Background,
                                blurRadius = 80.dp,
                                tint = HazeTint(LionTheme.colors.Background.copy(alpha = 0.6f))
                            )
                        )
                    } else {
                        Modifier.blur(30.dp)
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.65f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.85f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.6f else 0.8f),
                        1.5f to LionTheme.colors.Background.copy(alpha = 0f) 
                    )
                )
        )

        // Contenido del Header
        Column {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp) 
                    .padding(start = startPadding)
                    .padding(horizontal = 18.dp, vertical = 4.dp), 
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

// Implementación del Header Standard
@Composable
fun StandardHeader(
    title: String,
    subtitle: String? = null,
    hasSearch: Boolean = false,
    onSearchClick: (() -> Unit)? = null,
    hasMenu: Boolean = false,
    onMenuClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
    rightIcon: Int? = null,
    rightIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
    profilePicture: Any? = null,
    startPadding: Dp = 0.dp,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f
) {
    // Reutiliza la lógica de fondo pero con implementación personalizada de contenido legacy
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        val gradientColor = LionTheme.colors.Background
        
        // Fade out from Scroll (Synced with Title/Buttons: 300f)
        val scrollAlpha = remember(scrollOffset) {
             (1f - (scrollOffset / 300f)).coerceIn(0f, 1f)
        }
         
         // Fondo Degradado y Blur
         Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .zIndex(-1f)
                .graphicsLayer { alpha = 0.99f * scrollAlpha }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to gradientColor,
                            0.2f to gradientColor,
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
                .then(
                    if (hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState, 
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.Background,
                                blurRadius = 30.dp,
                                tint = HazeTint(LionTheme.colors.Background.copy(alpha = 0.2f))
                            )
                        )
                    } else {
                        Modifier.blur(90.dp)
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.65f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.85f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.6f else 0.8f),
                        1.5f to LionTheme.colors.Background.copy(alpha = 0f) 
                    )
                )
        )

        // Contenido Principal
        Column {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .graphicsLayer(clip = false)
                    .padding(start = startPadding)
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
             // Izquierda: Menú (si aplica) + Título
             Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                 if (hasMenu) {
                     Box(
                         modifier = Modifier
                             .wrapContentSize(unbounded = true)
                             .graphicsLayer(clip = false)
                     ) {
                         GlassButton(onClick = onMenuClick ?: {}, hazeState = hazeState) {
                             Icon(
                                painter = painterResource(id = R.drawable.ic_samsung_menu),
                                contentDescription = stringResource(R.string.content_desc_menu),
                                modifier = Modifier.size(24.dp),
                                tint = LionTheme.colors.TextPrimary
                            )
                         }
                     }
                     Spacer(modifier = Modifier.width(10.dp))
                 }
                 TitleContainer(title, subtitle, scrollOffset = scrollOffset)
             }
             
             // Derecha: Acciones (Solo para rendering manual, normalmente manejado por overlay)
             Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                 if (hasSearch && onSearchClick != null && onActionClick != null) {
                     GlassActionGroup(
                         onFirstClick = onSearchClick,
                         firstIcon = {
                             Icon(
                                 painter = painterResource(id = R.drawable.ic_samsung_search),
                                 contentDescription = stringResource(R.string.content_desc_search),
                                 modifier = Modifier.size(24.dp),
                                 tint = LionTheme.colors.TextPrimary
                             )
                         },
                         onSecondClick = onActionClick,
                         secondIcon = {
                            // Lógica de icono para segunda acción
                            if (profilePicture != null) {
                                Icon(painter = painterResource(id = R.drawable.ic_samsung_more), contentDescription = null, tint = LionTheme.colors.TextPrimary)
                            } else if (rightIcon != null) {
                                Icon(painter = painterResource(id = rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                            } else {
                                Icon(painter = painterResource(id = R.drawable.ic_samsung_more), contentDescription = stringResource(R.string.content_desc_more), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                            }
                         },
                         hazeState = hazeState
                     )
                 } 
             }
            }
        }
    }
}

// Implementación del Header de Edición
@Composable
fun EditHeader(
    title: String, 
    onBackClick: (() -> Unit)? = null, 
    onActionClick: (() -> Unit)? = null,
    startPadding: Dp = 0.dp,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f
) {
    StandardHeaderContainer(startPadding = startPadding, hazeState = hazeState) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBackClick != null) {
                GlassButton(onClick = onBackClick, hazeState = hazeState) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_samsung_back),
                        contentDescription = stringResource(R.string.content_desc_back),
                        modifier = Modifier.size(24.dp),
                        tint = LionTheme.colors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            TitleContainer(title, scrollOffset = scrollOffset)
        }
        if (onActionClick != null) {
            GlassButton(onClick = onActionClick, hazeState = hazeState) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_samsung_check),
                    contentDescription = stringResource(R.string.content_desc_save),
                    modifier = Modifier.size(24.dp),
                    tint = Color.Unspecified
                )
            }
        }
    }
}

// Implementación del Header de Detalle
@Composable
fun DetailHeader(
    title: String, 
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null, 
    onMenuClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
    rightIcon: Int? = null,
    rightIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null,
    startPadding: Dp = 0.dp,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f
) {
    StandardHeaderContainer(startPadding = startPadding, hazeState = hazeState) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (onBackClick != null) {
                GlassButton(onClick = onBackClick, hazeState = hazeState) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_samsung_back),
                        contentDescription = stringResource(R.string.content_desc_back),
                        modifier = Modifier.size(24.dp),
                        tint = LionTheme.colors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            TitleContainer(title = title, subtitle = subtitle, scrollOffset = scrollOffset)
        }
        
        // Right side (Acciones manuales, si no se usa overlay)
         Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onActionClick != null) {
                GlassButton(onClick = onActionClick, hazeState = hazeState) {
                    if (rightIcon != null) {
                          Icon(painter = painterResource(id = rightIcon), contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                    } else if (rightIconVector != null) {
                          Icon(imageVector = rightIconVector, contentDescription = null, modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                    } else {
                         Icon(painter = painterResource(id = R.drawable.ic_samsung_check), contentDescription = stringResource(R.string.content_desc_done), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                    }
                }
            }
            
            if (onMenuClick != null) {
                GlassButton(onClick = onMenuClick, hazeState = hazeState) {
                    Icon(painter = painterResource(id = R.drawable.ic_samsung_more), contentDescription = stringResource(R.string.content_desc_more), modifier = Modifier.size(24.dp), tint = LionTheme.colors.TextPrimary)
                }
            }
         }
    }
}

// Header tipo Home (wrapper de Standard)
@Composable
fun GradientHeader(
    title: String,
    userName: String? = null,
    showUserSubtitle: Boolean,
    profilePicture: Any? = null,
    onActionClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null,
    startPadding: Dp = 0.dp,
    hazeState: HazeState? = null,
    scrollOffset: Float = 0f
) {
    StandardHeader(
        title = title,
        subtitle = if (showUserSubtitle) stringResource(R.string.home_subtitle_format, userName ?: "") else null,
        onActionClick = onActionClick,
        profilePicture = profilePicture,
        hasMenu = onMenuClick != null,
        onMenuClick = onMenuClick,
        startPadding = startPadding,
        hazeState = hazeState,
        scrollOffset = scrollOffset
    )
}

// Header especial para Entrenamiento Activo
@Composable
fun ActiveTrainingHeader(
    title: String,
    duration: String,
    heartRate: String,
    scrollOffset: Float,
    onBackClick: (() -> Unit)?,
    onActionClick: (() -> Unit)?,
    hazeState: HazeState?,
    startPadding: Dp
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        val gradientColor = LionTheme.colors.Background
        
        // Fondo especial para entrenamiento (puede personalizarse más si es necesario)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .zIndex(-1f)
                .graphicsLayer { alpha = 0.99f }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(
                            0.0f to gradientColor,
                            0.2f to gradientColor,
                            1.0f to Color.Transparent,
                            startY = 0f,
                            endY = size.height
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
                .then(
                    if (hazeState != null) {
                        Modifier.hazeChild(
                            state = hazeState,
                            style = dev.chrisbanes.haze.HazeStyle(
                                backgroundColor = LionTheme.colors.Background,
                                blurRadius = 30.dp,
                                tint = HazeTint(LionTheme.colors.Background.copy(alpha = 0.2f))
                            )
                        )
                    } else {
                        Modifier.blur(90.dp)
                    }

                )
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.65f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.8f else 1f),
                        0.85f to LionTheme.colors.Background.copy(alpha = if (hazeState != null) 0.6f else 0.8f),
                        1.5f to LionTheme.colors.Background.copy(alpha = 0f) 
                    )
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = LionTheme.colors.CardBorder) // Borde opcional
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = startPadding)
                    .padding(top = 4.dp, start = 18.dp, end = 18.dp, bottom = 4.dp)
            ) {
        // Fila Superior (Atrás + Título + Acción)
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    GlassButton(onClick = onBackClick, hazeState = hazeState) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_samsung_back),
                            contentDescription = stringResource(R.string.content_desc_back),
                            modifier = Modifier.size(24.dp),
                            tint = LionTheme.colors.TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }
                TitleContainer(title, scrollOffset = scrollOffset)
            }
            if (onActionClick != null) {
                GlassButton(onClick = onActionClick, hazeState = hazeState) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_samsung_check),
                        contentDescription = stringResource(R.string.content_desc_done),
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                }
            }
        }
        
        // Fila Inferior (Chips de estado y métricas)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TrainingStatusChip(text = stringResource(R.string.training_status_ongoing), dotColor = Color(0xFF12B886))
                DeviceChip(text = stringResource(R.string.device_galaxy_watch))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                MetricChip(icon = R.drawable.ic_samsung_timer, text = duration, color = LionTheme.colors.TextPrimary)
                MetricChip(icon = R.drawable.ic_samsung_heart, text = "$heartRate bpm", color = Color(0xFFFF6B6B), bgColor = Color(0x1AFF6B6B))
            }
        }
            }
        }
    }
}


// =====================================================================
// MODIFICADORES DE INTERACCIÓN (Bounce + Haptics)
// =====================================================================
@Composable
fun Modifier.bounceClick(
    onClick: () -> Unit,
    scaleDown: Float = 0.90f
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) scaleDown else 1f,
        label = "BounceAnimation",
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    )
    val haptic = LocalHapticFeedback.current
    val isHapticEnabled = com.schwarckstudio.lionfitness.ui.theme.LocalHapticFeedbackEnabled.current

    LaunchedEffect(isPressed) {
        // Removed haptic on press to avoid double vibration
    }

    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = ripple(), 
            onClick = {
                if (isHapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) 
                }
                onClick()
            }
        )
}

