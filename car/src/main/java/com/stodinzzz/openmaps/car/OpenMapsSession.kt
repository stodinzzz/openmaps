package com.stodinzzz.openmaps.car

import android.content.Intent
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.ItemList
import androidx.car.app.model.MapController
import androidx.car.app.model.PlaceListMapTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.graphics.drawable.IconCompat

class OpenMapsSession : Session() {

    override fun onCreateScreen(intent: Intent): Screen {
        return HomeCarScreen(carContext)
    }
}

class HomeCarScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val mapTemplate = PlaceListMapTemplate.Builder()
            .setItemList(
                ItemList.Builder()
                    .addItem(
                        Row.Builder()
                            .setTitle("Rechercher une destination")
                            .build()
                    )
                    .build()
            )
            .setMapController(
                MapController.Builder()
                    .setMapActionStrip(
                        ActionStrip.Builder()
                            .addAction(Action.PAN)
                            .build()
                    )
                    .build()
            )
            .setActionStrip(
                ActionStrip.Builder()
                    .addAction(
                        Action.Builder()
                            .setTitle("Accueil")
                            .setIcon(
                                CarIcon.Builder(
                                    IconCompat.createWithResource(carContext, android.R.drawable.ic_menu_compass)
                                ).build()
                            )
                            .build()
                    )
                    .build()
            )
            .build()

        return NavigationTemplate.Builder()
            .setMapTemplate(mapTemplate)
            .setActionStrip(
                ActionStrip.Builder()
                    .addAction(Action.APP_ICON)
                    .build()
            )
            .build()
    }
}
