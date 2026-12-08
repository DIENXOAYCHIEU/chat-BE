package com.dienxoaychieu.chat.common.usecase;

public interface SearchUseCase<T, R> {
    T search(R request);
}
