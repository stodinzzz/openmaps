package com.stodinzzz.openmaps.car

import android.content.Intent
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.MapController
import androidx.car.app.navigation.model.MapWithContentTemplate

class OpenMapsSession : Session() {

    override fun onCreateScreen(intent: Intent): Screen {
        return HomeCarScreen(carContext)
    }
}

class HomeCarScreen(carContext: CarContext) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val mapController = MapController.Builder()
            .setMapActionStrip(
                ActionStrip.Builder()
                    .addAction(Action.PAN)
                    .build()
            )
            .build()

        val listTemplate = ListTemplate.Builder()
            .setTitle("OpenMaps")
            .setSingleList(
                ItemList.Builder()
                    .addItem(
                        Row.Builder()
                            .setTitle("Rechercher une destination")
                            .build()
                    )
                    .build()
            )
            .build()

        return MapWithContentTemplate.Builder()
            .setContentTemplate(listTemplate)
            .setMapController(mapController)
            .setActionStrip(
                ActionStrip.Builder()
                    .addAction(Action.APP_ICON)
                    .build()
            )
            .build()
    }
}
