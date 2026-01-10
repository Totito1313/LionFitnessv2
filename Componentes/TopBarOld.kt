package com.schwarckstudio.lionfitness.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schwarckstudio.lionfitness.R


// Enum con variantes simplificadas
enum class TopBarVariant {
    None,
    Home,
    Standard,     // Título + (Menu y/o Acciones/Search)
    Detail,       // Atrás + Título + (Menu y/o Acciones)
    Edit,         // Atrás + Título + Guardar/Acción
    ActiveTraining
}

@Composable
fun TopBar(
    state: TopBarState,
    modifier: Modifier = Modifier
) {
    if (!state.isVisible || state.variant == TopBarVariant.None) return

    var showMenu by remember { mutableStateOf(false) }

    // Contenedor principal con statusBarsPadding para evitar solapamiento
    Box(modifier = modifier.fillMaxWidth().statusBarsPadding()) {
        when (state.variant) {
            TopBarVariant.None -> {} 
            
            TopBarVariant.Home -> GradientHeader(
                title = "Inicio",
                userName = state.userName,
                showUserSubtitle = true,
                rightIcon = state.rightIcon,
                profilePicture = state.profilePicture,
                onMenuClick = state.onMenuClick,
                onActionClick = state.onActionClick
            )

            TopBarVariant.Standard -> StandardHeader(
                title = state.title,
                subtitle = state.subtitle,
                hasSearch = state.onSearchClick != null,
                onSearchClick = state.onSearchClick,
                hasMenu = state.menuItems.isNotEmpty() || state.onMenuClick != null,
                onMenuClick = { showMenu = true }, // Use local showMenu if menu items exist
                onActionClick = state.onActionClick,
                rightIcon = state.rightIcon,
                rightIconVector = state.rightIconVector,
                profilePicture = state.profilePicture
            )

            TopBarVariant.Detail -> DetailHeader(
                title = state.title,
                subtitle = state.subtitle,
                onBackClick = state.onBackClick,
                onMenuClick = { showMenu = true },
                onActionClick = state.onActionClick,
                rightIcon = state.rightIcon,
                rightIconVector = state.rightIconVector
            )

            TopBarVariant.Edit -> EditHeader(
                title = state.title,
                onBackClick = state.onBackClick,
                onActionClick = state.onActionClick
            )

            TopBarVariant.ActiveTraining -> ActiveTrainingHeader(
                duration = state.duration,
                heartRate = state.heartRate,
                onBackClick = state.onBackClick,
                onActionClick = state.onActionClick,
                onMenuClick = { showMenu = true }
            )
        }

        // Dropdown Menu Logic (Generic)
        if (state.menuItems.isNotEmpty()) {
            Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 50.dp, end = 16.dp)) {
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = Color.White
                ) {
                    state.menuItems.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item.text, color = item.color) },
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

// =====================================================================
// SUB-COMPONENTES (Layouts)
// =====================================================================

