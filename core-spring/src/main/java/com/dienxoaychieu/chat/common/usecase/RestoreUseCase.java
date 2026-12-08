package com.dienxoaychieu.chat.common.usecase;

public interface RestoreUseCase<T, R> {
    T restore(R request);
}
