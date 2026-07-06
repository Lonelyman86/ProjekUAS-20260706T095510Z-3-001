package com.example.projekuas.data.model

import com.google.gson.annotations.SerializedName

data class TskDataResponse(
    @SerializedName("totalTsk") val totalTsk: Int,
    @SerializedName("tsks") val tsks: List<TskItem>,
    @SerializedName("regions") val regions: List<RegionStats>,
    @SerializedName("languages") val languages: List<String>,
    @SerializedName("analyzedAi") val analyzedAi: Int = 0,
    @SerializedName("dataCoverage") val dataCoverage: Int = 0
)

data class TskItem(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("zip") val zip: String,
    @SerializedName("address") val address: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("rep") val representative: String,
    @SerializedName("type") val supportType: String,
    @SerializedName("date") val startDate: String,
    @SerializedName("langs") val languages: String,
    var isFavorite: Boolean = false
)

data class RegionStats(
    @SerializedName("name") val name: String,
    @SerializedName("count") val count: Int,
    @SerializedName("analyzed") val analyzed: Int = 0
)
