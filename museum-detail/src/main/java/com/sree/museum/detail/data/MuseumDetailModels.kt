package com.sree.museum.detail.data

import com.google.gson.annotations.SerializedName

data class MuseumDetailResponse(
    @SerializedName("objectID") val objectID: Int? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("objectName") val objectName: String? = null,
    @SerializedName("artistDisplayName") val artistDisplayName: String? = null,
    @SerializedName("artistDisplayBio") val artistDisplayBio: String? = null,
    @SerializedName("artistNationality") val artistNationality: String? = null,
    @SerializedName("objectDate") val objectDate: String? = null,
    @SerializedName("period") val period: String? = null,
    @SerializedName("dynasty") val dynasty: String? = null,
    @SerializedName("culture") val culture: String? = null,
    @SerializedName("medium") val medium: String? = null,
    @SerializedName("dimensions") val dimensions: String? = null,
    @SerializedName("creditLine") val creditLine: String? = null,
    @SerializedName("department") val department: String? = null,
    @SerializedName("classification") val classification: String? = null,
    @SerializedName("country") val country: String? = null,
    @SerializedName("city") val city: String? = null,
    @SerializedName("region") val region: String? = null,
    @SerializedName("primaryImage") val primaryImage: String? = null,
    @SerializedName("primaryImageSmall") val primaryImageSmall: String? = null,
    @SerializedName("additionalImages") val additionalImages: List<String>? = null,
    @SerializedName("objectURL") val objectURL: String? = null,
    @SerializedName("objectWikidata_URL") val objectWikidataUrl: String? = null,
    @SerializedName("linkResource") val linkResource: String? = null,
    @SerializedName("isPublicDomain") val isPublicDomain: Boolean? = null,
    @SerializedName("accessionNumber") val accessionNumber: String? = null,
    @SerializedName("accessionYear") val accessionYear: String? = null,
    @SerializedName("repository") val repository: String? = null,
)

data class MuseumDetail(
    val id: Int,
    val title: String,
    val objectName: String,
    val artistDisplayName: String,
    val artistDisplayBio: String,
    val artistNationality: String,
    val objectDate: String,
    val period: String,
    val dynasty: String,
    val culture: String,
    val medium: String,
    val dimensions: String,
    val creditLine: String,
    val department: String,
    val classification: String,
    val country: String,
    val city: String,
    val region: String,
    val images: List<String>,
    val links: List<MuseumLink>,
    val isPublicDomain: Boolean,
    val accessionNumber: String,
    val accessionYear: String,
    val repository: String,
)

data class MuseumLink(
    val title: String,
    val url: String,
)

fun MuseumDetailResponse.toDomain(fallbackId: Int): MuseumDetail {
    val allImages = buildList {
        primaryImage?.takeIf { it.isNotBlank() }?.let { add(it) }
        additionalImages?.filter { it.isNotBlank() }?.forEach { add(it) }
        if (isEmpty()) {
            primaryImageSmall?.takeIf { it.isNotBlank() }?.let { add(it) }
        }
    }.distinct()

    val links = buildList {
        objectURL?.takeIf { it.startsWith("http") }?.let { add(MuseumLink("View on The Met", it)) }
        linkResource?.takeIf { it.startsWith("http") }?.let { add(MuseumLink("Related resource", it)) }
        objectWikidataUrl?.takeIf { it.startsWith("http") }?.let { add(MuseumLink("Wikidata", it)) }
    }.distinctBy { it.url }

    return MuseumDetail(
        id = objectID ?: fallbackId,
        title = title.orEmpty().ifBlank { objectName.orEmpty() }.ifBlank { "Untitled" },
        objectName = objectName.orEmpty(),
        artistDisplayName = artistDisplayName.orEmpty(),
        artistDisplayBio = artistDisplayBio.orEmpty(),
        artistNationality = artistNationality.orEmpty(),
        objectDate = objectDate.orEmpty(),
        period = period.orEmpty(),
        dynasty = dynasty.orEmpty(),
        culture = culture.orEmpty(),
        medium = medium.orEmpty(),
        dimensions = dimensions.orEmpty(),
        creditLine = creditLine.orEmpty(),
        department = department.orEmpty(),
        classification = classification.orEmpty(),
        country = country.orEmpty(),
        city = city.orEmpty(),
        region = region.orEmpty(),
        images = allImages,
        links = links,
        isPublicDomain = isPublicDomain ?: false,
        accessionNumber = accessionNumber.orEmpty(),
        accessionYear = accessionYear.orEmpty(),
        repository = repository.orEmpty(),
    )
}
