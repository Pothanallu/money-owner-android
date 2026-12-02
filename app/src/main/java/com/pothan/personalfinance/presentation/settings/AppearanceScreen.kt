package com.pothan.personalfinance.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState


@Composable
fun AppearanceScreen(
    onBackClick: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val appearancePreferences = remember {
        AppearancePreferences(context.applicationContext)
    }

    val scope = rememberCoroutineScope()

    val selectedTheme by appearancePreferences.theme.collectAsState(
        initial = AppTheme.SYSTEM
    )


    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(
                    horizontal = 20.dp
                )

    ) {

        /*
         * =================================================
         * TOP BAR
         * =================================================
         */

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 8.dp,
                        bottom = 8.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            TextButton(
                onClick = onBackClick
            ) {

                Icon(

                    imageVector =
                        Icons.Default.ArrowBack,

                    contentDescription =
                        "Back"
                )

                Spacer(
                    modifier =
                        Modifier.padding(
                            horizontal = 4.dp
                        )
                )

                Text(
                    text = "Back"
                )
            }
        }


        /*
         * =================================================
         * TITLE
         * =================================================
         */

        Text(

            text =
                "Appearance",

            style =
                MaterialTheme
                    .typography
                    .headlineMedium
        )


        Spacer(
            modifier =
                Modifier.height(4.dp)
        )


        Text(

            text =
                "Customize how Money Owner looks",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        Spacer(
            modifier =
                Modifier.height(24.dp)
        )


        /*
         * =================================================
         * THEME
         * =================================================
         */

        Text(

            text =
                "Theme",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )


        Spacer(
            modifier =
                Modifier.height(4.dp)
        )


        Text(

            text =
                "Choose how Money Owner should appear",

            style =
                MaterialTheme
                    .typography
                    .bodyMedium,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )


        Spacer(
            modifier =
                Modifier.height(12.dp)
        )


        /*
         * =================================================
         * SYSTEM DEFAULT
         * =================================================
         */

        AppearanceOption(

            title =
                "System Default",

            subtitle =
                "Follow your device's light or dark theme",

            icon =
                Icons.Default.SettingsBrightness,

            selected = selectedTheme == AppTheme.SYSTEM,
            onClick = {
                scope.launch {
                    appearancePreferences.setTheme(AppTheme.SYSTEM)
                }
            }
        )


        Spacer(
            modifier =
                Modifier.height(10.dp)
        )


        /*
         * =================================================
         * LIGHT
         * =================================================
         */

        AppearanceOption(

            title =
                "Light",

            subtitle =
                "Always use the light theme",

            icon =
                Icons.Default.LightMode,

            selected = selectedTheme == AppTheme.LIGHT,
            onClick = {
                scope.launch {
                    appearancePreferences.setTheme(AppTheme.LIGHT)
                }
            }
        )


        Spacer(
            modifier =
                Modifier.height(10.dp)
        )


        /*
         * =================================================
         * DARK
         * =================================================
         */

        AppearanceOption(

            title =
                "Dark",

            subtitle =
                "Always use the dark theme",

            icon =
                Icons.Default.DarkMode,

            selected = selectedTheme == AppTheme.DARK,
            onClick = {
                scope.launch {
                    appearancePreferences.setTheme(AppTheme.DARK)
                }
            }
        )


        Spacer(
            modifier =
                Modifier.height(24.dp)
        )


        /*
         * =================================================
         * INFORMATION CARD
         * =================================================
         */

        Card(

            modifier =
                Modifier.fillMaxWidth(),

            colors =
                CardDefaults.cardColors(

                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
                )

        ) {

            Column(

                modifier =
                    Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text =
                        "Theme settings",

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall
                )


                Text(

                    text =
                        "Choose how Money Owner should appear on your device.",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }
        }
    }
}


/*
 * =========================================================
 * APPEARANCE OPTION
 * =========================================================
 */

@Composable
private fun AppearanceOption(

    title: String,

    subtitle: String,

    icon: ImageVector,

    selected: Boolean,

    onClick: () -> Unit

) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        onClick =
            onClick,

        colors =
            CardDefaults.cardColors(

                containerColor =

                    if (selected) {

                        MaterialTheme
                            .colorScheme
                            .secondaryContainer

                    } else {

                        MaterialTheme
                            .colorScheme
                            .surface
                    }
            )

    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Icon(

                imageVector =
                    icon,

                contentDescription =
                    title,

                tint =

                    if (selected) {

                        MaterialTheme
                            .colorScheme
                            .onSecondaryContainer

                    } else {

                        MaterialTheme
                            .colorScheme
                            .primary
                    }
            )


            Spacer(
                modifier =
                    Modifier.padding(
                        horizontal = 8.dp
                    )
            )


            Column(

                modifier =
                    Modifier.weight(1f)

            ) {

                Text(

                    text =
                        title,

                    style =
                        MaterialTheme
                            .typography
                            .titleSmall,

                    color =

                        if (selected) {

                            MaterialTheme
                                .colorScheme
                                .onSecondaryContainer

                        } else {

                            MaterialTheme
                                .colorScheme
                                .onSurface
                        }
                )


                Text(

                    text =
                        subtitle,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =

                        if (selected) {

                            MaterialTheme
                                .colorScheme
                                .onSecondaryContainer

                        } else {

                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                        }
                )
            }


            RadioButton(

                selected =
                    selected,

                onClick =
                    onClick
            )
        }
    }
}