@Composable
fun StandardHeaderContainer(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp) 
            .padding(horizontal = 18.dp, vertical = 4.dp), 
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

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
    profilePicture: Any? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (subtitle != null) 65.dp else 56.dp)
    ) {
         // Gradient Background
         Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        0.0f to Color(0xFFF1F1F3),
                        0.55f to Color(0xFFF1F1F3),
                        1.0f to Color(0xFFF1F1F3).copy(alpha = 0f)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
             // Left: Menu + Title
             Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                 if (hasMenu) {
                     GlassButton(onClick = onMenuClick ?: {}) {
                         Icon(
                            painter = painterResource(id = R.drawable.ic_menu), // Assuming ic_menu exists
                            contentDescription = "Menú",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black
                        )
                     }
                     Spacer(modifier = Modifier.width(10.dp))
                 }
                 TitleContainer(title, subtitle)
             }
             
             // Right: Actions
             Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                 if (hasSearch && onSearchClick != null) {
                      GlassButton(onClick = onSearchClick) {
                          Icon(
                            painter = painterResource(id = R.drawable.ic_search),
                            contentDescription = "Buscar",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black
                        )
                      }
                 }
                 
                 if (onActionClick != null) {
                      GlassButton(onClick = onActionClick) {
                          if (profilePicture != null) {
                                com.skydoves.landscapist.coil3.CoilImage(
                                    imageModel = { profilePicture },
                                    modifier = Modifier.fillMaxSize(),
                                    imageOptions = com.skydoves.landscapist.ImageOptions(
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                        alignment = Alignment.Center
                                    )
                                )
                          } else if (rightIcon != null) {
                              Icon(
                                  painter = painterResource(id = rightIcon),
                                  contentDescription = null,
                                  modifier = Modifier.size(24.dp),
                                  tint = Color.Black
                              )
                          } else if (rightIconVector != null) {
                              Icon(
                                  imageVector = rightIconVector,
                                  contentDescription = null,
                                  modifier = Modifier.size(24.dp),
                                  tint = Color.Black
                              )
                          } else {
                              // Default action icon? Or maybe Search if no icon?
                              // If onActionClick is set but no icon/pic, assume generic action (e.g. Add)
                              Icon(
                                  painter = painterResource(id = R.drawable.ic_more_vertical), // Fallback
                                  contentDescription = "Mas",
                                  modifier = Modifier.size(24.dp),
                                  tint = Color.Black
                              )
                          }
                      }
                 }
             }
        }
    }
}

@Composable
fun EditHeader(
    title: String, 
    onBackClick: (() -> Unit)? = null, 
    onActionClick: (() -> Unit)? = null
) {
    StandardHeaderContainer {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (onBackClick != null) {
                GlassButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left),
                        contentDescription = "Atrás",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            TitleContainer(title)
        }
        if (onActionClick != null) {
            GlassButton(onClick = onActionClick) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_check),
                    contentDescription = "Guardar",
                    modifier = Modifier.size(24.dp),
                    tint = Color.Unspecified
                )
            }
        }
    }
}

@Composable
fun DetailHeader(
    title: String, 
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null, 
    onMenuClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
    rightIcon: Int? = null,
    rightIconVector: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    StandardHeaderContainer {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            if (onBackClick != null) {
                GlassButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_left),
                        contentDescription = "Atrás",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            TitleContainer(title = title, subtitle = subtitle)
        }
        
        // Right side
         Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onActionClick != null) {
                GlassButton(onClick = onActionClick) {
                    if (rightIcon != null) {
                          Icon(
                              painter = painterResource(id = rightIcon),
                              contentDescription = null,
                              modifier = Modifier.size(24.dp),
                              tint = Color.Black
                          )
                    } else if (rightIconVector != null) {
                          Icon(
                              imageVector = rightIconVector,
                              contentDescription = null,
                              modifier = Modifier.size(24.dp),
                              tint = Color.Black
                          )
                    } else {
                         Icon(
                            painter = painterResource(id = R.drawable.ic_check), // Fallback
                            contentDescription = "Action",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black
                        )
                    }
                }
            }
            
            if (onMenuClick != null) {
                GlassButton(onClick = onMenuClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_more_vertical),
                        contentDescription = "Opciones",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Black
                    )
                }
            }
         }
    }
}

@Composable
fun GradientHeader(
    title: String,
    userName: String? = null,
    showUserSubtitle: Boolean,
    rightIcon: Int? = null,
    profilePicture: Any? = null,
    onActionClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null
) {
    // Legacy support or specialized use for Home
    StandardHeader(
        title = title,
        subtitle = if (showUserSubtitle) "Feliz entrenamiento $userName" else null,
        onActionClick = onActionClick,
        rightIcon = rightIcon,
        profilePicture = profilePicture,
        hasMenu = onMenuClick != null,
        onMenuClick = onMenuClick
    )
}

