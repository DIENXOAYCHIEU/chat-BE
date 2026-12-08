package com.dienxoaychieu.chat.common.usecase;

public interface UpdateUseCase<T, R> {
    T update(R request);
}
