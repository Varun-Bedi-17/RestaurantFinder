package com.example.restrauntfinder.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.example.restrauntfinder.data.api.PlacesApi
import com.example.restrauntfinder.data.local.MyDatabase
import com.example.restrauntfinder.data.local.entities.RestaurantEntity
import com.example.restrauntfinder.data.local.entities.RestaurantRemoteKeys
import com.example.restrauntfinder.data.repositories.RestaurantRepository
import retrofit2.HttpException
import java.io.IOException

/**
 * RemoteMediator for seamless pagination with local caching
 * Fetches from API and caches results in Room database
 */
@OptIn(ExperimentalPagingApi::class)
class RestaurantRemoteMediator(
    private val api: PlacesApi,
    private val roomDB: MyDatabase,
    private val searchLocation: String
) : RemoteMediator<Int, RestaurantEntity>() {

    private val restaurantDao = roomDB.restaurantDao()
    private val remoteKeysDao = roomDB.restaurantRemoteKeysDao()

    override suspend fun initialize(): InitializeAction {
        // Require that remote REFRESH is launched on initial load and succeeds before launching
        // remote PREPEND / APPEND.
        return InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RestaurantEntity>
    ): MediatorResult {
        try {
            val nextLink  = when (loadType) {
                LoadType.REFRESH -> {
                    null
                }
                LoadType.PREPEND -> {
                    return MediatorResult.Success(endOfPaginationReached = true)
                }
                LoadType.APPEND -> {
                    remoteKeysDao.getKey(searchLocation)?.nextKey
                        ?: return MediatorResult.Success(endOfPaginationReached = true)
                }
            }

            println("Calling api with : $loadType and $nextLink")
            // Make API call (first page OR next page)
            val response = if (nextLink == null) {
                api.searchPlaces(
                    latLng = searchLocation,
                    limit = RestaurantRepository.PAGE_SIZE
                )
            } else {
                api.searchNextPage(nextPageUrl = nextLink)
            }

            if (!response.isSuccessful) return MediatorResult.Error(HttpException(response))

            val places = response.body()?.results ?: emptyList()

            val linkHeader = response.headers()["link"]
            val nextPageLink = extractNextPageLink(linkHeader)


            val endOfPaginationReached = places.size < RestaurantRepository.PAGE_SIZE

            println("Success: ${places.size} $endOfPaginationReached $nextPageLink")
            roomDB.withTransaction {
                if (loadType == LoadType.REFRESH) {
                    println("Deleting by location")
                    restaurantDao.deleteRestaurantsByLocation(searchLocation)
                    remoteKeysDao.clearKeys(searchLocation)
                }

                // Update the global next key for this search
                remoteKeysDao.insertKey(
                    RestaurantRemoteKeys(searchLocation = searchLocation, nextKey = nextPageLink)
                )

                val entities = places.map { place ->
                    RestaurantEntity(
                        fsqId = place.fsqId,
                        name = place.name,
                        address = place.location?.formattedAddress,
                        latitude = place.latitude ?: 0.0,
                        longitude = place.longitude ?: 0.0,
                        categories = place.categories?.map { it.name } ?: emptyList(),
                        distance = place.distance,
                        photoUrl = place.categories?.firstOrNull()?.icon?.url(size = "44"),
                        rating = place.rating ?: 0.0,
                        searchLocation = searchLocation
                    )
                }

                restaurantDao.insertRestaurants(entities)
            }

            return MediatorResult.Success(endOfPaginationReached = endOfPaginationReached)
        } catch (e: IOException) {
            return MediatorResult.Error(e)
        } catch (e: HttpException) {
            return MediatorResult.Error(e)
        }
    }

    private fun extractNextPageLink(linkHeader: String?): String? {
        // Extract the URL between < and > if rel="next"
        return linkHeader?.substringAfter("<")
            ?.substringBefore(">")
            ?.takeIf { linkHeader.contains("rel=\"next\"") }
    }
}
