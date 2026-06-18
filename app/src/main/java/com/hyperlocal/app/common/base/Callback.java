package com.hyperlocal.app.common.base;

/**
 * Minimal async-result callback used by repositories instead of pulling in
 * RxJava/Coroutines for a Java codebase. ViewModels pass a Callback into a
 * repository method; the repository calls exactly one of onSuccess/onError
 * on a background thread, and the ViewModel is responsible for posting to
 * LiveData (which is itself main-thread safe via postValue).
 */
public interface Callback<T> {
    void onSuccess(T result);
    void onError(Throwable error);
}
