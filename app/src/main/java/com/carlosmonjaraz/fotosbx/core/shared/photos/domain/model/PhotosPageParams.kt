package com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model

data class PhotosPageParams(
    val page: Int = FIRST_PAGE,
    val pageSize: Int = DEFAULT_PAGE_SIZE
) {
    init {
        require(page >= FIRST_PAGE) { "page must be >= $FIRST_PAGE, was $page" }
        require(pageSize >= 1) { "pageSize must be >= 1, was $pageSize" }
    }

    companion object {
        const val FIRST_PAGE = 1
        const val DEFAULT_PAGE_SIZE = 30
    }
}
