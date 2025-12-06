package com.ironmeddie.stogramm.data.domain.use_case.feature_notification_screen


import com.ironmeddie.stogramm.data.domain.models.MyNotification.Companion.EVENT_FRIEND_REQUEST
import com.ironmeddie.stogramm.data.domain.models.MyNotification.Companion.EVENT_NEW_COMMENT
import com.ironmeddie.stogramm.data.domain.models.MyNotification.Companion.EVENT_NEW_LIKE
import com.ironmeddie.stogramm.data.domain.models.UserInfo
import com.ironmeddie.stogramm.data.domain.repository.MyRepository
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetNotificationsUseCase @Inject constructor(private val repository: MyRepository) {
    operator fun invoke() =
        repository.getNotifications().combine(repository.getUserFriendList()) { list, friends ->
            list.map { notification ->
                val userInfo = repository.getUserInformation(notification.authorID) ?: UserInfo(
                    secondname = "Unknown user"
                )
                NotificationItem(
                    userInfo = userInfo,
                    recieverId = notification.recieverId,
                    event = notification.event,
                    authorID = notification.authorID,
                    timeStamp = notification.timeStamp.toString(),
                    isViewed = notification.isViewed,
                    information = userInfo.secondname + " " + userInfo.firstname + when (notification.event) {
                        EVENT_FRIEND_REQUEST -> " подписался на вас"
                        EVENT_NEW_LIKE -> " поставил лайк под вашей записью"
                        EVENT_NEW_COMMENT -> " оставил комментарий"
                        else -> {
                            " что-то сделал"
                        }
                    },
                    isFriend = friends.Friends.contains(notification.authorID),
                    postId = notification.postId
                )
            }.sortedByDescending { it.timeStamp }
        }
}


data class NotificationItem(
    val userInfo: UserInfo,
    val recieverId: String = "",
    val event: String = "",
    val authorID: String = "",
    val timeStamp: String = "",
    val isViewed: Boolean = false,
    val information: String = "",
    val isFriend: Boolean = false,
    val postId: String = ""
)