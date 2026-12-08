package com.dienxoaychieu.chat.common.usecase;

public interface CreateUseCase<T, R> {
    T create(R request);
}
