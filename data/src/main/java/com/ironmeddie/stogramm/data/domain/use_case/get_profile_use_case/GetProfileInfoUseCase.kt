package com.ironmeddie.stogramm.data.domain.use_case.get_profile_use_case

import com.ironmeddie.stogramm.data.domain.models.UserInfo
import com.ironmeddie.stogramm.data.domain.repository.MyRepository
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class GetProfileInfoUseCase @Inject constructor(private val repository: MyRepository) {
    operator fun invoke(id: String? = null) = flow {
        if (id.isNullOrEmpty()) {
            val user = repository.getUser()
            val info = repository.getUserInformation(user.id) ?: user
            emit(info)
        } else {
            val info = repository.getUserInformation(id) ?: UserInfo()
            emit(info)
        }
    }
}