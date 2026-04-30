package com.wolff.rickipedia.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

abstract class BaseViewModel<S : BaseState, A : BaseAction>(initialState: S) : ViewModel() {

    data class ActionSet<A : BaseAction>(val currentAction: A, val recentAction: A? = null)

    private val tag by lazy { javaClass.simpleName }

    private val _uiState = MutableStateFlow(initialState)
    val uiState: StateFlow<S> = _uiState.asStateFlow()

    private val _actionSet = MutableStateFlow<ActionSet<A>?>(null)
    val actionSet: StateFlow<ActionSet<A>?> = _actionSet.asStateFlow()

    private val stateMutex = Mutex()

    init {
        if (!isInPreviewMode()) {
            require(initialState::class.isData) {
                "Developer error. All states must be immutable."
            }
        }
        viewModelScope.launch {
            uiState.collect { newState ->
                Timber.d("MVI: Received state: $newState")
            }
        }
    }

    protected fun updateState(reducer: S.() -> S) {
        viewModelScope.launch(Dispatchers.Main.immediate) {
            stateMutex.withLock {
                _uiState.value = reducer(_uiState.value)
            }
        }
    }

    protected fun withState(block: (S) -> Unit) {
        block(_uiState.value)
    }

    protected suspend fun suspendWithState(block: suspend (S) -> Unit) {
        block(_uiState.value)
    }

    protected abstract fun handleAction(action: A)

    fun dispatchAction(action: A) {
        Timber.d("MVI: Received action: $action")
        if (_actionSet.value?.currentAction != action) {
            _actionSet.value = ActionSet(
                currentAction = action,
                recentAction = _actionSet.value?.currentAction
            )
        }
        handleAction(action)
    }

    private fun isInPreviewMode(): Boolean {
        return try {
            Class.forName("androidx.compose.ui.tooling.preview.Preview")
            true
        } catch (e: Exception) {
            false
        }
    }
}
