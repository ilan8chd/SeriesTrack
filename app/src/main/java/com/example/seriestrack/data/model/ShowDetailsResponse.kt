package com.example.seriestrack.data.model

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.annotations.JsonAdapter
import java.lang.reflect.Type

/**
 * Enveloppe de la réponse de `show-details?q=permalink` : `{ "tvShow": { … } }`.
 *
 * Piège relevé à l'étape 0 : quand la série n'existe pas, l'API renvoie `{"tvShow":[]}`,
 * un tableau vide au lieu d'un objet. Gson planterait (« Expected BEGIN_OBJECT but was
 * BEGIN_ARRAY ») : le désérialiseur ci-dessous transforme ce cas en `tvShow = null`.
 */
@JsonAdapter(ShowDetailsResponseDeserializer::class)
data class ShowDetailsResponse(
    val tvShow: ShowDetails? = null,
)

/** Lit `tvShow` seulement si c'est un objet JSON ; sinon (tableau vide, null…) renvoie null. */
class ShowDetailsResponseDeserializer : JsonDeserializer<ShowDetailsResponse> {
    override fun deserialize(
        json: JsonElement,
        typeOfT: Type,
        context: JsonDeserializationContext,
    ): ShowDetailsResponse {
        val tvShow = json.asJsonObject.get("tvShow")
        return ShowDetailsResponse(
            tvShow = if (tvShow != null && tvShow.isJsonObject) {
                context.deserialize(tvShow, ShowDetails::class.java)
            } else {
                null
            },
        )
    }
}