@Composable
fun ActiveTrainingHeader(
    duration: String,
    heartRate: String,
    onBackClick: (() -> Unit)? = null,
    onActionClick: (() -> Unit)? = null,
    onMenuClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF1F1F3))
            .border(width = 1.dp, color = Color.Black.copy(alpha = 0.05f))
            .padding(top = 4.dp, start = 18.dp, end = 18.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    GlassButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_left),
                            contentDescription = "Atrás",
                            modifier = Modifier.size(24.dp),
                            tint = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }
                TitleContainer("Entrenando")
            }
            if (onActionClick != null) {
                GlassButton(onClick = onActionClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_check),
                        contentDescription = "Listo",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                StatusChip(text = "En curso", dotColor = Color(0xFF12B886))
                DeviceChip(text = "Galaxy Watch")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                MetricChip(icon = R.drawable.ic_timer, text = duration, color = Color.Black)
                MetricChip(icon = R.drawable.ic_heart, text = "$heartRate bpm", color = Color(0xFFFF6B6B), bgColor = Color(0x1AFF6B6B))
            }
        }
    }
}

@Composable
fun GlassButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "scale")

    Box(
        modifier = modifier
            .scale(scale)
            .size(50.dp)
            .advancedShadow(
                color = Color.Black,
                alpha = 0.25f,
                cornersRadius = 25.dp,
                shadowBlurRadius = 25.dp
            )
            .clip(CircleShape)
            .background(Color(0xFFF1F1F3).copy(alpha = 0.7f))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun TitleContainer(title: String, subtitle: String? = null) {
    Column(
        modifier = Modifier.padding(start = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            lineHeight = 20.sp
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFF848487),
                lineHeight = 14.sp
            )
        }
    }
}

fun Modifier.advancedShadow(
    color: Color = Color.Black,
    alpha: Float = 0.2f,
    cornersRadius: Dp = 0.dp,
    shadowBlurRadius: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp
) = drawBehind {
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

@Composable
fun UserIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(10f, 0.5f)
            cubicTo(15.2465f, 0.5f, 19.5f, 4.75323f, 19.5f, 10f)
            cubicTo(19.5f, 15.247f, 15.2466f, 19.5f, 10f, 19.5f)
            cubicTo(4.75297f, 19.4998f, 0.5f, 15.2468f, 0.5f, 10f)
            cubicTo(0.5f, 4.75335f, 4.75297f, 0.500162f, 10f, 0.5f)
            close()
            moveTo(10f, 9.85449f)
            cubicTo(7.25305f, 9.85449f, 4.95825f, 11.7792f, 4.38281f, 14.3516f)
            lineTo(4.33105f, 14.5859f)
            lineTo(4.48047f, 14.7734f)
            cubicTo(5.7751f, 16.3885f, 7.76569f, 17.4268f, 10f, 17.4268f)
            cubicTo(12.2341f, 17.4268f, 14.224f, 16.3885f, 15.5186f, 14.7734f)
            lineTo(15.6689f, 14.5859f)
            lineTo(15.6162f, 14.3516f)
            cubicTo(15.041f, 11.7792f, 12.7464f, 9.85449f, 10f, 9.85449f)
            close()
            moveTo(9.98242f, 3.33008f)
            cubicTo(8.36473f, 3.33017f, 7.05371f, 4.64144f, 7.05371f, 6.25879f)
            cubicTo(7.05381f, 7.8758f, 8.36464f, 9.1874f, 9.98242f, 9.1875f)
            cubicTo(11.6001f, 9.1875f, 12.911f, 7.87574f, 12.9111f, 6.25879f)
            cubicTo(12.9111f, 4.6415f, 11.6f, 3.33008f, 9.98242f, 3.33008f)
            close()
        }
        
        val scaleX = size.width / 20f
        val scaleY = size.height / 20f
        
        drawContext.canvas.save()
        drawContext.canvas.scale(scaleX, scaleY)
        
        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f) 
        )
        drawPath(
            path = path,
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Fill
        )
        
        drawContext.canvas.restore()
    }
}