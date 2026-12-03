package com.carlosmonjaraz.fotosbx.core.shared.photos.testdata

import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.Photo
import com.carlosmonjaraz.fotosbx.core.shared.photos.domain.model.PhotosPage
import com.carlosmonjaraz.fotosbx.core.shared.photos.framework.data.remote.model.PhotoResponse

object PhotoFixtures {

    val firstPhoto = Photo(
        id = 1,
        title = "accusamus beatae ad facilis cum similique qui sunt",
        imageUrl = "https://picsum.photos/seed/1/600",
        thumbnailUrl = "https://picsum.photos/seed/1/150"
    )

    val secondPhoto = Photo(
        id = 2,
        title = "reprehenderit est deserunt velit ipsam",
        imageUrl = "https://picsum.photos/seed/2/600",
        thumbnailUrl = "https://picsum.photos/seed/2/150"
    )

    val thirdPhoto = Photo(
        id = 3,
        title = "officia porro iure quia iusto qui ipsa ut modi",
        imageUrl = "https://picsum.photos/seed/3/600",
        thumbnailUrl = "https://picsum.photos/seed/3/150"
    )

    val firstPhotoResponse = PhotoResponse(
        albumId = 1,
        id = 1,
        title = "accusamus beatae ad facilis cum similique qui sunt",
        url = "https://picsum.photos/seed/1/600",
        thumbnailUrl = "https://picsum.photos/seed/1/150"
    )

    val secondPhotoResponse = PhotoResponse(
        albumId = 1,
        id = 2,
        title = "reprehenderit est deserunt velit ipsam",
        url = "https://picsum.photos/seed/2/600",
        thumbnailUrl = "https://picsum.photos/seed/2/150"
    )

    val firstPage = PhotosPage(
        photos = listOf(firstPhoto, secondPhoto),
        page = 1,
        hasNextPage = true,
        totalCount = 5000
    )

    // Verbatim shape of GET /photos?_page=1&_limit=2 from jsonplaceholder.typicode.com.
    const val PHOTOS_JSON = """
        [
          {
            "albumId": 1,
            "id": 1,
            "title": "accusamus beatae ad facilis cum similique qui sunt",
            "url": "https://picsum.photos/seed/1/600",
            "thumbnailUrl": "https://picsum.photos/seed/1/150"
          },
          {
            "albumId": 1,
            "id": 2,
            "title": "reprehenderit est deserunt velit ipsam",
            "url": "https://picsum.photos/seed/2/600",
            "thumbnailUrl": "https://picsum.photos/seed/2/150"
          }
        ]
    """

    const val PHOTO_JSON = """
        {
          "albumId": 1,
          "id": 1,
          "title": "accusamus beatae ad facilis cum similique qui sunt",
          "url": "https://picsum.photos/seed/1/600",
          "thumbnailUrl": "https://picsum.photos/seed/1/150"
        }
    """

    const val PHOTO_WITHOUT_ID_JSON = """
        {
          "albumId": 1,
          "title": "orphan photo",
          "url": "https://picsum.photos/seed/9/600",
          "thumbnailUrl": "https://picsum.photos/seed/9/150"
        }
    """
}
