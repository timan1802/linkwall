package dev.linkwall.condition

import dev.linkwall.wallpaper.ApplyTarget
import java.time.DayOfWeek
import java.time.LocalTime
import org.json.JSONArray
import org.json.JSONObject

object PlayRuleJson {
    private const val ID = "id"
    private const val VIDEO = "video"
    private const val TARGET = "target"
    private const val TIME = "time"
    private const val DAYS = "days"
    private const val START = "start"
    private const val END = "end"
    private const val PLACE = "place"
    private const val LABEL = "label"
    private const val LATITUDE = "latitude"
    private const val LONGITUDE = "longitude"
    private const val RADIUS = "radiusMeters"

    fun encode(rules: List<PlayRule>): String = JSONArray(rules.map(::toJson)).toString()

    fun decode(text: String): List<PlayRule> {
        val array = JSONArray(text)
        return List(array.length()) { fromJson(array.getJSONObject(it)) }
    }

    private fun toJson(rule: PlayRule) = JSONObject()
        .put(ID, rule.id)
        .put(VIDEO, rule.videoName)
        .put(TARGET, rule.target.name)
        .put(TIME, rule.time?.let(::toJson))
        .put(PLACE, rule.place?.let(::toJson))

    private fun toJson(time: TimeWindow) = JSONObject()
        .put(DAYS, JSONArray(time.days.sorted().map { it.name }))
        .put(START, time.start.toString())
        .put(END, time.end.toString())

    private fun toJson(place: Place) = JSONObject()
        .put(LABEL, place.label)
        .put(LATITUDE, place.center.latitude)
        .put(LONGITUDE, place.center.longitude)
        .put(RADIUS, place.radiusMeters)

    private fun fromJson(json: JSONObject) = PlayRule(
        id = json.getString(ID),
        videoName = json.getString(VIDEO),
        target = ApplyTarget.valueOf(json.getString(TARGET)),
        time = json.optJSONObject(TIME)?.let(::timeFromJson),
        place = json.optJSONObject(PLACE)?.let(::placeFromJson),
    )

    private fun timeFromJson(json: JSONObject): TimeWindow {
        val days = json.getJSONArray(DAYS)
        return TimeWindow(
            days = List(days.length()) { DayOfWeek.valueOf(days.getString(it)) }.toSet(),
            start = LocalTime.parse(json.getString(START)),
            end = LocalTime.parse(json.getString(END)),
        )
    }

    private fun placeFromJson(json: JSONObject) = Place(
        label = json.getString(LABEL),
        center = GeoPoint(json.getDouble(LATITUDE), json.getDouble(LONGITUDE)),
        radiusMeters = json.getInt(RADIUS),
    )
}
