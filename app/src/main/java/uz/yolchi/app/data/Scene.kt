package uz.yolchi.app.data

import kotlinx.serialization.Serializable

/**
 * A top-down road situation drawn in code (see ui/components/SceneArt.kt).
 * Directions are compass arms: N (top), S (bottom), E (right), W (left). Traffic drives on the right.
 */
@Serializable
data class Scene(
    /** Road arms that exist. ["N","S"] is a straight road, ["W","E","S"] a T-junction. */
    val arms: List<String> = listOf("N", "S", "E", "W"),
    /** Centre line on every arm: "broken", "solid" or "double". */
    val center: String = "broken",
    val vehicles: List<SceneVehicle> = emptyList(),
    /** Signs placed on the right-hand side of an arm, facing traffic coming from that arm. */
    val signs: List<SceneSign> = emptyList(),
    /** Traffic light state per arm: "red", "yellow", "green", "red_yellow", "yellow_flash", "off". */
    val lights: Map<String, String> = emptyMap(),
    /** Arms that carry tram rails along the middle. */
    val rails: List<String> = emptyList(),
    /** Arms with a zebra crossing just outside the junction. */
    val crosswalks: List<String> = emptyList(),
    /** Pedestrians standing on a crossing: arm plus side ("E"/"W" or "N"/"S"). */
    val peds: List<ScenePed> = emptyList(),
    /** A level crossing across a straight N–S road: "down", "up" or null for none. */
    val railway: String? = null,
)

@Serializable
data class SceneVehicle(
    /** Label shown on the roof (A, B, C, or T for a tram). */
    val id: String,
    /** Arm the vehicle comes from. */
    val from: String,
    /** Arm it leaves by; same as [from] means it stays put (parked or waiting). */
    val to: String,
    /** "car", "truck", "tram", "emergency". */
    val type: String = "car",
    /** 0 = at the junction, 1 = one car length further back. */
    val back: Int = 0,
    /** Only for straight roads: draw in the oncoming lane (overtaking). */
    val lane: String = "right",
)

@Serializable
data class SceneSign(val id: String, val at: String)

@Serializable
data class ScenePed(val at: String, val side: String = "E")
