package com.ironmeddie.stogramm.feature_new_post.presentation

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.ui.focus.FocusState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.ironmeddie.stogramm.common.TextFieldState
import com.ironmeddie.stogramm.constance.Constance.WORKER_DESC
import com.ironmeddie.stogramm.constance.Constance.WORKER_ERROR_MSG
import com.ironmeddie.stogramm.constance.Constance.WORKER_URI
import com.ironmeddie.stogramm.data.domain.use_case.post_photo_use_case.PostNewPhotoUseCase
import com.ironmeddie.stogramm.feature_new_post.work.AppWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewPostViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val newPhotoUseCase: PostNewPhotoUseCase
) : ViewModel() {

    private val workManager = WorkManager.getInstance(context)

    private val _description = MutableStateFlow(
        TextFieldState(
            text = "",
            hint = "Enter post description..."
        )
    )
    val description = _description.asStateFlow()


    fun onEvent(event: PostScreenEvent) {
        when (event) {
            is PostScreenEvent.UpdateDescription -> _description.value =
                description.value.copy(text = event.str)

            is PostScreenEvent.FocusChanged -> _description.value =
                description.value.copy(isHintVisible = !event.focusState.isFocused && _description.value.text.isBlank())

            is PostScreenEvent.PublishPost -> {

                val data = Data.Builder()
                    .putString(WORKER_URI, event.uri.toString())
                    .putString(WORKER_DESC, _description.value.text)
                    .build()
                val downloadRequest = OneTimeWorkRequestBuilder<AppWorker>()
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .setInputData(data)
                    .build()



                // Подписка на статус Worker для отладки
                workManager.getWorkInfoByIdLiveData(downloadRequest.id)
                    .observeForever { workInfo ->
                        Log.d("WorkerDebug", "Work status: ${workInfo?.state}")
                        if (workInfo?.state == WorkInfo.State.BLOCKED) {
                            Log.d("WorkerDebug", "Worker blocked due to constraints")
                        }
                        if (workInfo?.state == WorkInfo.State.ENQUEUED) {
                            Log.d("WorkerDebug", "Worker enqueued")
                        }
                        if (workInfo?.state == WorkInfo.State.FAILED) {
                            val errorMsg = workInfo.outputData.getString(WORKER_ERROR_MSG)
                            Log.d("WorkDebug", "FAILED with error: ${errorMsg}")
                            Log.d("WorkDebug", "OutputData: ${workInfo.outputData}")
                            Log.d("WorkDebug", "Tags: ${workInfo.tags}")
                            Log.d("WorkDebug", "Run attempt count: ${workInfo.runAttemptCount}")
                        }
                    }

                Log.d("NewPostViewModel", "workManager.beginUniqueWork")
                workManager.beginUniqueWork("Upload", ExistingWorkPolicy.REPLACE, downloadRequest)
                    .enqueue()
//                viewModelScope.launch {
//                    newPhotoUseCase.invoke(event.uri,_description.value.text )
//                }

            }
        }
    }
}

sealed class PostScreenEvent() {
    data class UpdateDescription(val str: String) : PostScreenEvent()
    data class FocusChanged(val focusState: FocusState) : PostScreenEvent()
    data class PublishPost(val uri: Uri) : PostScreenEvent()
}